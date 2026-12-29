-- A second banner, shown in dark mode: the kind value is longer and the list of kinds grows
ALTER TABLE user_images ALTER COLUMN kind TYPE VARCHAR(20);
ALTER TABLE user_images DROP CONSTRAINT user_images_kind_check;
ALTER TABLE user_images ADD CONSTRAINT user_images_kind_check
    CHECK (kind IN ('banner', 'banner_dark', 'profile'));
