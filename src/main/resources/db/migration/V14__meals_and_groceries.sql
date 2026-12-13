CREATE TABLE meal_ideas (
    id UUID PRIMARY KEY,
    meal_type VARCHAR(10) NOT NULL CHECK (meal_type IN ('breakfast', 'lunch', 'dinner', 'snack')),
    name VARCHAR(200) NOT NULL,
    position INT NOT NULL
);

CREATE TABLE grocery_items (
    id UUID PRIMARY KEY,
    category VARCHAR(30) NOT NULL CHECK (category IN (
        'produce', 'meat_seafood', 'bread_bakery', 'snacks', 'frozen_foods',
        'grains_rice_pasta', 'drinks', 'sauces_dressing_condiments', 'misc')),
    label VARCHAR(200) NOT NULL,
    done BOOLEAN NOT NULL,
    position INT NOT NULL
);
