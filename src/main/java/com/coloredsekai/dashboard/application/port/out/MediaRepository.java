package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.Media;

public interface MediaRepository {

    // Crée le titre si son id est inconnu, le met à jour sinon (upsert)
    void save(Media media);

    Optional<Media> findById(UUID id);

    // Triés par position
    List<Media> findAll();

    int nextPosition();

    void delete(UUID id);
}
