package service;

import config.DBConnection;
import model.Wallet;

import java.math.BigDecimal;
import java.sql.*;

/**
 * Manages wallet balance queries and internal credit/debit operations.
 * Direct credits (from admin approval) go through creditWallet().
 * Debits (from checkout) go through debitWallet() inside a transaction.
 */
public class WalletService {

    //  Get wallet for a user
    public Wallet getWalletByUserId(int userId) {
        String sql = "SELECT id, user_id, balance FROM wallet WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Wallet(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getBigDecimal("balance")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("    Get wallet error: " + e.getMessage());
        }
        return null;
    }

    //  Credit wallet 
    public boolean creditWallet(int userId, BigDecimal amount, String description) {
        String getWalletSql  = "SELECT id, balance FROM wallet WHERE user_id = ? FOR UPDATE";
        String updateSql     = "UPDATE wallet SET balance = balance + ? WHERE id = ?";
        String logSql        = "INSERT INTO wallet_transactions (wallet_id, type, amount, description) "
                             + "VALUES (?, 'CREDIT', ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int walletId;
                try (PreparedStatement ps = conn.prepareStatement(getWalletSql)) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Wallet not found for userId=" + userId);
                        walletId = rs.getInt("id");
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, walletId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(logSql)) {
                    ps.setInt(1, walletId);
                    ps.setBigDecimal(2, amount);
                    ps.setString(3, description);
                    ps.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("    Credit wallet error: " + e.getMessage());
            return false;
        }
    }

    //  Debit wallet — called INSIDE an existing transaction (checkout)
    //  Caller is responsible for commit/rollback.

    /**
     * Locks the wallet row, validates balance, deducts amount, and logs the debit.
     *
     * @param conn   the existing transactional connection
     * @param userId the customer whose wallet to debit
     * @param amount the amount to debit
     * @throws SQLException if balance is insufficient or any DB error occurs
     */
    public void debitWalletInTransaction(Connection conn, int userId, BigDecimal amount)
            throws SQLException {

        String lockSql  = "SELECT id, balance FROM wallet WHERE user_id = ? FOR UPDATE";
        String debitSql = "UPDATE wallet SET balance = balance - ? WHERE id = ?";
        String logSql   = "INSERT INTO wallet_transactions (wallet_id, type, amount, description) "
                        + "VALUES (?, 'DEBIT', ?, 'Checkout payment')";

        int        walletId;
        BigDecimal balance;

        try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Wallet not found for userId=" + userId);
                walletId = rs.getInt("id");
                balance  = rs.getBigDecimal("balance");
            }
        }

        if (balance.compareTo(amount) < 0) {
            throw new SQLException(String.format(
                "Insufficient wallet balance. Balance: %.2f, Required: %.2f",
                balance, amount));
        }

        try (PreparedStatement ps = conn.prepareStatement(debitSql)) {
            ps.setBigDecimal(1, amount);
            ps.setInt(2, walletId);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = conn.prepareStatement(logSql)) {
            ps.setInt(1, walletId);
            ps.setBigDecimal(2, amount);
            ps.executeUpdate();
        }
    }
}
