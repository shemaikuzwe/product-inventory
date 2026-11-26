CREATE TABLE products
(
    id           UUID                       NOT NULL DEFAULT gen_random_uuid(),
    name         VARCHAR(255)               NOT NULL,
    price        NUMERIC(12, 2)             NOT NULL,
    qty_in_stock INTEGER                    NOT NULL DEFAULT 0,
    created_at   TIMESTAMP(6) WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at   TIMESTAMP(6) WITH TIME ZONE NOT NULL DEFAULT now(),

    CONSTRAINT pk_products PRIMARY KEY (id),
    CONSTRAINT chk_products_price_non_negative CHECK (price >= 0),
    CONSTRAINT chk_products_qty_non_negative CHECK (qty_in_stock >= 0)
);