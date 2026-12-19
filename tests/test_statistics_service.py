import sys
import unittest
from pathlib import Path

# Подключение модуля статистики
sys.path.insert(
    0, str(Path(__file__).resolve().parent.parent / "python")
)

from statistics_service import calculate_statistics, get_sales


class TestStatisticsService(unittest.TestCase):

    def setUp(self):
        self.sales = [
            {
                "name": "Американские горки",
                "quantity": 2,
                "total_price": 1200
            },
            {
                "name": "Колесо обозрения",
                "quantity": 3,
                "total_price": 1200
            },
            {
                "name": "Американские горки",
                "quantity": 4,
                "total_price": 2400
            }
        ]

    # Проверка количества продаж
    def test_total_sales(self):
        result = calculate_statistics(self.sales)
        self.assertEqual(result["total_sales"], 3)

    # Проверка количества проданных билетов
    def test_total_tickets(self):
        result = calculate_statistics(self.sales)
        self.assertEqual(result["total_tickets"], 9)

    # Проверка общей выручки
    def test_total_revenue(self):
        result = calculate_statistics(self.sales)
        self.assertEqual(result["total_revenue"], 4800)

    # Проверка популярности аттракционов
    def test_popularity(self):
        result = calculate_statistics(self.sales)

        self.assertEqual(
            result["popularity"],
            {
                "Американские горки": 6,
                "Колесо обозрения": 3
            }
        )

    # Проверка наиболее популярного аттракциона
    def test_most_popular(self):
        result = calculate_statistics(self.sales)

        self.assertEqual(
            result["most_popular"],
            "Американские горки"
        )

    # Проверка отсутствия продаж
    def test_empty_sales(self):
        result = calculate_statistics([])

        self.assertEqual(result["total_sales"], 0)
        self.assertEqual(result["total_tickets"], 0)
        self.assertEqual(result["total_revenue"], 0)
        self.assertEqual(result["popularity"], {})
        self.assertIsNone(result["most_popular"])

    # Проверка некорректного периода
    def test_invalid_period(self):
        with self.assertRaises(ValueError):
            get_sales("2026-12-31", "2026-12-01")


if __name__ == "__main__":
    unittest.main()