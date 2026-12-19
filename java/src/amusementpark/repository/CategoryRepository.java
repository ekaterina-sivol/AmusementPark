package amusementpark.repository;

import amusementpark.database.DatabaseConnection;
import amusementpark.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

// Получение категорий из базы данных
public class CategoryRepository
        implements Repository<Category> {

    @Override
    public List<Category> findAll() throws SQLException {

        List<Category> categories = new ArrayList<>();

        String sql = "SELECT id, name FROM categories "
                   + "ORDER BY id";

        try (
            Connection connection =
                DatabaseConnection.getConnection();

            PreparedStatement statement =
                connection.prepareStatement(sql);

            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                Category category = new Category(
                    result.getInt("id"),
                    result.getString("name")
                );

                categories.add(category);
            }
        }

        return categories;
    }
}