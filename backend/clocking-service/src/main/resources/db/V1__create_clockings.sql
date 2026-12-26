-- Append-only table: the service never updates nor deletes a clocking.
CREATE TABLE IF NOT EXISTS clockings (
    id          UUID                     PRIMARY KEY,
    employee_id UUID                     NOT NULL,
    type        VARCHAR(3)               NOT NULL,
    occurred_at TIMESTAMP                NOT NULL,
    origin      VARCHAR(20)              NOT NULL,
    note        VARCHAR(200),
    recorded_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS clockings_employee_time ON clockings (employee_id, occurred_at)
