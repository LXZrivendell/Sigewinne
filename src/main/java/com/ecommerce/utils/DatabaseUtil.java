package com.ecommerce.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class DatabaseUtil {
    private static final String DB_PATH = "database/ecommerce.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_PATH;
    private static final String INIT_SQL_PATH = "database/init.sql";
    
    static {
        try {
            Class.forName("org.sqlite.JDBC");
            initDatabase();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQLite JDBC driver not found", e);
        }
    }
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }
    
    private static void initDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // 读取并执行初始化SQL
            String sql = readSQLFile(INIT_SQL_PATH);
            String[] statements = sql.split(";");
            
            for (String statement : statements) {
                if (statement.trim().length() > 0) {
                    stmt.execute(statement.trim());
                }
            }
            
            System.out.println("Database initialized successfully");
        } catch (SQLException | IOException e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static String readSQLFile(String filePath) throws IOException {
        StringBuilder sql = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // 忽略注释行
                if (!line.trim().startsWith("--")) {
                    sql.append(line).append("\n");
                }
            }
        }
        return sql.toString();
    }
    
    public static void closeQuietly(AutoCloseable... closeables) {
        for (AutoCloseable closeable : closeables) {
            if (closeable != null) {
                try {
                    closeable.close();
                } catch (Exception ignored) {
                }
            }
        }
    }
}
