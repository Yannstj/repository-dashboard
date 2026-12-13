package com.coloredsekai.dashboard.infrastructure.in.web.media;

import com.coloredsekai.dashboard.infrastructure.in.web.shared.CreatedResponse;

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
import com.coloredsekai.dashboard.domain.media.MediaKind;
import com.coloredsekai.dashboard.domain.media.WatchStatus;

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
    @Operation(summary = "List shows and movies", description = "All statuses, sorted by position")
    @ApiResponse(responseCode = "200", description = "Shows and movies with their sheet")
    public List<MediaResponse> list() {
        return media.list().stream().map(MediaResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a show or movie to the end of the list")
    @ApiResponse(responseCode = "201", description = "Title created")
    @ApiResponse(responseCode = "400", description = "Invalid type, title, poster, genre, rating, status or review")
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
    @Operation(summary = "Update a show or movie", description = "Replaces all its fields except its type")
    @ApiResponse(responseCode = "204", description = "Title updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, title, poster, genre, rating, status or review")
    @ApiResponse(responseCode = "404", description = "Title not found")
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
    @Operation(summary = "Delete a show or movie")
    @ApiResponse(responseCode = "204", description = "Title deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Title not found")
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
