package gamemods;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:../database/game_mods.db";

    public static Connection getConnection() throws SQLException {
        try {
            Files.createDirectories(Path.of("../database"));
        } catch (Exception e) {
            throw new SQLException("Не удалось создать каталог database.", e);
        }
        Connection connection = DriverManager.getConnection(
                System.getProperty("gamemods.db.url", DB_URL)
        );
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    public static void initialize() {
        String[] sql = {
            """
            CREATE TABLE IF NOT EXISTS clients(
              client_id INTEGER PRIMARY KEY AUTOINCREMENT,
              name TEXT NOT NULL, email TEXT NOT NULL, contact_info TEXT DEFAULT '')
            """,
            """
            CREATE TABLE IF NOT EXISTS orders(
              order_id INTEGER PRIMARY KEY AUTOINCREMENT,
              client_id INTEGER NOT NULL, title TEXT NOT NULL,
              game TEXT NOT NULL CHECK(game IN ('Minecraft','Terraria')),
              description TEXT NOT NULL, estimated_cost REAL NOT NULL CHECK(estimated_cost>=0),
              deadline TEXT DEFAULT '', status TEXT NOT NULL DEFAULT 'Новый',
              created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
              FOREIGN KEY(client_id) REFERENCES clients(client_id))
            """,
            """
            CREATE TABLE IF NOT EXISTS requirements(
              requirement_id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL,
              description TEXT NOT NULL, requirement_type TEXT NOT NULL,
              FOREIGN KEY(order_id) REFERENCES orders(order_id) ON DELETE CASCADE)
            """,
            """
            CREATE TABLE IF NOT EXISTS employees(
              employee_id INTEGER PRIMARY KEY AUTOINCREMENT,
              name TEXT NOT NULL, role TEXT NOT NULL, contact_info TEXT DEFAULT '')
            """,
            """
            CREATE TABLE IF NOT EXISTS assignments(
              assignment_id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL,
              employee_id INTEGER NOT NULL, task_description TEXT NOT NULL,
              FOREIGN KEY(order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
              FOREIGN KEY(employee_id) REFERENCES employees(employee_id))
            """,
            """
            CREATE TABLE IF NOT EXISTS testing(
              testing_id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL,
              test_date TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, result TEXT NOT NULL,
              description TEXT DEFAULT '',
              FOREIGN KEY(order_id) REFERENCES orders(order_id) ON DELETE CASCADE)
            """,
            """
            CREATE TABLE IF NOT EXISTS feedback(
              feedback_id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL,
              description TEXT NOT NULL, created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
              status TEXT NOT NULL DEFAULT 'Новое',
              FOREIGN KEY(order_id) REFERENCES orders(order_id) ON DELETE CASCADE)
            """,
            "CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status)",
            "CREATE INDEX IF NOT EXISTS idx_orders_client ON orders(client_id)"
        };
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            for (String query : sql) statement.execute(query);
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка инициализации базы данных: " + e.getMessage(), e);
        }
    }
}
