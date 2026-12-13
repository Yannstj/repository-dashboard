package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.Media;
import com.coloredsekai.dashboard.domain.MediaKind;
import com.coloredsekai.dashboard.domain.WatchStatus;

public interface MediaUseCase {

    List<Media> list();

    // Added at the end of the list
    UUID create(
            MediaKind kind,
            String title,
            String posterUrl,
            String genre,
            int rating,
            WatchStatus status,
            LocalDate watchedOn,
            String review);

    // The type (show or movie) does not change: delete and recreate
    void update(
            UUID id,
            String title,
            String posterUrl,
            String genre,
            int rating,
            WatchStatus status,
            LocalDate watchedOn,
            String review);

    void delete(UUID id);
}
