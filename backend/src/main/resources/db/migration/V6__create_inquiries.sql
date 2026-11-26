CREATE TABLE inquiries (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    item_description TEXT         NOT NULL,
    date_lost        DATE,
    claimant_name    VARCHAR(100) NOT NULL,
    claimant_contact VARCHAR(255) NOT NULL,
    notes            TEXT,
    status           VARCHAR(20)  NOT NULL CHECK (status IN ('OPEN', 'CLOSED')),
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now()
);
