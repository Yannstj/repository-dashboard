-- Index partiel : l'unicité ne porte que sur les habitudes actives, une habitude archivée libère sa position
CREATE UNIQUE INDEX habits_active_position_key ON habits (position) WHERE archived_at IS NULL;
