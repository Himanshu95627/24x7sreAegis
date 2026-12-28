-- Path is relative to the storefront, which serves the image files.
ALTER TABLE products ADD COLUMN image_url VARCHAR(500);

-- Seeded names look like 'Wireless Mouse 001' -> /images/products/wireless-mouse.webp
UPDATE products
SET image_url = '/images/products/'
        || lower(replace(regexp_replace(name, ' [0-9]{3}$', ''), ' ', '-'))
        || '.webp'
WHERE regexp_replace(name, ' [0-9]{3}$', '') IN (
    'Wireless Mouse', 'Mechanical Keyboard', 'USB-C Hub', 'Laptop Stand',
    'Bluetooth Headphones', 'Webcam', 'Gaming Monitor', 'External SSD',
    'Portable Speaker', 'Power Bank', 'Smart Watch', 'Wireless Charger',
    'Desk Lamp', 'Office Chair', 'Backpack', 'Running Shoes',
    'Water Bottle', 'Coffee Maker', 'Air Purifier', 'Smart Bulb'
);
