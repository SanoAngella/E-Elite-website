ALTER TABLE products ADD COLUMN price_rwf BIGINT CHECK (price_rwf BETWEEN 1 AND 10000000000);
ALTER TABLE products ADD COLUMN stock INTEGER CHECK (stock >= 0);
ALTER TABLE products ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

CREATE TABLE store_orders (
    reference VARCHAR(36) PRIMARY KEY,
    request_key VARCHAR(36) NOT NULL UNIQUE,
    customer_name VARCHAR(150) NOT NULL,
    email VARCHAR(254) NOT NULL,
    phone VARCHAR(40) NOT NULL,
    delivery_address VARCHAR(500) NOT NULL,
    total_rwf BIGINT NOT NULL CHECK (total_rwf > 0),
    status VARCHAR(16) NOT NULL CHECK (status IN ('PENDING','CONFIRMED','CANCELLED','FULFILLED')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX store_orders_created ON store_orders(created_at);
CREATE TABLE order_items (
    reference VARCHAR(36) NOT NULL REFERENCES store_orders(reference),
    product_id BIGINT NOT NULL REFERENCES products(id),
    product_name VARCHAR(255) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity BETWEEN 1 AND 999),
    unit_rwf BIGINT NOT NULL CHECK (unit_rwf > 0),
    PRIMARY KEY (reference, product_id)
);
CREATE INDEX order_items_product ON order_items(product_id);
