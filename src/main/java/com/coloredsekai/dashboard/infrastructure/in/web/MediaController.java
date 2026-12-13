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

import com.coloredsekai.dashboard.application.port.in.MediaUseCase;
import com.coloredsekai.dashboard.domain.MediaKind;
import com.coloredsekai.dashboard.domain.WatchStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/media")
@Tag(name = "TV and movies")
public class MediaController {

    private final MediaUseCase media;

    public MediaController(MediaUseCase media) {
        this.media = media;
    }

    @GetMapping
    @Operation(summary = "Lister les séries et films", description = "Tous statuts confondus, triés par position")
    @ApiResponse(responseCode = "200", description = "Séries et films avec leur fiche")
    public List<MediaResponse> list() {
        return media.list().stream().map(MediaResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter une série ou un film en fin de liste")
    @ApiResponse(responseCode = "201", description = "Titre créé")
    @ApiResponse(responseCode = "400", description = "Type, titre, affiche, genre, note, statut ou critique invalide")
    public CreatedResponse create(@Valid @RequestBody CreateMediaRequest request) {
        return new CreatedResponse(media.create(
                MediaKind.fromValue(request.kind()),
                request.title(),
                request.posterUrl(),
                request.genre(),
                rating(request.rating()),
                status(request.status()),
                request.watchedOn(),
                request.review()));
    }

    @PutMapping("/{mediaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Modifier une série ou un film", description = "Remplace tous ses champs sauf son type")
    @ApiResponse(responseCode = "204", description = "Titre modifié")
    @ApiResponse(responseCode = "400", description = "Identifiant, titre, affiche, genre, note, statut ou critique invalide")
    @ApiResponse(responseCode = "404", description = "Titre inconnu")
    public void update(@PathVariable UUID mediaId, @Valid @RequestBody MediaRequest request) {
        media.update(
                mediaId,
                request.title(),
                request.posterUrl(),
                request.genre(),
                rating(request.rating()),
                status(request.status()),
                request.watchedOn(),
                request.review());
    }

    @DeleteMapping("/{mediaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une série ou un film")
    @ApiResponse(responseCode = "204", description = "Titre supprimé")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Titre inconnu")
    public void delete(@PathVariable UUID mediaId) {
        media.delete(mediaId);
    }

    private static int rating(Integer value) {
        return value == null ? 0 : value;
    }

    private static WatchStatus status(String value) {
        return value == null ? WatchStatus.WATCHLIST : WatchStatus.fromValue(value);
    }
}
