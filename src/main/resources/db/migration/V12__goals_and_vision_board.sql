CREATE TABLE goals (
    id UUID PRIMARY KEY,
    horizon VARCHAR(10) NOT NULL CHECK (horizon IN ('short_term', 'long_term')),
    emoji VARCHAR(16) NOT NULL,
    title VARCHAR(100) NOT NULL,
    image_url VARCHAR(2000) NOT NULL,
    status VARCHAR(20) NOT NULL
        CHECK (status IN ('not_started', 'getting_started', 'in_process', 'gaining_momentum', 'on_hold', 'accomplished')),
    position INT NOT NULL
);

CREATE TABLE vision_board_images (
    id UUID PRIMARY KEY,
    image_url VARCHAR(2000) NOT NULL,
    position INT NOT NULL
);
