-- Every row now belongs to a user (the "sub" claim of the Keycloak JWT).
-- NOT NULL without default: the database must be empty when this migration runs (reset it beforehand).

ALTER TABLE habits ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE habit_entries ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE calendar_events ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE master_todos ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE planner_tasks ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE planner_highlights ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE journal_entries ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE priority_habits ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE goals ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE vision_board_images ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE meal_ideas ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE grocery_items ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE recipes ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE books ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE reading_list_items ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE media ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE trips ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE bucket_list_items ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE packing_items ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE daily_check_ins ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE workout_days ADD COLUMN user_id UUID NOT NULL;
ALTER TABLE note_to_self ADD COLUMN user_id UUID NOT NULL;

CREATE INDEX habits_user_id_idx ON habits (user_id);
CREATE INDEX habit_entries_user_id_idx ON habit_entries (user_id);
CREATE INDEX calendar_events_user_id_idx ON calendar_events (user_id);
CREATE INDEX master_todos_user_id_idx ON master_todos (user_id);
CREATE INDEX planner_tasks_user_id_idx ON planner_tasks (user_id);
CREATE INDEX planner_highlights_user_id_idx ON planner_highlights (user_id);
CREATE INDEX journal_entries_user_id_idx ON journal_entries (user_id);
CREATE INDEX priority_habits_user_id_idx ON priority_habits (user_id);
CREATE INDEX goals_user_id_idx ON goals (user_id);
CREATE INDEX vision_board_images_user_id_idx ON vision_board_images (user_id);
CREATE INDEX meal_ideas_user_id_idx ON meal_ideas (user_id);
CREATE INDEX grocery_items_user_id_idx ON grocery_items (user_id);
CREATE INDEX recipes_user_id_idx ON recipes (user_id);
CREATE INDEX books_user_id_idx ON books (user_id);
CREATE INDEX reading_list_items_user_id_idx ON reading_list_items (user_id);
CREATE INDEX media_user_id_idx ON media (user_id);
CREATE INDEX trips_user_id_idx ON trips (user_id);
CREATE INDEX bucket_list_items_user_id_idx ON bucket_list_items (user_id);
CREATE INDEX packing_items_user_id_idx ON packing_items (user_id);

-- Singleton and per-key tables: the key becomes per user
ALTER TABLE note_to_self DROP CONSTRAINT note_to_self_pkey;
ALTER TABLE note_to_self DROP COLUMN id;
ALTER TABLE note_to_self ADD PRIMARY KEY (user_id);

ALTER TABLE workout_days DROP CONSTRAINT workout_days_pkey;
ALTER TABLE workout_days ADD PRIMARY KEY (user_id, day);

ALTER TABLE daily_check_ins DROP CONSTRAINT daily_check_ins_pkey;
ALTER TABLE daily_check_ins ADD PRIMARY KEY (user_id, check_in_date);

-- Positions of active habits are unique per user and category
DROP INDEX habits_active_category_position_key;
CREATE UNIQUE INDEX habits_active_user_category_position_key
    ON habits (user_id, category, position) WHERE archived_at IS NULL;
