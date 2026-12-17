CREATE TABLE IF NOT EXISTS employees (
    id         UUID                     PRIMARY KEY,
    code       VARCHAR(20)              NOT NULL,
    code_upper VARCHAR(20)              NOT NULL UNIQUE,
    full_name  VARCHAR(80)              NOT NULL,
    active     BOOLEAN                  NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS teams (
    id         UUID                     PRIMARY KEY,
    name       VARCHAR(60)              NOT NULL,
    name_lower VARCHAR(60)              NOT NULL UNIQUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS team_members (
    team_id     UUID NOT NULL REFERENCES teams (id),
    employee_id UUID NOT NULL REFERENCES employees (id),
    PRIMARY KEY (team_id, employee_id)
);
