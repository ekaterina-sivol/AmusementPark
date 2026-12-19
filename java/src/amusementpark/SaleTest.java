package amusementpark;

import amusementpark.model.Attraction;
import amusementpark.model.Sale;
import amusementpark.repository.AttractionRepository;
import amusementpark.repository.SaleRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

// Проверка регистрации и получения продаж
public class SaleTest {

    public static void main(String[] args)
            throws SQLException {

        AttractionRepository attractionRepository =
            new AttractionRepository();

        SaleRepository saleRepository =
            new SaleRepository();

        Attraction selected = null;

        for (Attraction attraction :
                attractionRepository.findAll()) {

            if (attraction.getName().equals(
                    "Американские горки")) {

                selected = attraction;
                break;
            }
        }

        if (selected == null) {
            throw new IllegalStateException(
                "Аттракцион не найден."
            );
        }

        int previousCount = saleRepository.findAll().size();

        // Создание тестовой продажи
        Sale sale = new Sale(
            0,
            selected,
            2,
            600,
            1200,
            "Карта",
            LocalDateTime.now()
        );

        saleRepository.add(sale);

        List<Sale> sales = saleRepository.findAll();

        if (sales.size() != previousCount + 1) {
            throw new IllegalStateException(
                "Ошибка регистрации продажи."
            );
        }

        Sale saved = sales.get(0);

        if (saved.getAttraction().getId() != selected.getId()
                || saved.getQuantity() != 2
                || saved.getUnitPrice() != 600
                || saved.getTotalPrice() != 1200
                || !saved.getPaymentType().equals("Карта")) {

            throw new IllegalStateException(
                "Данные продажи сохранены некорректно."
            );
        }

        System.out.println("Регистрация продажи: успешно.");
        System.out.println("Получение истории: успешно.");

        System.out.println("\nДанные продажи:");
        System.out.println("ID: " + saved.getId());

        System.out.println(
            "Аттракцион: " + saved.getAttraction().getName()
        );

        System.out.println(
            "Количество билетов: " + saved.getQuantity()
        );

        System.out.println(
            "Цена билета: " + saved.getUnitPrice()
        );

        System.out.println(
            "Итоговая стоимость: " + saved.getTotalPrice()
        );

        System.out.println(
            "Способ оплаты: " + saved.getPaymentType()
        );

        System.out.println(
            "Дата продажи: " + saved.getSaleDate()
        );

        System.out.println("\nВсе проверки успешно пройдены.");
    }
}