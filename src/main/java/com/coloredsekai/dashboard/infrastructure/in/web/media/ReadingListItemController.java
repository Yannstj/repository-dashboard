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

import com.coloredsekai.dashboard.application.port.in.ReadingListItemUseCase;
import com.coloredsekai.dashboard.domain.media.ReadingList;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/reading-list-items")
@Tag(name = "Reading list items")
public class ReadingListItemController {

    private final ReadingListItemUseCase readingListItems;

    public ReadingListItemController(ReadingListItemUseCase readingListItems) {
        this.readingListItems = readingListItems;
    }

    @GetMapping
    @Operation(summary = "List reading rows", description = "Current Reads and Up Next, sorted by position")
    @ApiResponse(responseCode = "200", description = "Reading rows")
    public List<ReadingListItemResponse> list() {
        return readingListItems.list().stream().map(ReadingListItemResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a row to the end of the list")
    @ApiResponse(responseCode = "201", description = "Row created")
    @ApiResponse(responseCode = "400", description = "Invalid list, emoji or text")
    public CreatedResponse create(@Valid @RequestBody CreateReadingListItemRequest request) {
        return new CreatedResponse(
                readingListItems.create(ReadingList.fromValue(request.list()), request.emoji(), request.text()));
    }

    @PutMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update a row", description = "Replaces the emoji and text")
    @ApiResponse(responseCode = "204", description = "Row updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, emoji or text")
    @ApiResponse(responseCode = "404", description = "Row not found")
    public void update(@PathVariable UUID itemId, @Valid @RequestBody ReadingListItemRequest request) {
        readingListItems.update(itemId, request.emoji(), request.text());
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a row")
    @ApiResponse(responseCode = "204", description = "Row deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Row not found")
    public void delete(@PathVariable UUID itemId) {
        readingListItems.delete(itemId);
    }
}
