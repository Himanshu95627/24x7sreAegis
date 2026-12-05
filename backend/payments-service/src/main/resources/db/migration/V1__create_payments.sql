CREATE TABLE payments (
    id UUID PRIMARY KEY,

    order_id UUID NOT NULL,

    amount NUMERIC(19, 2) NOT NULL,

    currency VARCHAR(3) NOT NULL,

    idempotency_key VARCHAR(255) NOT NULL,

    status VARCHAR(50) NOT NULL,

    provider_reference VARCHAR(255),

    created_at TIMESTAMP WITH TIME ZONE NOT NULL,

    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT uk_payments_idempotency_key
        UNIQUE (idempotency_key),

    CONSTRAINT chk_payments_amount_positive
        CHECK (amount > 0)
);

CREATE INDEX idx_payments_order_id
    ON payments(order_id);

CREATE INDEX idx_payments_status
    ON payments(status);

CREATE TABLE payment_attempts (
    id UUID PRIMARY KEY,

    payment_id UUID NOT NULL,

    status VARCHAR(30) NOT NULL,

    requested_outcome VARCHAR(30) NOT NULL,

    provider_reference VARCHAR(255),
    operation VARCHAR(30) NULL,

    failure_reason VARCHAR(1000),

    created_at TIMESTAMP WITH TIME ZONE NOT NULL,

    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT fk_payment_attempts_payment
        FOREIGN KEY (payment_id)
        REFERENCES payments(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_payment_attempts_payment_id
    ON payment_attempts(payment_id);