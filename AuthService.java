package service;

import config.DBConnection;
import model.User;

import java.sql.*;

// Handles user registration and login.
public class AuthService {

    /**
     * Registers a new CUSTOMER account.
     *
     * @param username desired username
     * @param password plain-text password
     * @return the newly created User, or null if username already exists
     */
    public User register(String username, String password) {
        String checkSql  = "SELECT id FROM users WHERE username = ?";
        String insertSql = "INSERT INTO users (username, password, role) VALUES (?, ?, 'CUSTOMER')";
        String walletSql = "INSERT INTO wallet (user_id, balance) VALUES (?, 0.00)";
        String cartSql   = "INSERT INTO cart (user_id) VALUES (?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Check for duplicate username
                try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                    ps.setString(1, username);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            System.out.println("    Username '" + username + "' is already taken.");
                            conn.rollback();
                            return null;
                        }
                    }
                }

                int newUserId;
                // Insert user
                try (PreparedStatement ps = conn.prepareStatement(insertSql,
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, username);
                    ps.setString(2, password);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("User insert failed – no key returned.");
                        newUserId = keys.getInt(1);
                    }
                }

                // Create wallet for the user
                try (PreparedStatement ps = conn.prepareStatement(walletSql)) {
                    ps.setInt(1, newUserId);
                    ps.executeUpdate();
                }

                // Create an empty cart for the user
                try (PreparedStatement ps = conn.prepareStatement(cartSql)) {
                    ps.setInt(1, newUserId);
                    ps.executeUpdate();
                }

                conn.commit();
                return new User(newUserId, username, password, "CUSTOMER");

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("    Registration error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Authenticates a user.
     *
     * @param username entered username
     * @param password entered password
     * @return the matching User, or null on failure
     */
    public User login(String username, String password) {
        String sql = "SELECT id, username, password, role FROM users "
                   + "WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("role")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("    Login error: " + e.getMessage());
        }
        return null;
    }
}
