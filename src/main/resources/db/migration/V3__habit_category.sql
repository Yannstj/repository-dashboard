-- Existing habits become grid habits ("tracker")
ALTER TABLE habits
    ADD COLUMN category VARCHAR(10) NOT NULL DEFAULT 'tracker'
        CHECK (category IN ('tracker', 'morning', 'evening'));
ALTER TABLE habits ALTER COLUMN category DROP DEFAULT;

-- Position is now unique per category among active habits
DROP INDEX habits_active_position_key;
CREATE UNIQUE INDEX habits_active_category_position_key ON habits (category, position) WHERE archived_at IS NULL;
