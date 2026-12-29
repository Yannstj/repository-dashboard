package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.image.ImageKind;
import com.coloredsekai.dashboard.domain.image.UserImage;

public interface UserImageRepository {

    void save(UserImage image);

    Optional<UserImage> findById(UUID id);

    // Oldest first
    List<UserImage> findByKind(ImageKind kind);

    List<UserImage> findAll();

    void delete(UUID id);
}
