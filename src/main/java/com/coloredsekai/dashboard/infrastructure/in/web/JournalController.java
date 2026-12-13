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

import com.coloredsekai.dashboard.application.port.in.JournalUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/journal-entries")
@Tag(name = "Journal")
public class JournalController {

    private final JournalUseCase journal;

    public JournalController(JournalUseCase journal) {
        this.journal = journal;
    }

    @GetMapping
    @Operation(summary = "Lister les pages du journal, sans leur texte")
    @ApiResponse(responseCode = "200", description = "Pages triées de la plus récente à la plus ancienne")
    public List<JournalEntrySummaryResponse> list() {
        return journal.list().stream().map(JournalEntrySummaryResponse::from).toList();
    }

    @GetMapping("/{entryId}")
    @Operation(summary = "Lire une page du journal")
    @ApiResponse(responseCode = "200", description = "Page avec son texte")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Page inconnue")
    public JournalEntryResponse get(@PathVariable UUID entryId) {
        return JournalEntryResponse.from(journal.get(entryId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une page du journal")
    @ApiResponse(responseCode = "201", description = "Page créée")
    @ApiResponse(responseCode = "400", description = "Titre ou texte manquant ou trop long")
    public CreatedResponse create(@Valid @RequestBody JournalEntryRequest request) {
        return new CreatedResponse(journal.create(request.title(), request.content()));
    }

    // PUT : on remplace la page, rejouer la requête donne le même résultat
    @PutMapping("/{entryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Enregistrer une page du journal", description = "Remplace le titre et le texte")
    @ApiResponse(responseCode = "204", description = "Page enregistrée")
    @ApiResponse(responseCode = "400", description = "Identifiant, titre ou texte invalide")
    @ApiResponse(responseCode = "404", description = "Page inconnue")
    public void update(@PathVariable UUID entryId, @Valid @RequestBody JournalEntryRequest request) {
        journal.update(entryId, request.title(), request.content());
    }

    @DeleteMapping("/{entryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une page du journal")
    @ApiResponse(responseCode = "204", description = "Page supprimée")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Page inconnue")
    public void delete(@PathVariable UUID entryId) {
        journal.delete(entryId);
    }
}
