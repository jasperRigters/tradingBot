CREATE TABLE sell_points
(
    id                BIGSERIAL PRIMARY KEY,
    sell_price        NUMERIC(18, 8),
    sell_amount       NUMERIC(18, 8),
    profit_percent    NUMERIC(18, 8),
    take_highest_number BOOLEAN DEFAULT TRUE,
    buy_point_id      BIGINT,
    order_id          BIGINT,
    parent_id         BIGINT,
    FOREIGN KEY (buy_point_id) REFERENCES buy_points (id),
    FOREIGN KEY (order_id) REFERENCES orders (id),
    FOREIGN KEY (parent_id) REFERENCES buy_points (id)
);
ALTER TABLE buy_points
    ADD COLUMN sell_point_id BIGINT;

ALTER TABLE buy_points
    ADD CONSTRAINT fk_buy_point_sell_points
        FOREIGN KEY (sell_point_id) REFERENCES sell_points(id);
