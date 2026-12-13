package com.coloredsekai.dashboard.application.port.in;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.goal.VisionBoardImage;

public interface VisionBoardImageUseCase {

    List<VisionBoardImage> list();

    // Added at the end of the list
    UUID add(String imageUrl);

    void remove(UUID id);
}
