CREATE TABLE diary_entries
(
    id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id      bigint      NOT NULL,
    name         text        NOT NULL,
    meal         text        NOT NULL,
    source       text        NOT NULL,
    weight       double precision,
    kcal         double precision,
    protein      double precision,
    carbohydrate double precision,
    fat          double precision,
    date         date        NOT NULL,
    created_at   timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT user_foreign_key FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT meal_check CHECK (meal in ('BREAKFAST', 'LUNCH', 'DINNER', 'SNACK')),
    CONSTRAINT source_check CHECK (source in ('MANUAL')),
    CONSTRAINT positive_weight_check CHECK ( weight > 0 ),
    CONSTRAINT nonnegative_kcal_check CHECK ( kcal >= 0 ),
    CONSTRAINT nonnegative_protein_check CHECK ( protein >= 0 ),
    CONSTRAINT nonnegative_carbohydrate_check CHECK ( carbohydrate >= 0 ),
    CONSTRAINT nonnegative_fat_check CHECK ( fat >= 0 )
);

CREATE INDEX diary_entries_user_date ON diary_entries (user_id, date);
