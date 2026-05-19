-- Schema for the catalog bounded context.
-- DB-first: this DDL is the source of truth; JPA entities are mapped to it and Hibernate runs in validate mode.

CREATE TABLE product (
    id              UUID            NOT NULL,
    name            VARCHAR(200)    NOT NULL,
    description     VARCHAR(2000),
    category        VARCHAR(32)     NOT NULL,
    price_amount    DECIMAL(19, 4)  NOT NULL,
    price_currency  VARCHAR(3)      NOT NULL,
    stock_quantity  INTEGER         NOT NULL,
    created_at      TIMESTAMP       NOT NULL,
    updated_at      TIMESTAMP       NOT NULL,
    CONSTRAINT pk_product PRIMARY KEY (id),
    CONSTRAINT ck_product_category CHECK (category IN ('FRUIT', 'VEGETABLE')),
    CONSTRAINT ck_product_price_non_negative CHECK (price_amount >= 0),
    CONSTRAINT ck_product_stock_non_negative CHECK (stock_quantity >= 0)
);

CREATE INDEX ix_product_category ON product (category);
CREATE INDEX ix_product_name ON product (name);
