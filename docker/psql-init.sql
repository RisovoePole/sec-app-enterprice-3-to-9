CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY,
    customer_email VARCHAR(255) NOT NULL,
    product VARCHAR(255) NOT NULL,
    quantity INT NOT NULL,
    total NUMERIC(12,2) NOT NULL,
    status VARCHAR(50) NOT NULL
);
