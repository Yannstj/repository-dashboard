package com.coloredsekai.dashboard.application.service.media;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.MediaUseCase;
import com.coloredsekai.dashboard.application.port.out.MediaRepository;
import com.coloredsekai.dashboard.domain.media.Media;
import com.coloredsekai.dashboard.domain.media.MediaKind;
import com.coloredsekai.dashboard.domain.media.WatchStatus;

public class MediaService implements MediaUseCase {

    private final MediaRepository mediaRepository;

    public MediaService(MediaRepository mediaRepository) {
        this.mediaRepository = mediaRepository;
    }

    @Override
    public List<Media> list() {
        return mediaRepository.findAll();
    }

    @Override
    public UUID create(
            MediaKind kind,
            String title,
            String posterUrl,
            String genre,
            int rating,
            WatchStatus status,
            LocalDate watchedOn,
            String review) {
        Media media = new Media(
                UUID.randomUUID(), kind, title, posterUrl, genre, rating, status, watchedOn, review, mediaRepository.nextPosition());
        mediaRepository.save(media);
        return media.id();
    }

    @Override
    public void update(
            UUID id,
            String title,
            String posterUrl,
            String genre,
            int rating,
            WatchStatus status,
            LocalDate watchedOn,
            String review) {
        Media existing = find(id);
        mediaRepository.save(new Media(
                id, existing.kind(), title, posterUrl, genre, rating, status, watchedOn, review, existing.position()));
    }

    @Override
    public void delete(UUID id) {
        find(id);
        mediaRepository.delete(id);
    }

    private Media find(UUID id) {
        return mediaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Media", id));
    }
}
