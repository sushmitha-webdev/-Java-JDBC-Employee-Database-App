package com.elevatelabs.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    
    private static final String URL = "jdbc:mysql://localhost:3306/employee_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Sushmitha@123";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    
    
    public static Connection getConnection() throws SQLException {
        try {
            // Load JDBC driver
            Class.forName(DRIVER);
            
            // Create and return connection
            Connection connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            return connection;
            
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            throw new SQLException("Driver not found", e);
        }
    }
    
   
    public static void testConnection()
    {
        try (Connection conn = getConnection()) 
        {
            if (conn != null && !conn.isClosed())
            {
                System.out.println("Database connection successful!");
            }
        } 
        catch (SQLException e) 
        {
            System.err.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}

