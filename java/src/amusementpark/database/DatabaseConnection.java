package amusementpark.database;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class DatabaseConnection {

    // Поиск конфигурационного файла
    private static Path findConfig() throws SQLException {

        Path current = Paths.get("").toAbsolutePath();

        while (current != null) {
            Path config = current.resolve(".env");

            if (Files.isRegularFile(config)) {
                return config;
            }

            current = current.getParent();
        }

        throw new SQLException("Файл .env не найден.");
    }

    // Чтение параметров подключения
    private static Map<String, String> loadConfig()
            throws SQLException {

        Map<String, String> config = new HashMap<>();

        try {
            for (String line : Files.readAllLines(
                    findConfig(), StandardCharsets.UTF_8)) {

                line = line.replace("\uFEFF", "").trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("=", 2);

                if (parts.length == 2) {
                    config.put(
                        parts[0].trim(),
                        parts[1].trim()
                    );
                }
            }

        } catch (IOException e) {
            throw new SQLException(
                "Ошибка чтения конфигурации.", e
            );
        }

        return config;
    }

    // Подключение к PostgreSQL
    public static Connection getConnection()
            throws SQLException {

        Map<String, String> config = loadConfig();

        String url = "jdbc:postgresql://"
                + config.get("DB_HOST") + ":"
                + config.get("DB_PORT") + "/"
                + config.get("DB_NAME");

        return DriverManager.getConnection(
            url,
            config.get("DB_USER"),
            config.get("DB_PASSWORD")
        );
    }
}