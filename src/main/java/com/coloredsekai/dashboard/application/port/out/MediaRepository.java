package com.coloredsekai.dashboard.application.port.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.media.Media;

public interface MediaRepository {

    // Creates the title if its id is unknown, updates it otherwise (upsert)
    void save(Media media);

    Optional<Media> findById(UUID id);

    // Sorted by position
    List<Media> findAll();

    // Titles with the watched status, watched between the two days (inclusive)
    List<Media> findWatchedBetween(LocalDate from, LocalDate to);

    int nextPosition();

    void delete(UUID id);
}
