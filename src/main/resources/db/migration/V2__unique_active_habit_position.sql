-- Partial index: uniqueness only applies to active habits, an archived habit frees its position
CREATE UNIQUE INDEX habits_active_position_key ON habits (position) WHERE archived_at IS NULL;
