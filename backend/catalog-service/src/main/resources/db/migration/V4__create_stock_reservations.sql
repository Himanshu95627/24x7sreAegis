-- One reservation per order. A RELEASED row stays behind so a late or repeated
-- request for the same order can neither take nor return stock twice.
CREATE TABLE stock_reservations (
    order_id   UUID PRIMARY KEY,
    status     VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_stock_reservations_status
        CHECK (status IN ('RESERVED', 'RELEASED'))
);

CREATE TABLE stock_reservation_items (
    order_id   UUID NOT NULL REFERENCES stock_reservations(order_id),
    product_id UUID NOT NULL,
    quantity   INTEGER NOT NULL CHECK (quantity > 0),

    PRIMARY KEY (order_id, product_id)
);
