package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.VisionBoardImage;

public interface VisionBoardUseCase {

    List<VisionBoardImage> list();

    // Ajoutée en fin de liste
    UUID add(String imageUrl);

    void remove(UUID id);
}
