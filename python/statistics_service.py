import sqlite3
from pathlib import Path
from datetime import date


# Путь к базе данных
BASE_DIR = Path(__file__).resolve().parent.parent
DB_PATH = BASE_DIR / "database" / "amusement_park.db"


# Получение продаж за выбранный период
def get_sales(start_date, end_date):
    if date.fromisoformat(start_date) > date.fromisoformat(end_date):
        raise ValueError("Некорректный период.")

    connection = sqlite3.connect(DB_PATH)
    connection.row_factory = sqlite3.Row

    try:
        rows = connection.execute(
            """
            SELECT attractions.name,
                   sales.quantity,
                   sales.total_price
            FROM sales
            JOIN attractions
                ON sales.attraction_id = attractions.id
            WHERE date(sales.sale_date) BETWEEN ? AND ?
            """,
            (start_date, end_date)
        ).fetchall()

        return [dict(row) for row in rows]

    finally:
        connection.close()


# Формирование статистики продаж
def calculate_statistics(sales):
    total_tickets = 0
    total_revenue = 0
    popularity = {}

    for sale in sales:
        name = sale["name"]
        quantity = sale["quantity"]

        total_tickets += quantity
        total_revenue += sale["total_price"]

        # Подсчёт билетов по каждому аттракциону
        popularity[name] = popularity.get(name, 0) + quantity

    # Определение наиболее популярного аттракциона
    most_popular = None

    if popularity:
        most_popular = max(popularity, key=popularity.get)

    return {
        "total_sales": len(sales),
        "total_tickets": total_tickets,
        "total_revenue": total_revenue,
        "popularity": popularity,
        "most_popular": most_popular
    }


# Проверочный запуск
if __name__ == "__main__":
    today = date.today().isoformat()

    sales = get_sales(today, today)
    statistics = calculate_statistics(sales)

    print("Статистика продаж за", today)
    print("Количество продаж:", statistics["total_sales"])
    print("Продано билетов:", statistics["total_tickets"])
    print("Общая выручка:", statistics["total_revenue"], "руб.")

    print(
        "Самый популярный аттракцион:",
        statistics["most_popular"] or "Нет продаж"
    )

    print("Количество билетов по аттракционам:")

    for name, quantity in statistics["popularity"].items():
        print(f"{name}: {quantity}")