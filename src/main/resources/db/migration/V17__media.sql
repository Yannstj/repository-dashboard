-- TV shows and movies: a single table, the page sections are derived from the status.
-- rating is in half-stars (0 = not rated, 10 = 5 stars) so Letterboxd ratings can be imported
CREATE TABLE media (
    id UUID PRIMARY KEY,
    kind VARCHAR(5) NOT NULL CHECK (kind IN ('tv', 'movie')),
    title VARCHAR(200) NOT NULL,
    poster_url VARCHAR(2000) NOT NULL,
    genre VARCHAR(50) NOT NULL,
    rating SMALLINT NOT NULL CHECK (rating BETWEEN 0 AND 10),
    status VARCHAR(10) NOT NULL CHECK (status IN ('watchlist', 'up_next', 'watching', 'watched')),
    watched_on DATE,
    review TEXT NOT NULL,
    position INT NOT NULL
);
