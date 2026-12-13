CREATE TABLE priority_habits (
    id UUID PRIMARY KEY,
    emoji VARCHAR(16) NOT NULL,
    text VARCHAR(200) NOT NULL,
    position INT NOT NULL
);
