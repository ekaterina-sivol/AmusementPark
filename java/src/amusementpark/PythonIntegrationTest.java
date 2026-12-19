package amusementpark;

import amusementpark.model.Attraction;
import amusementpark.model.Category;
import amusementpark.model.Visitor;
import amusementpark.service.PythonService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Проверка взаимодействия Java и Python
public class PythonIntegrationTest {

    public static void main(String[] args)
            throws Exception {

        PythonService pythonService = new PythonService();

        Category category = new Category(
            0, "Экстремальные"
        );

        Attraction attraction = new Attraction(
            0,
            "Американские горки",
            category,
            600,
            12,
            140,
            true
        );

        List<Visitor> visitors = new ArrayList<>();

        visitors.add(new Visitor(18, 170));
        visitors.add(new Visitor(15, 155));

        // Проверка успешной продажи
        List<String> result =
            pythonService.checkSale(attraction, visitors);

        if (!result.equals(List.of("OK", "1200"))) {

            throw new IllegalStateException(
                "Ошибка проверки успешной продажи."
            );
        }

        System.out.println("Проверка 1: успешно.");
        System.out.println("Стоимость: " + result.get(1));

        // Проверка ограничения по возрасту
        visitors.clear();
        visitors.add(new Visitor(10, 150));

        result = pythonService.checkSale(
            attraction, visitors
        );

        if (result.size() < 2
                || !result.get(0).equals("DENIED")
                || !result.get(1).contains("по возрасту")) {

            throw new IllegalStateException(
                "Ошибка проверки ограничений."
            );
        }

        System.out.println("\nПроверка 2: успешно.");
        System.out.println(result.get(1));

        // Проверка получения статистики
        String statistics = pythonService.getStatistics(
            LocalDate.now(),
            LocalDate.now()
        );

        if (!statistics.contains("Количество продаж:")
                || !statistics.contains("Количество билетов:")
                || !statistics.contains("Выручка:")) {

            throw new IllegalStateException(
                "Ошибка получения статистики."
            );
        }

        System.out.println("\nПроверка 3: успешно.");
        System.out.println(statistics);

        System.out.println(
            "\nВсе проверки интеграции успешно пройдены."
        );
    }
}