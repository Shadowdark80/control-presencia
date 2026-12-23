CREATE TABLE IF NOT EXISTS schedules (
    id         UUID        PRIMARY KEY,
    name       VARCHAR(60) NOT NULL,
    name_lower VARCHAR(60) NOT NULL UNIQUE,
    type       VARCHAR(20) NOT NULL,
    definition TEXT        NOT NULL
);

CREATE TABLE IF NOT EXISTS calendars (
    id         UUID        PRIMARY KEY,
    name       VARCHAR(60) NOT NULL,
    name_lower VARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS holidays (
    calendar_id  UUID         NOT NULL REFERENCES calendars (id),
    holiday_date DATE         NOT NULL,
    description  VARCHAR(120) NOT NULL,
    PRIMARY KEY (calendar_id, holiday_date)
);

CREATE TABLE IF NOT EXISTS assignments (
    id            UUID        PRIMARY KEY,
    assignee_type VARCHAR(10) NOT NULL,
    assignee_id   UUID        NOT NULL,
    schedule_id   UUID        NOT NULL REFERENCES schedules (id),
    valid_from    DATE        NOT NULL,
    valid_to      DATE,
    calendar_id   UUID        REFERENCES calendars (id)
);

CREATE INDEX IF NOT EXISTS assignments_assignee ON assignments (assignee_id)
