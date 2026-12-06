package com.fwim.database;

import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    // Saves fwim.db inside your Windows user folder (e.g., C:\Users\chave\fwim.db)
    private static final String DB_PATH = Paths.get(System.getProperty("user.home"), "fwim.db").toString();
    private static final String DB_URL = "jdbc:sqlite:" + DB_PATH;

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        String createFoodTable = """
            CREATE TABLE IF NOT EXISTS food_items (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                quantity INTEGER NOT NULL CHECK(quantity > 0),
                expiration_date TEXT NOT NULL,
                notes TEXT
            );
            """;

        String createRemindersTable = """
            CREATE TABLE IF NOT EXISTS reminder_rules (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                target_type TEXT NOT NULL,
                target_value TEXT NOT NULL,
                lead_time_days INTEGER NOT NULL CHECK(lead_time_days > 0),
                UNIQUE(target_type, target_value)
            );
            """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createFoodTable);
            stmt.execute(createRemindersTable);
            System.out.println("SQLite database ready at: " + DB_PATH);
        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
