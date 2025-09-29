CREATE TABLE user_markets
(
    id                    BIGSERIAL PRIMARY KEY,
    total_buy_amount      NUMERIC(18, 8),
    total_sell_amount     NUMERIC(18, 8),
    total_buy_price       NUMERIC(18, 8),
    total_sell_price      NUMERIC(18, 8),
    user_id               BIGINT,
    market_id             BIGINT,
    FOREIGN KEY (user_id) REFERENCES users (id),
    FOREIGN KEY (market_id) REFERENCES markets (id)
);

ALTER TABLE orders
    ADD COLUMN user_market_id BIGINT;

ALTER TABLE orders
    ADD CONSTRAINT fk_orders_user_market
        FOREIGN KEY (user_market_id) REFERENCES user_markets(id);

