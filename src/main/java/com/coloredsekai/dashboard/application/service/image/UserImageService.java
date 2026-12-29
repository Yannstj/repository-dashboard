package com.coloredsekai.dashboard.application.service.image;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.UserImageUseCase;
import com.coloredsekai.dashboard.application.port.out.ImageStorage;
import com.coloredsekai.dashboard.application.port.out.UserImageRepository;
import com.coloredsekai.dashboard.domain.image.ImageContent;
import com.coloredsekai.dashboard.domain.image.ImageKind;
import com.coloredsekai.dashboard.domain.image.UserImage;

public class UserImageService implements UserImageUseCase {

    private final UserImageRepository userImageRepository;
    private final ImageStorage imageStorage;
    private final Clock clock;

    public UserImageService(UserImageRepository userImageRepository, ImageStorage imageStorage, Clock clock) {
        this.userImageRepository = userImageRepository;
        this.imageStorage = imageStorage;
        this.clock = clock;
    }

    @Override
    public List<UserImage> list(ImageKind kind) {
        return kind == null ? userImageRepository.findAll() : userImageRepository.findByKind(kind);
    }

    @Override
    public UserImage replace(ImageKind kind, byte[] content) {
        UserImage image = UserImage.create(kind, content, Instant.now(clock));
        List<UserImage> previous = userImageRepository.findByKind(kind);
        // The new image is fully stored before the old ones go: a failure keeps the previous image
        imageStorage.store(image.id(), content);
        userImageRepository.save(image);
        previous.forEach(this::remove);
        return image;
    }

    @Override
    public void reset(ImageKind kind) {
        userImageRepository.findByKind(kind).forEach(this::remove);
    }

    @Override
    public ImageContent content(UUID imageId) {
        UserImage image = userImageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Image", imageId));
        return new ImageContent(image.contentType(), imageStorage.load(imageId));
    }

    private void remove(UserImage image) {
        userImageRepository.delete(image.id());
        imageStorage.delete(image.id());
    }
}
