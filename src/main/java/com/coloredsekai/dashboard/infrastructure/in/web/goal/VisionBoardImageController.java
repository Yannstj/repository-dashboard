package com.coloredsekai.dashboard.infrastructure.in.web.goal;

import com.coloredsekai.dashboard.infrastructure.in.web.shared.CreatedResponse;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.VisionBoardImageUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/vision-board-images")
@Tag(name = "Vision board images")
public class VisionBoardImageController {

    private final VisionBoardImageUseCase visionBoardImages;

    public VisionBoardImageController(VisionBoardImageUseCase visionBoardImages) {
        this.visionBoardImages = visionBoardImages;
    }

    @GetMapping
    @Operation(summary = "List vision board images")
    @ApiResponse(responseCode = "200", description = "Images sorted by position")
    public List<VisionBoardImageResponse> list() {
        return visionBoardImages.list().stream().map(VisionBoardImageResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add an image to the end of the list")
    @ApiResponse(responseCode = "201", description = "Image added")
    @ApiResponse(responseCode = "400", description = "Missing or invalid URL")
    public CreatedResponse create(@Valid @RequestBody VisionBoardImageRequest request) {
        return new CreatedResponse(visionBoardImages.add(request.imageUrl()));
    }

    @DeleteMapping("/{imageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove an image")
    @ApiResponse(responseCode = "204", description = "Image removed")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Image not found")
    public void delete(@PathVariable UUID imageId) {
        visionBoardImages.remove(imageId);
    }
}
