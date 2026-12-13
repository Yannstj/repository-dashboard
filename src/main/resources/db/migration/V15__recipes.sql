CREATE TABLE recipes (
    id UUID PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    meal_type VARCHAR(10) NOT NULL CHECK (meal_type IN ('breakfast', 'lunch', 'dinner', 'snack')),
    image_url VARCHAR(2000) NOT NULL,
    ingredients TEXT NOT NULL,
    instructions TEXT NOT NULL,
    position INT NOT NULL
);
