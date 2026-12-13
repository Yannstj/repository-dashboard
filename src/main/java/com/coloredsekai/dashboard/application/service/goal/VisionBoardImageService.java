package com.coloredsekai.dashboard.application.service.goal;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.VisionBoardImageUseCase;
import com.coloredsekai.dashboard.application.port.out.VisionBoardImageRepository;
import com.coloredsekai.dashboard.domain.goal.VisionBoardImage;

public class VisionBoardImageService implements VisionBoardImageUseCase {

    private final VisionBoardImageRepository visionBoardImageRepository;

    public VisionBoardImageService(VisionBoardImageRepository visionBoardImageRepository) {
        this.visionBoardImageRepository = visionBoardImageRepository;
    }

    @Override
    public List<VisionBoardImage> list() {
        return visionBoardImageRepository.findAll();
    }

    @Override
    public UUID add(String imageUrl) {
        VisionBoardImage image =
                new VisionBoardImage(UUID.randomUUID(), imageUrl, visionBoardImageRepository.nextPosition());
        visionBoardImageRepository.save(image);
        return image.id();
    }

    @Override
    public void remove(UUID id) {
        visionBoardImageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vision board image", id));
        visionBoardImageRepository.delete(id);
    }
}
