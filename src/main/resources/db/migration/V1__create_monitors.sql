CREATE TABLE monitors (
    id               BIGSERIAL PRIMARY KEY,
    name             VARCHAR(100)  NOT NULL,
    url              VARCHAR(2048) NOT NULL,
    interval_seconds INTEGER       NOT NULL,
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT now()
);
