package amusementpark;

import amusementpark.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseTest {

    public static void main(String[] args) {

        try (
            Connection connection =
                DatabaseConnection.getConnection();

            Statement statement =
                connection.createStatement();

            ResultSet result = statement.executeQuery(
                "SELECT name, price FROM attractions ORDER BY id"
            )
        ) {

            System.out.println(
                "Подключение к PostgreSQL успешно."
            );

            System.out.println("Список аттракционов:");

            while (result.next()) {
                System.out.println(
                    result.getString("name") + " — "
                    + result.getInt("price") + " руб."
                );
            }

        } catch (SQLException e) {
            System.out.println(
                "Ошибка подключения: " + e.getMessage()
            );
        }
    }
}