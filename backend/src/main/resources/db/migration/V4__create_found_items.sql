CREATE TABLE found_items (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    description         TEXT        NOT NULL,
    date_found          DATE        NOT NULL,
    status              VARCHAR(20) NOT NULL CHECK (status IN ('IN_STORAGE', 'RETURNED')),
    category_id         BIGINT      NOT NULL REFERENCES categories (id),
    found_location_id   BIGINT      NOT NULL REFERENCES locations (id),
    storage_location_id BIGINT      NOT NULL REFERENCES locations (id),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);
