CREATE TABLE users
(
    id         bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sub        text UNIQUE NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);
