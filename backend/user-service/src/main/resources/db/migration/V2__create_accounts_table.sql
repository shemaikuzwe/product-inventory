CREATE TABLE accounts
(
    id         uuid         not null default gen_random_uuid(),
    provider   varchar(255) not null,
    user_id    uuid references users (id),
    password   text,
    account_id text,
    unique (provider, user_id)
);