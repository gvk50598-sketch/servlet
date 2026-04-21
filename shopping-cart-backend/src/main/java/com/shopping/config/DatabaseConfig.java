package com.shopping.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class DatabaseConfig {
    
    private static final String DB_URL = "jdbc:oracle:thin:@localhost:1521:orcl11g";
    private static final String DB_USER = "24071A0527";
    private static final String DB_PASSWORD = "24071A0527";
    private static final String DB_DRIVER = "oracle.jdbc.OracleDriver";
    
    private static final int MAX_CONNECTIONS = 10;
    
    static {
        try {
            Class.forName(DB_DRIVER);
            System.out.println("Oracle JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("Failed to load Oracle JDBC Driver");
            e.printStackTrace();
        }
    }
    
    public static Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Database connection established");
            return conn;
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            throw e;
        }
    }
    
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed");
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
    
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            closeConnection(conn);
            return true;
        } catch (SQLException e) {
            System.err.println("Database connection test failed");
            return false;
        }
    }
}
