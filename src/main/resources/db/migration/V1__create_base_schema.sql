CREATE TABLE department (
    id               UUID PRIMARY KEY,
    name             VARCHAR(120) NOT NULL UNIQUE,
    cost_center_code VARCHAR(30)  NOT NULL
);

CREATE TABLE position (
    id    UUID PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    level VARCHAR(30)  NOT NULL
);

CREATE TABLE employee (
    id            UUID PRIMARY KEY,
    name          VARCHAR(150) NOT NULL,
    email         VARCHAR(180) NOT NULL UNIQUE,
    department_id UUID         NOT NULL REFERENCES department (id),
    position_id   UUID         NOT NULL REFERENCES position (id),
    status        VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_employee_department ON employee (department_id);

CREATE TABLE employee_events (
    id          UUID PRIMARY KEY,
    employee_id UUID         NOT NULL,
    event_type  VARCHAR(60)  NOT NULL,
    payload     JSONB        NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_employee_events_employee ON employee_events (employee_id);

CREATE TABLE outbox_event (
    id             UUID PRIMARY KEY,
    aggregate_type VARCHAR(60) NOT NULL,
    aggregate_id   UUID        NOT NULL,
    event_type     VARCHAR(60) NOT NULL,
    payload        JSONB       NOT NULL,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    published_at   TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_outbox_unpublished ON outbox_event (created_at) WHERE published_at IS NULL;