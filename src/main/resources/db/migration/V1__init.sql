CREATE TABLE habits (
    id          UUID        PRIMARY KEY,
    title       VARCHAR(50) NOT NULL,
    position    INT         NOT NULL,
    -- Soft delete: archived_at = NULL means the habit is active
    archived_at TIMESTAMPTZ
);

CREATE TABLE habit_entries (
    habit_id   UUID    NOT NULL REFERENCES habits(id),
    entry_date DATE    NOT NULL,
    done       BOOLEAN NOT NULL,
    -- Composite key: the pair identifies the row 
    PRIMARY KEY (habit_id, entry_date)
);
