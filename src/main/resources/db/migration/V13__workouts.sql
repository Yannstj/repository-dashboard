-- Les événements existants appartiennent au calendrier général ; "workouts" est celui de la page Workouts
ALTER TABLE calendar_events
    ADD COLUMN calendar VARCHAR(10) NOT NULL DEFAULT 'general' CHECK (calendar IN ('general', 'workouts'));
ALTER TABLE calendar_events ALTER COLUMN calendar DROP DEFAULT;

-- Une ligne par jour de la semaine : le jour est la clé primaire
CREATE TABLE workout_days (
    day VARCHAR(9) PRIMARY KEY CHECK (day IN ('monday', 'tuesday', 'wednesday', 'thursday', 'friday', 'saturday', 'sunday')),
    emoji VARCHAR(16) NOT NULL,
    text VARCHAR(200) NOT NULL
);
