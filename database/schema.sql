PRAGMA foreign_keys = ON;

-- Категории аттракционов
CREATE TABLE IF NOT EXISTS categories (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL UNIQUE
);

-- Аттракционы
CREATE TABLE IF NOT EXISTS attractions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    category_id INTEGER NOT NULL,
    name TEXT NOT NULL UNIQUE,
    price INTEGER NOT NULL CHECK (price > 0),
    min_age INTEGER NOT NULL CHECK (min_age >= 0),
    min_height INTEGER NOT NULL CHECK (min_height >= 0),
    is_available INTEGER NOT NULL DEFAULT 1
        CHECK (is_available IN (0, 1)),

    FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- Продажи билетов
CREATE TABLE IF NOT EXISTS sales (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    attraction_id INTEGER NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price INTEGER NOT NULL CHECK (unit_price > 0),
    total_price INTEGER NOT NULL
        CHECK (total_price = quantity * unit_price),
    payment_type TEXT NOT NULL
        CHECK (payment_type IN ('Наличные', 'Карта')),
    sale_date TEXT NOT NULL
        DEFAULT (datetime('now', 'localtime')),

    FOREIGN KEY (attraction_id) REFERENCES attractions(id)
);