-- New routines: afternoon, self_care and supplement join tracker, morning and evening
ALTER TABLE habits DROP CONSTRAINT habits_category_check;
ALTER TABLE habits ADD CONSTRAINT habits_category_check
    CHECK (category IN ('tracker', 'morning', 'afternoon', 'evening', 'self_care', 'supplement'));

-- A single note: the constraint on id guarantees a single row
CREATE TABLE note_to_self (
    id SMALLINT PRIMARY KEY CHECK (id = 1),
    content TEXT NOT NULL
);
