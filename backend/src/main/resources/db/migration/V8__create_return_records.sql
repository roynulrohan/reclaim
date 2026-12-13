CREATE TABLE return_records (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    item_id            BIGINT      NOT NULL UNIQUE REFERENCES found_items (id),
    inquiry_id         BIGINT      NOT NULL UNIQUE REFERENCES inquiries (id),
    completed_by       BIGINT      NOT NULL REFERENCES users (id),
    verification_notes TEXT        NOT NULL,
    returned_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);
