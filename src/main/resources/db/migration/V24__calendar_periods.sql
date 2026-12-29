-- Colored ranges of days (holidays, work, courses…), shown as the background of the calendar cells
CREATE TABLE calendar_periods (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    label VARCHAR(50) NOT NULL,
    color VARCHAR(10) NOT NULL CHECK (color IN ('pink', 'peach', 'yellow', 'green', 'blue', 'violet')),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    CHECK (end_date >= start_date)
);

CREATE INDEX calendar_periods_user_id_idx ON calendar_periods (user_id);
