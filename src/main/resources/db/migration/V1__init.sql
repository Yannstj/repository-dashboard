CREATE TABLE habits (
    id          UUID        PRIMARY KEY,
    title       VARCHAR(50) NOT NULL,
    position    INT         NOT NULL,
    archived_at TIMESTAMPTZ
);

CREATE TABLE habit_entries (
    habit_id   UUID    NOT NULL REFERENCES habits(id),
    entry_date DATE    NOT NULL,
    done       BOOLEAN NOT NULL,
    PRIMARY KEY (habit_id, entry_date)
);
