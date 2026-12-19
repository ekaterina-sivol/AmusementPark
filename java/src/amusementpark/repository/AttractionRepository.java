package amusementpark.repository;

import amusementpark.database.DatabaseConnection;
import amusementpark.model.Attraction;
import amusementpark.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

// Работа с аттракционами в базе данных
public class AttractionRepository
        implements Repository<Attraction> {

    // Получение всех аттракционов
    @Override
    public List<Attraction> findAll() throws SQLException {

        List<Attraction> attractions = new ArrayList<>();

        String sql =
            "SELECT a.id, a.name, a.price, a.min_age, "
            + "a.min_height, a.is_available, "
            + "c.id AS category_id, "
            + "c.name AS category_name "
            + "FROM attractions a "
            + "JOIN categories c ON a.category_id = c.id "
            + "ORDER BY a.id";

        try (
            Connection connection =
                DatabaseConnection.getConnection();

            PreparedStatement statement =
                connection.prepareStatement(sql);

            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                Category category = new Category(
                    result.getInt("category_id"),
                    result.getString("category_name")
                );

                Attraction attraction = new Attraction(
                    result.getInt("id"),
                    result.getString("name"),
                    category,
                    result.getInt("price"),
                    result.getInt("min_age"),
                    result.getInt("min_height"),
                    result.getInt("is_available") == 1
                );

                attractions.add(attraction);
            }
        }

        return attractions;
    }

    // Добавление нового аттракциона
    public void add(Attraction attraction)
            throws SQLException {

        String sql =
            "INSERT INTO attractions "
            + "(category_id, name, price, min_age, "
            + "min_height, is_available) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

        try (
            Connection connection =
                DatabaseConnection.getConnection();

            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            setParameters(statement, attraction);
            statement.executeUpdate();
        }
    }

    // Редактирование существующего аттракциона
    public void update(Attraction attraction)
            throws SQLException {

        String sql =
            "UPDATE attractions SET "
            + "category_id = ?, name = ?, price = ?, "
            + "min_age = ?, min_height = ?, "
            + "is_available = ? WHERE id = ?";

        try (
            Connection connection =
                DatabaseConnection.getConnection();

            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            setParameters(statement, attraction);

            statement.setInt(7, attraction.getId());

            if (statement.executeUpdate() == 0) {
                throw new SQLException(
                    "Аттракцион не найден."
                );
            }
        }
    }

    // Заполнение параметров SQL-запроса
    private void setParameters(
        PreparedStatement statement,
        Attraction attraction
    ) throws SQLException {

        statement.setInt(
            1, attraction.getCategory().getId()
        );

        statement.setString(2, attraction.getName());
        statement.setInt(3, attraction.getPrice());
        statement.setInt(4, attraction.getMinAge());
        statement.setInt(5, attraction.getMinHeight());

        statement.setInt(
            6, attraction.isAvailable() ? 1 : 0
        );
    }
}