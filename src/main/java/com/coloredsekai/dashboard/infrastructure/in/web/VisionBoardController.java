package com.coloredsekai.dashboard.infrastructure.in.web;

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

import com.coloredsekai.dashboard.application.port.in.VisionBoardUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/vision-board-images")
@Tag(name = "Vision board")
public class VisionBoardController {

    private final VisionBoardUseCase visionBoard;

    public VisionBoardController(VisionBoardUseCase visionBoard) {
        this.visionBoard = visionBoard;
    }

    @GetMapping
    @Operation(summary = "Lister les images du vision board")
    @ApiResponse(responseCode = "200", description = "Images triées par position")
    public List<VisionBoardImageResponse> list() {
        return visionBoard.list().stream().map(VisionBoardImageResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter une image en fin de liste")
    @ApiResponse(responseCode = "201", description = "Image ajoutée")
    @ApiResponse(responseCode = "400", description = "Adresse manquante ou invalide")
    public CreatedResponse create(@Valid @RequestBody VisionBoardImageRequest request) {
        return new CreatedResponse(visionBoard.add(request.imageUrl()));
    }

    @DeleteMapping("/{imageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Retirer une image")
    @ApiResponse(responseCode = "204", description = "Image retirée")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Image inconnue")
    public void delete(@PathVariable UUID imageId) {
        visionBoard.remove(imageId);
    }
}
