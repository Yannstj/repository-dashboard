-- A third banner, shown in the sand theme
ALTER TABLE user_images DROP CONSTRAINT user_images_kind_check;
ALTER TABLE user_images ADD CONSTRAINT user_images_kind_check
    CHECK (kind IN ('banner', 'banner_sand', 'banner_dark', 'profile'));
