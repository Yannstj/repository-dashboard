-- Les tâches et les temps forts d'une semaine sont rangés par jour ; week_start est toujours un lundi
CREATE TABLE planner_tasks (
    id UUID PRIMARY KEY,
    week_start DATE NOT NULL,
    day VARCHAR(9) NOT NULL CHECK (day IN ('monday', 'tuesday', 'wednesday', 'thursday', 'friday', 'weekend')),
    label VARCHAR(200) NOT NULL,
    done BOOLEAN NOT NULL,
    position INT NOT NULL
);

CREATE INDEX planner_tasks_week_start_idx ON planner_tasks (week_start);

CREATE TABLE planner_highlights (
    id UUID PRIMARY KEY,
    week_start DATE NOT NULL,
    day VARCHAR(9) NOT NULL CHECK (day IN ('monday', 'tuesday', 'wednesday', 'thursday', 'friday', 'weekend')),
    emoji VARCHAR(16) NOT NULL,
    text VARCHAR(500) NOT NULL,
    position INT NOT NULL
);

CREATE INDEX planner_highlights_week_start_idx ON planner_highlights (week_start);
