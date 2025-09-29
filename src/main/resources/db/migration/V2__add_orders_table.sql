CREATE TABLE orders (
                        id BIGSERIAL PRIMARY KEY,
                        side VARCHAR(255),
                        amount NUMERIC(18, 8),
                        price NUMERIC(18, 8),
                        clientOrderId VARCHAR(255),
                        currency VARCHAR(255),
                        created BIGINT,
                        updated BIGINT,
                        fee NUMERIC(18, 8),
                        status VARCHAR(255),
                        market_id BIGINT,
                        FOREIGN KEY (market_id) REFERENCES markets(id)
);

