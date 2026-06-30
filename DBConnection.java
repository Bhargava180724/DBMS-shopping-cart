package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages the JDBC connection to the MySQL database.
 * Uses a singleton-style static method for simplicity in a console app.
 */
public class DBConnection {

    private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DATABASE = "shopping_cart_db";
    private static final String USERNAME = "abhiram";
    private static final String PASSWORD = "170506";          

    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    
    // Returns a new JDBC Connection.
    // 
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. "
                    + "Make sure mysql-connector-j.jar is in lib/ and on the classpath.", e);
        }
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
