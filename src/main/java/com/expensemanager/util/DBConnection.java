package com.expensemanager.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.FileReader;
import java.io.File;
import java.io.IOException;

public class DBConnection {
    private static final String DB_URL = "jdbc:sqlite:database/expenses.db";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
            return DriverManager.getConnection(DB_URL);
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC Driver not found", e);
        }
    }

    public static void initializeDatabase() {
        File dbDir = new File("database");
        if (!dbDir.exists()) {
            dbDir.mkdirs();
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Read schema.sql and execute
            File schemaFile = new File("database/schema.sql");
            if (schemaFile.exists()) {
                StringBuilder sql = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new FileReader(schemaFile))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        sql.append(line).append("\n");
                    }
                }

                // Split by semi-colon to execute multiple statements
                String[] statements = sql.toString().split(";");
                for (String statement : statements) {
                    if (!statement.trim().isEmpty()) {
                        stmt.execute(statement.trim());
                    }
                }
                System.out.println("Database initialized successfully.");
            } else {
                System.err.println("schema.sql not found!");
            }

        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }
}
