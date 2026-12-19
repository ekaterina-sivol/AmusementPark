import sys
import unittest
from pathlib import Path

# Подключение модуля с алгоритмами
sys.path.insert(
    0, str(Path(__file__).resolve().parent.parent / "python")
)

from ticket_service import check_sale, calculate_total


class TestTicketService(unittest.TestCase):

    def setUp(self):
        self.attraction = {
            "name": "Американские горки",
            "price": 600,
            "min_age": 12,
            "min_height": 140,
            "is_available": 1
        }

    # Успешная продажа
    def test_successful_sale(self):
        visitors = [
            {"age": 18, "height": 170},
            {"age": 15, "height": 155}
        ]
        allowed, _ = check_sale(self.attraction, visitors)
        self.assertTrue(allowed)

    # Недостаточный возраст
    def test_age_restriction(self):
        visitors = [{"age": 10, "height": 150}]
        allowed, _ = check_sale(self.attraction, visitors)
        self.assertFalse(allowed)

    # Недостаточный рост
    def test_height_restriction(self):
        visitors = [{"age": 15, "height": 130}]
        allowed, _ = check_sale(self.attraction, visitors)
        self.assertFalse(allowed)

    # Граничные значения возраста и роста
    def test_boundary_values(self):
        visitors = [{"age": 12, "height": 140}]
        allowed, _ = check_sale(self.attraction, visitors)
        self.assertTrue(allowed)

    # Недоступный аттракцион
    def test_unavailable_attraction(self):
        self.attraction["is_available"] = 0
        visitors = [{"age": 18, "height": 170}]
        allowed, _ = check_sale(self.attraction, visitors)
        self.assertFalse(allowed)

    # Один посетитель не соответствует ограничениям
    def test_group_restriction(self):
        visitors = [
            {"age": 18, "height": 170},
            {"age": 10, "height": 130}
        ]
        allowed, _ = check_sale(self.attraction, visitors)
        self.assertFalse(allowed)

    # Отсутствие посетителей
    def test_empty_visitors(self):
        allowed, _ = check_sale(self.attraction, [])
        self.assertFalse(allowed)

    # Некорректные данные посетителя
    def test_invalid_visitor(self):
        visitors = [{"age": -1, "height": 0}]
        allowed, _ = check_sale(self.attraction, visitors)
        self.assertFalse(allowed)
        # Слишком большой возраст
    def test_age_above_maximum(self):
        visitors = [{"age": 121, "height": 180}]
        allowed, _ = check_sale(self.attraction, visitors)
        self.assertFalse(allowed)

    # Отрицательный возраст
    def test_age_below_minimum(self):
        visitors = [{"age": -1, "height": 180}]
        allowed, _ = check_sale(self.attraction, visitors)
        self.assertFalse(allowed)

    # Слишком большой рост
    def test_height_above_maximum(self):
        visitors = [{"age": 25, "height": 231}]
        allowed, _ = check_sale(self.attraction, visitors)
        self.assertFalse(allowed)

    # Слишком маленький рост
    def test_height_below_minimum(self):
        visitors = [{"age": 25, "height": 39}]
        allowed, _ = check_sale(self.attraction, visitors)
        self.assertFalse(allowed)

    # Максимальные допустимые значения
    def test_maximum_visitor_values(self):
        visitors = [{"age": 120, "height": 230}]
        allowed, _ = check_sale(self.attraction, visitors)
        self.assertTrue(allowed)

    # Минимальные допустимые значения
    def test_minimum_visitor_values(self):
        self.attraction["min_age"] = 0
        self.attraction["min_height"] = 0
        visitors = [{"age": 0, "height": 40}]
        allowed, _ = check_sale(self.attraction, visitors)
        self.assertTrue(allowed)

    # Расчёт стоимости
    def test_calculate_total(self):
        self.assertEqual(calculate_total(600, 2), 1200)

    # Некорректное количество билетов
    def test_invalid_quantity(self):
        with self.assertRaises(ValueError):
            calculate_total(600, 0)

    # Некорректная цена
    def test_invalid_price(self):
        with self.assertRaises(ValueError):
            calculate_total(-100, 2)


if __name__ == "__main__":
    unittest.main()