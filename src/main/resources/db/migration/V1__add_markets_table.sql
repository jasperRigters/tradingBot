CREATE TABLE markets
(
    id       BIGSERIAL PRIMARY KEY,
    name     VARCHAR(255),
    symbol   VARCHAR(255) NOT NULL UNIQUE,
    decimals INTEGER
);

