INSERT INTO categories (name)
VALUES
    ('Детские'),
    ('Семейные'),
    ('Экстремальные')
ON CONFLICT (name) DO NOTHING;

INSERT INTO attractions (
    category_id, name, price, min_age,
    min_height, is_available
)
VALUES
    (
        (SELECT id FROM categories WHERE name = 'Детские'),
        'Детская карусель', 200, 3, 90, 1
    ),
    (
        (SELECT id FROM categories WHERE name = 'Детские'),
        'Детский паровозик', 250, 3, 90, 1
    ),
    (
        (SELECT id FROM categories WHERE name = 'Семейные'),
        'Колесо обозрения', 400, 0, 0, 1
    ),
    (
        (SELECT id FROM categories WHERE name = 'Семейные'),
        'Автодром', 350, 7, 120, 1
    ),
    (
        (SELECT id FROM categories WHERE name = 'Экстремальные'),
        'Американские горки', 600, 12, 140, 1
    ),
    (
        (SELECT id FROM categories WHERE name = 'Экстремальные'),
        'Башня свободного падения', 500, 14, 140, 0
    )
ON CONFLICT (name) DO NOTHING;