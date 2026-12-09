ALTER TABLE monitors ADD COLUMN status VARCHAR(10) NOT NULL DEFAULT 'UNKNOWN';
ALTER TABLE monitors ADD COLUMN consecutive_failures INTEGER NOT NULL DEFAULT 0;
ALTER TABLE monitors ADD COLUMN last_checked_at TIMESTAMPTZ;

CREATE TABLE check_results (
    id               BIGSERIAL PRIMARY KEY,
    monitor_id       BIGINT       NOT NULL REFERENCES monitors (id) ON DELETE CASCADE,
    checked_at       TIMESTAMPTZ  NOT NULL,
    up               BOOLEAN      NOT NULL,
    status_code      INTEGER,
    response_time_ms BIGINT       NOT NULL,
    error_message    VARCHAR(500)
);

CREATE INDEX idx_check_results_monitor_checked_at ON check_results (monitor_id, checked_at DESC);
