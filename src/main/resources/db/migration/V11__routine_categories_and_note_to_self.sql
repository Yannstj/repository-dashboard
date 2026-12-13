-- Nouvelles routines : afternoon, self_care et supplement s'ajoutent à tracker, morning et evening
ALTER TABLE habits DROP CONSTRAINT habits_category_check;
ALTER TABLE habits ADD CONSTRAINT habits_category_check
    CHECK (category IN ('tracker', 'morning', 'afternoon', 'evening', 'self_care', 'supplement'));

-- Une seule note : la contrainte sur id garantit une unique ligne
CREATE TABLE note_to_self (
    id SMALLINT PRIMARY KEY CHECK (id = 1),
    content TEXT NOT NULL
);
