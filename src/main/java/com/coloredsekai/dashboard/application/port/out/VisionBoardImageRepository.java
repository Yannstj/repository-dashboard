package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.VisionBoardImage;

public interface VisionBoardImageRepository {

    void save(VisionBoardImage image);

    Optional<VisionBoardImage> findById(UUID id);

    // Triées par position
    List<VisionBoardImage> findAll();

    int nextPosition();

    void delete(UUID id);
}
