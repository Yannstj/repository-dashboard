-- Creation dates feed the statistics: a habit only counts from the day it exists.
-- Backfill: first ticked day of the habit (else now); start of the week for a task
ALTER TABLE habits ADD COLUMN created_at TIMESTAMPTZ;
UPDATE habits SET created_at = COALESCE(
    (SELECT MIN(entry_date)::timestamp AT TIME ZONE 'UTC' FROM habit_entries
     WHERE habit_entries.habit_id = habits.id AND habit_entries.done),
    now());
ALTER TABLE habits ALTER COLUMN created_at SET NOT NULL;

ALTER TABLE planner_tasks ADD COLUMN created_at TIMESTAMPTZ;
UPDATE planner_tasks SET created_at = week_start::timestamp AT TIME ZONE 'UTC';
ALTER TABLE planner_tasks ALTER COLUMN created_at SET NOT NULL;
