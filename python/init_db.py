import sqlite3
from pathlib import Path


# Пути к файлам базы данных
BASE_DIR = Path(__file__).resolve().parent.parent
DB_PATH = BASE_DIR / "database" / "amusement_park.db"
SCHEMA_PATH = BASE_DIR / "database" / "schema.sql"
SEED_PATH = BASE_DIR / "database" / "seed.sql"


def init_database():
    # Подключение к базе данных
    connection = sqlite3.connect(DB_PATH)

    try:
        # Включение проверки внешних ключей
        connection.execute("PRAGMA foreign_keys = ON")

        # Создание таблиц
        connection.executescript(
            SCHEMA_PATH.read_text(encoding="utf-8-sig")
        )

        # Добавление начальных данных
        connection.executescript(
            SEED_PATH.read_text(encoding="utf-8-sig")
        )

        connection.commit()

        print("База данных успешно создана.")

        # Проверка количества записей
        for table in ("categories", "attractions", "sales"):
            count = connection.execute(
                f"SELECT COUNT(*) FROM {table}"
            ).fetchone()[0]

            print(f"{table}: {count}")

    finally:
        connection.close()


if __name__ == "__main__":
    init_database()