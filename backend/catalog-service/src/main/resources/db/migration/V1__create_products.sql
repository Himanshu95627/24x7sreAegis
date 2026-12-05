CREATE TABLE products (
    id UUID PRIMARY KEY,

    name VARCHAR(255) NOT NULL,

    description TEXT,

    price NUMERIC(19, 2) NOT NULL,

    currency VARCHAR(3) NOT NULL,

    stock INTEGER NOT NULL,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL,

    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT chk_products_price_non_negative
        CHECK (price >= 0),

    CONSTRAINT chk_products_stock_non_negative
        CHECK (stock >= 0)
);

CREATE INDEX idx_products_name
    ON products(name);

CREATE INDEX idx_products_created_at
    ON products(created_at);