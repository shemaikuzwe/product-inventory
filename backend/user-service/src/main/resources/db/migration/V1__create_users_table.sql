CREATE TABLE users
(
    id           UUID                       NOT NULL DEFAULT gen_random_uuid(),
    name         VARCHAR(255)               NOT NULL,
    email        varchar(255) NOT NULL,
    email_verified boolean default  false,
    image text,

    created_at   TIMESTAMP(6) WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at   TIMESTAMP(6) WITH TIME ZONE NOT NULL DEFAULT now(),

    CONSTRAINT pk_price PRIMARY KEY (id)
);