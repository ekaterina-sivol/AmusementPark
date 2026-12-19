from pathlib import Path
import psycopg


BASE_DIR = Path(__file__).resolve().parent.parent
CONFIG_PATH = BASE_DIR / ".env"


# Чтение параметров подключения из файла
def load_config():
    config = {}

    with open(CONFIG_PATH, encoding="utf-8-sig") as file:
        for line in file:
            line = line.strip()

            if not line or line.startswith("#"):
                continue

            key, value = line.split("=", 1)
            config[key.strip()] = value.strip()

    return config


# Подключение к PostgreSQL
def get_connection():
    config = load_config()

    return psycopg.connect(
        host=config["DB_HOST"],
        port=config["DB_PORT"],
        dbname=config["DB_NAME"],
        user=config["DB_USER"],
        password=config["DB_PASSWORD"]
    )


# Проверка подключения
if __name__ == "__main__":
    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(
                "SELECT current_database(), current_user"
            )

            database, user = cursor.fetchone()

            print("Подключение к PostgreSQL успешно.")
            print("База данных:", database)
            print("Пользователь:", user)