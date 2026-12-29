-- Metadata of the images uploaded by a user (banner, profile photo); the bytes live in the image storage.
-- No unique constraint on (user_id, kind): a slideshow of profile photos may come later
CREATE TABLE user_images (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    kind VARCHAR(10) NOT NULL CHECK (kind IN ('banner', 'profile')),
    content_type VARCHAR(20) NOT NULL,
    size_bytes INT NOT NULL CHECK (size_bytes > 0),
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX user_images_user_id_idx ON user_images (user_id);
