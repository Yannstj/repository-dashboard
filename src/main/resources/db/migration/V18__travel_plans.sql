CREATE TABLE trips (
    id UUID PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    image_url VARCHAR(2000) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    tag VARCHAR(10) NOT NULL CHECK (tag IN ('family', 'work')),
    CHECK (end_date >= start_date)
);

CREATE TABLE bucket_list_items (
    id UUID PRIMARY KEY,
    label VARCHAR(200) NOT NULL,
    done BOOLEAN NOT NULL,
    position INT NOT NULL
);

CREATE TABLE packing_items (
    id UUID PRIMARY KEY,
    label VARCHAR(200) NOT NULL,
    notes VARCHAR(500) NOT NULL,
    done BOOLEAN NOT NULL,
    position INT NOT NULL
);
