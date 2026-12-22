CREATE TABLE auction_products (
    id BIGINT NOT NULL AUTO_INCREMENT,
    seller_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(500) NOT NULL,
    category VARCHAR(60) NOT NULL,
    starting_price DECIMAL(12, 2) NOT NULL,
    reserve_price DECIMAL(12, 2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_auction_products PRIMARY KEY (id)
);

INSERT INTO auction_products (seller_id, name, description, category, starting_price, reserve_price, status)
VALUES
    (101, 'Vintage Mechanical Watch', 'Classic 1970s Swiss timepiece', 'Collectibles', 5000.00, 15000.00, 'APPROVED'),
    (101, 'Pro DSLR Camera Kit', '24MP camera with 50mm lens', 'Electronics', 25000.00, 35000.00, 'PENDING_REVIEW');
