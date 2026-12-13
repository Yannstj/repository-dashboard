package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.ReadingListUseCase;
import com.coloredsekai.dashboard.domain.ReadingList;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/reading-list-items")
@Tag(name = "Reading lists")
public class ReadingListController {

    private final ReadingListUseCase readingLists;

    public ReadingListController(ReadingListUseCase readingLists) {
        this.readingLists = readingLists;
    }

    @GetMapping
    @Operation(summary = "Lister les lignes de lecture", description = "Current Reads et Up Next, triées par position")
    @ApiResponse(responseCode = "200", description = "Lignes de lecture")
    public List<ReadingListItemResponse> list() {
        return readingLists.list().stream().map(ReadingListItemResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter une ligne en fin de liste")
    @ApiResponse(responseCode = "201", description = "Ligne créée")
    @ApiResponse(responseCode = "400", description = "Liste, emoji ou texte invalide")
    public CreatedResponse create(@Valid @RequestBody CreateReadingListItemRequest request) {
        return new CreatedResponse(
                readingLists.create(ReadingList.fromValue(request.list()), request.emoji(), request.text()));
    }

    @PutMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Modifier une ligne", description = "Remplace l'emoji et le texte")
    @ApiResponse(responseCode = "204", description = "Ligne modifiée")
    @ApiResponse(responseCode = "400", description = "Identifiant, emoji ou texte invalide")
    @ApiResponse(responseCode = "404", description = "Ligne inconnue")
    public void update(@PathVariable UUID itemId, @Valid @RequestBody ReadingListItemRequest request) {
        readingLists.update(itemId, request.emoji(), request.text());
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une ligne")
    @ApiResponse(responseCode = "204", description = "Ligne supprimée")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Ligne inconnue")
    public void delete(@PathVariable UUID itemId) {
        readingLists.delete(itemId);
    }
}
