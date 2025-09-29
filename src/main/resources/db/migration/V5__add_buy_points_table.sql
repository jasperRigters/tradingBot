CREATE TABLE buy_points
(
    id                BIGSERIAL PRIMARY KEY,
    buy_price         NUMERIC(18, 8),
    buy_amount        NUMERIC(18, 8),
    repeat_on_sell    BOOLEAN DEFAULT FALSE,
    repeat_count      INTEGER,
    active            BOOLEAN DEFAULT TRUE,
    user_market_id    BIGINT,
    order_id          BIGINT,
    parent_id         BIGINT,
    FOREIGN KEY (user_market_id) REFERENCES user_markets (id),
    FOREIGN KEY (order_id) REFERENCES orders (id),
    FOREIGN KEY (parent_id) REFERENCES buy_points (id)
);
ALTER TABLE user_markets
    ADD COLUMN buy_point_id BIGINT;

ALTER TABLE user_markets
    ADD CONSTRAINT fk_user_market_buy_point
        FOREIGN KEY (buy_point_id) REFERENCES buy_points(id);
