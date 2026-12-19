# Проверка доступности аттракциона
def check_availability(attraction):
    return attraction["is_available"] == 1


# Проверка возраста и роста посетителя
def check_restrictions(attraction, age, height):
    # Проверка допустимого возраста посетителя
    if age < 0 or age > 120:
        return False, "Возраст должен быть от 0 до 120 лет."

    # Проверка допустимого роста посетителя
    if height < 40 or height > 230:
        return False, "Рост должен быть от 40 до 230 см."

    if age < attraction["min_age"]:
        return False, "Не соблюдено ограничение по возрасту."

    if height < attraction["min_height"]:
        return False, "Не соблюдено ограничение по росту."

    return True, "Ограничения соблюдены."


# Проверка возможности продажи билетов
def check_sale(attraction, visitors):
    if not check_availability(attraction):
        return False, "Аттракцион недоступен."

    if not visitors:
        return False, "Не указаны посетители."

    # Проверяем каждого посетителя
    for number, visitor in enumerate(visitors, start=1):
        allowed, message = check_restrictions(
            attraction,
            visitor["age"],
            visitor["height"]
        )

        if not allowed:
            return False, f"Посетитель №{number}: {message}"

    return True, "Продажа разрешена."


# Расчёт общей стоимости билетов
def calculate_total(price, quantity):
    if price <= 0:
        raise ValueError("Цена должна быть больше нуля.")

    if quantity <= 0:
        raise ValueError("Количество должно быть больше нуля.")

    return price * quantity


# Проверочный запуск
if __name__ == "__main__":
    attraction = {
        "name": "Американские горки",
        "price": 600,
        "min_age": 12,
        "min_height": 140,
        "is_available": 1
    }

    visitors = [
        {"age": 18, "height": 170},
        {"age": 15, "height": 155}
    ]

    allowed, message = check_sale(attraction, visitors)

    print("Аттракцион:", attraction["name"])
    print("Количество посетителей:", len(visitors))
    print(message)

    if allowed:
        total = calculate_total(
            attraction["price"],
            len(visitors)
        )

        print("Общая стоимость:", total, "руб.")