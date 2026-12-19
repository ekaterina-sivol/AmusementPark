package amusementpark.database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    // Поиск файла базы данных
    private static Path findDatabase() throws SQLException {
        Path current = Paths.get("").toAbsolutePath();

        while (current != null) {
            Path database = current.resolve(
                "database/amusement_park.db"
            );

            if (Files.isRegularFile(database)) {
                return database;
            }

            current = current.getParent();
        }

        throw new SQLException("Файл базы данных не найден.");
    }

    // Подключение к SQLite
    public static Connection getConnection() throws SQLException {
        Path database = findDatabase();

        Connection connection = DriverManager.getConnection(
            "jdbc:sqlite:" + database
        );

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            connection.close();
            throw e;
        }

        return connection;
    }
}