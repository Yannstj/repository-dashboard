package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.Media;

public interface MediaRepository {

    // Creates the title if its id is unknown, updates it otherwise (upsert)
    void save(Media media);

    Optional<Media> findById(UUID id);

    // Sorted by position
    List<Media> findAll();

    int nextPosition();

    void delete(UUID id);
}
