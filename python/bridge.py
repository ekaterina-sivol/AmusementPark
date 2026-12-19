import sys

from ticket_service import check_sale, calculate_total
from statistics_service import get_sales, calculate_statistics


# Проверка возможности продажи и расчёт стоимости
def process_sale(args):
    if len(args) < 4 or (len(args) - 4) % 2 != 0:
        raise ValueError("Некорректные параметры продажи.")

    attraction = {
        "price": int(args[0]),
        "min_age": int(args[1]),
        "min_height": int(args[2]),
        "is_available": int(args[3])
    }

    visitors = []

    for i in range(4, len(args), 2):
        visitors.append({
            "age": int(args[i]),
            "height": int(args[i + 1])
        })

    allowed, message = check_sale(attraction, visitors)

    if not allowed:
        print("DENIED")
        print(message)
        return

    total = calculate_total(
        attraction["price"],
        len(visitors)
    )

    print("OK")
    print(total)


# Получение статистики за выбранный период
def process_statistics(args):
    if len(args) != 2:
        raise ValueError("Необходимо указать период.")

    sales = get_sales(args[0], args[1])
    statistics = calculate_statistics(sales)

    print("OK")
    print("Количество продаж:", statistics["total_sales"])
    print("Количество билетов:", statistics["total_tickets"])
    print("Выручка:", statistics["total_revenue"], "руб.")

    print(
        "Самый популярный аттракцион:",
        statistics["most_popular"] or "Нет продаж"
    )

    print("\nПопулярность аттракционов:")

    for name, quantity in statistics["popularity"].items():
        print(f"{name}: {quantity} билетов")


# Обработка команд, поступающих из Java
def main():
    try:
        if len(sys.argv) < 2:
            raise ValueError("Не указана команда.")

        command = sys.argv[1]
        args = sys.argv[2:]

        if command == "check_sale":
            process_sale(args)

        elif command == "statistics":
            process_statistics(args)

        else:
            raise ValueError("Неизвестная команда.")

    except Exception as error:
        print("ERROR")
        print(str(error))
        return 1

    return 0


if __name__ == "__main__":
    sys.exit(main())