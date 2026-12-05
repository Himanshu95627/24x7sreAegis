
CREATE SCHEMA IF NOT EXISTS order_service;

CREATE TABLE order_service.orders
(
    id          UUID PRIMARY KEY,
    customer_id VARCHAR(255) NOT NULL,
    currency    VARCHAR(3) NOT NULL,
    status      VARCHAR(40) NOT NULL,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    version     BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT chk_order_currency
        CHECK (currency ~ '^[A-Z]{3}$'),

    CONSTRAINT chk_order_status
        CHECK (status IN (
            'CREATED',
            'PENDING_PAYMENT',
            'CONFIRMED',
            'PAYMENT_FAILED',
            'CANCELLED'
        ))
);

CREATE TABLE order_service.order_items
(
    id           UUID PRIMARY KEY,
    order_id     UUID NOT NULL,
    product_id   UUID NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    quantity     INTEGER NOT NULL,
    unit_price   NUMERIC(19, 4) NOT NULL,

    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id)
        REFERENCES order_service.orders(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_order_item_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_order_item_price
        CHECK (unit_price >= 0)
);

CREATE INDEX idx_orders_customer_id
    ON order_service.orders(customer_id);

CREATE INDEX idx_orders_status
    ON order_service.orders(status);

CREATE INDEX idx_order_items_order_id
    ON order_service.order_items(order_id);
