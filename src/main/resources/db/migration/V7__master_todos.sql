CREATE TABLE master_todos (
    id UUID PRIMARY KEY,
    label VARCHAR(200) NOT NULL,
    done BOOLEAN NOT NULL,
    position INT NOT NULL
);
