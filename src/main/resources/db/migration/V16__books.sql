CREATE TABLE books (
    id UUID PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(100) NOT NULL,
    cover_url VARCHAR(2000) NOT NULL,
    genre VARCHAR(50) NOT NULL,
    rating SMALLINT NOT NULL CHECK (rating BETWEEN 0 AND 5),
    finished_on DATE,
    review TEXT NOT NULL,
    position INT NOT NULL
);

-- Les lignes "Current Reads" et "Up Next" : un emoji et une phrase libre
CREATE TABLE reading_list_items (
    id UUID PRIMARY KEY,
    list VARCHAR(10) NOT NULL CHECK (list IN ('current', 'up_next')),
    emoji VARCHAR(16) NOT NULL,
    text VARCHAR(200) NOT NULL,
    position INT NOT NULL
);
