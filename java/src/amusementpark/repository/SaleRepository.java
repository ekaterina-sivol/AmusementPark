package amusementpark.repository;

import amusementpark.database.DatabaseConnection;
import amusementpark.model.Attraction;
import amusementpark.model.Category;
import amusementpark.model.Sale;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Работа с продажами билетов
public class SaleRepository implements Repository<Sale> {

    // Регистрация продажи
    public void add(Sale sale) throws SQLException {

        String sql =
            "INSERT INTO sales "
            + "(attraction_id, quantity, unit_price, "
            + "total_price, payment_type) "
            + "VALUES (?, ?, ?, ?, ?)";

        try (
            Connection connection =
                DatabaseConnection.getConnection();

            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setInt(
                1, sale.getAttraction().getId()
            );

            statement.setInt(2, sale.getQuantity());
            statement.setInt(3, sale.getUnitPrice());
            statement.setInt(4, sale.getTotalPrice());
            statement.setString(5, sale.getPaymentType());

            statement.executeUpdate();
        }
    }

    // Получение истории продаж
    @Override
    public List<Sale> findAll() throws SQLException {

        List<Sale> sales = new ArrayList<>();

        String sql =
            "SELECT s.id AS sale_id, s.quantity, "
            + "s.unit_price, s.total_price, "
            + "s.payment_type, s.sale_date, "
            + "a.id AS attraction_id, "
            + "a.name AS attraction_name, "
            + "a.price, a.min_age, a.min_height, "
            + "a.is_available, "
            + "c.id AS category_id, "
            + "c.name AS category_name "
            + "FROM sales s "
            + "JOIN attractions a "
            + "ON s.attraction_id = a.id "
            + "JOIN categories c "
            + "ON a.category_id = c.id "
            + "ORDER BY s.sale_date DESC, s.id DESC";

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
                    result.getInt("attraction_id"),
                    result.getString("attraction_name"),
                    category,
                    result.getInt("price"),
                    result.getInt("min_age"),
                    result.getInt("min_height"),
                    result.getInt("is_available") == 1
                );

                Sale sale = new Sale(
                    result.getInt("sale_id"),
                    attraction,
                    result.getInt("quantity"),
                    result.getInt("unit_price"),
                    result.getInt("total_price"),
                    result.getString("payment_type"),
                    result.getObject(
                        "sale_date", LocalDateTime.class
                    )
                );

                sales.add(sale);
            }
        }

        return sales;
    }
}