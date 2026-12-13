-- Existing events belong to the general calendar; "workouts" is the Workouts page calendar
ALTER TABLE calendar_events
    ADD COLUMN calendar VARCHAR(10) NOT NULL DEFAULT 'general' CHECK (calendar IN ('general', 'workouts'));
ALTER TABLE calendar_events ALTER COLUMN calendar DROP DEFAULT;

-- One row per day of the week: the day is the primary key
CREATE TABLE workout_days (
    day VARCHAR(9) PRIMARY KEY CHECK (day IN ('monday', 'tuesday', 'wednesday', 'thursday', 'friday', 'saturday', 'sunday')),
    emoji VARCHAR(16) NOT NULL,
    text VARCHAR(200) NOT NULL
);
