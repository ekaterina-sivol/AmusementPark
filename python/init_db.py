from pathlib import Path
from db_connection import get_connection


BASE_DIR = Path(__file__).resolve().parent.parent

SCHEMA_PATH = BASE_DIR / "database" / "schema.sql"
SEED_PATH = BASE_DIR / "database" / "seed.sql"


# Создание и заполнение таблиц базы данных
def init_database():
    schema = SCHEMA_PATH.read_text(encoding="utf-8-sig")
    seed = SEED_PATH.read_text(encoding="utf-8-sig")

    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(schema)
            cursor.execute(seed)

            cursor.execute("SELECT COUNT(*) FROM categories")
            categories_count = cursor.fetchone()[0]

            cursor.execute("SELECT COUNT(*) FROM attractions")
            attractions_count = cursor.fetchone()[0]

            cursor.execute("SELECT COUNT(*) FROM sales")
            sales_count = cursor.fetchone()[0]

    print("База данных успешно инициализирована.")
    print("Количество категорий:", categories_count)
    print("Количество аттракционов:", attractions_count)
    print("Количество продаж:", sales_count)


if __name__ == "__main__":
    init_database()