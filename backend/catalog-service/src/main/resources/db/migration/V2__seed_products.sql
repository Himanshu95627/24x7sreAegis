
WITH product_names AS (
    SELECT ARRAY[
        'Wireless Mouse',
        'Mechanical Keyboard',
        'USB-C Hub',
        'Laptop Stand',
        'Bluetooth Headphones',
        'Webcam',
        'Gaming Monitor',
        'External SSD',
        'Portable Speaker',
        'Power Bank',
        'Smart Watch',
        'Wireless Charger',
        'Desk Lamp',
        'Office Chair',
        'Backpack',
        'Running Shoes',
        'Water Bottle',
        'Coffee Maker',
        'Air Purifier',
        'Smart Bulb'
    ] AS names
)
INSERT INTO products (
    id,
    name,
    description,
    price,
    currency,
    stock,
    created_at,
    updated_at
)
SELECT
    gen_random_uuid(),
    names[((i - 1) % cardinality(names)) + 1]
        || ' ' || LPAD(i::TEXT, 3, '0'),
    'High-quality product designed for everyday use. Product reference: '
        || i,
    (499.00 + ((i * 137) % 50000) / 100.0)::NUMERIC(19, 2),
    'INR',
    ((i * 17) % 500) + 1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM generate_series(1, 200) AS series(i)
CROSS JOIN product_names;
