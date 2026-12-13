CREATE TABLE calendar_events (
    id UUID PRIMARY KEY,
    event_date DATE NOT NULL,
    title VARCHAR(100) NOT NULL,
    status VARCHAR(12) NOT NULL CHECK (status IN ('planned', 'in_progress', 'done', 'not_started')),
    comment TEXT NOT NULL
);

CREATE INDEX calendar_events_event_date_idx ON calendar_events (event_date);
