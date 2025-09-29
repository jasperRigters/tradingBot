CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       name VARCHAR(255),
                       available_balance NUMERIC(18, 8),
                       fees_paid NUMERIC(18, 8),
                       currency VARCHAR(255),
                       following VARCHAR(255),
                       order_id BIGINT,
                       FOREIGN KEY (order_id) REFERENCES orders(id)
                   );
ALTER TABLE orders
    ADD COLUMN user_id BIGINT;

ALTER TABLE orders
    ADD CONSTRAINT fk_orders_user
        FOREIGN KEY (user_id) REFERENCES users(id);

INSERT INTO users (name, available_balance, currency)
  VALUES ('jasper', 1000, 'EUR');





