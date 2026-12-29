-- Optional times of an event: none (all day), a start, or a start and an end
ALTER TABLE calendar_events ADD COLUMN start_time TIME;
ALTER TABLE calendar_events ADD COLUMN end_time TIME;
ALTER TABLE calendar_events ADD CONSTRAINT calendar_events_times_check
    CHECK (end_time IS NULL OR (start_time IS NOT NULL AND end_time >= start_time));
