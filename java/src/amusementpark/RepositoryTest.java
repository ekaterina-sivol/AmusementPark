package amusementpark;

import amusementpark.model.Attraction;
import amusementpark.model.Category;
import amusementpark.repository.Repository;
import amusementpark.repository.CategoryRepository;
import amusementpark.repository.AttractionRepository;
import amusementpark.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class RepositoryTest {

    public static void main(String[] args)
            throws SQLException {

        Repository<Category> categoryRepository =
            new CategoryRepository();

        AttractionRepository attractionRepository =
            new AttractionRepository();

        List<Category> categories =
            categoryRepository.findAll();

        System.out.println("Список категорий:");

        for (Category category : categories) {
            System.out.println(category.getName());
        }

        List<Attraction> attractions =
            attractionRepository.findAll();

        System.out.println("\nСписок аттракционов:");

        for (Attraction attraction : attractions) {
            System.out.println(
                attraction.getName() + " — "
                + attraction.getPrice() + " руб."
            );
        }

        String testName = "Тестовый аттракцион";
        boolean added = false;

        try {
            // Проверка добавления
            Attraction testAttraction = new Attraction(
                0,
                testName,
                categories.get(0),
                100,
                5,
                100,
                true
            );

            attractionRepository.add(testAttraction);
            added = true;

            Attraction saved = null;

            for (Attraction attraction :
                    attractionRepository.findAll()) {

                if (attraction.getName().equals(testName)) {
                    saved = attraction;
                    break;
                }
            }

            if (saved == null || saved.getPrice() != 100) {
                throw new IllegalStateException(
                    "Ошибка добавления аттракциона."
                );
            }

            System.out.println("\nДобавление: успешно.");

            // Проверка редактирования
            saved.setPrice(150);
            attractionRepository.update(saved);

            boolean updated = false;

            for (Attraction attraction :
                    attractionRepository.findAll()) {

                if (attraction.getId() == saved.getId()
                        && attraction.getPrice() == 150) {

                    updated = true;
                    break;
                }
            }

            if (!updated) {
                throw new IllegalStateException(
                    "Ошибка редактирования аттракциона."
                );
            }

            System.out.println("Редактирование: успешно.");

        } finally {

            // Удаление только созданной тестовой записи
            if (added) {
                try (
                    Connection connection =
                        DatabaseConnection.getConnection();

                    PreparedStatement statement =
                        connection.prepareStatement(
                            "DELETE FROM attractions "
                            + "WHERE name = ?"
                        )
                ) {
                    statement.setString(1, testName);
                    statement.executeUpdate();
                }

                System.out.println(
                    "Тестовая запись удалена."
                );
            }
        }

        System.out.println(
            "\nВсе проверки успешно пройдены."
        );
    }
}