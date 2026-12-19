from datetime import date
from psycopg.rows import dict_row
from db_connection import get_connection


# Получение продаж за выбранный период
def get_sales(start_date, end_date):
    if date.fromisoformat(start_date) > date.fromisoformat(end_date):
        raise ValueError("Некорректный период.")

    with get_connection() as connection:
        with connection.cursor(row_factory=dict_row) as cursor:
            cursor.execute("""
                SELECT
                    attractions.name,
                    sales.quantity,
                    sales.total_price
                FROM sales
                JOIN attractions
                    ON sales.attraction_id = attractions.id
                WHERE CAST(sales.sale_date AS DATE)
                    BETWEEN %s AND %s
            """, (start_date, end_date))

            return cursor.fetchall()


# Расчёт статистики продаж
def calculate_statistics(sales):
    total_tickets = 0
    total_revenue = 0
    popularity = {}

    for sale in sales:
        name = sale["name"]
        quantity = sale["quantity"]

        total_tickets += quantity
        total_revenue += sale["total_price"]

        popularity[name] = popularity.get(name, 0) + quantity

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


if __name__ == "__main__":
    today = date.today().isoformat()

    sales = get_sales(today, today)
    statistics = calculate_statistics(sales)

    print("Количество продаж:", statistics["total_sales"])
    print("Количество билетов:", statistics["total_tickets"])
    print("Выручка:", statistics["total_revenue"], "руб.")
    print("Популярность:", statistics["popularity"])
    print("Самый популярный аттракцион:",
          statistics["most_popular"])