-- Un check-in par jour : la date est la clé primaire
CREATE TABLE daily_check_ins (
    check_in_date DATE PRIMARY KEY,
    gratitude TEXT NOT NULL,
    affirmation TEXT NOT NULL,
    breakfast TEXT NOT NULL,
    lunch TEXT NOT NULL,
    dinner TEXT NOT NULL,
    snacks TEXT NOT NULL
);
