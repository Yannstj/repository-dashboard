package com.coloredsekai.dashboard.infrastructure.in.web.journal;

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

import com.coloredsekai.dashboard.application.port.in.JournalEntryUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/journal-entries")
@Tag(name = "Journal entries")
public class JournalEntryController {

    private final JournalEntryUseCase journalEntries;

    public JournalEntryController(JournalEntryUseCase journalEntries) {
        this.journalEntries = journalEntries;
    }

    @GetMapping
    @Operation(summary = "List journal pages, without their text")
    @ApiResponse(responseCode = "200", description = "Pages sorted from newest to oldest")
    public List<JournalEntrySummaryResponse> list() {
        return journalEntries.list().stream().map(JournalEntrySummaryResponse::from).toList();
    }

    @GetMapping("/{entryId}")
    @Operation(summary = "Read a journal page")
    @ApiResponse(responseCode = "200", description = "Page with its text")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Page not found")
    public JournalEntryResponse get(@PathVariable UUID entryId) {
        return JournalEntryResponse.from(journalEntries.get(entryId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a journal page")
    @ApiResponse(responseCode = "201", description = "Page created")
    @ApiResponse(responseCode = "400", description = "Missing or too long title or text")
    public CreatedResponse create(@Valid @RequestBody JournalEntryRequest request) {
        return new CreatedResponse(journalEntries.create(request.title(), request.content()));
    }

    // PUT: the page is replaced, so replaying the request gives the same result
    @PutMapping("/{entryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Save a journal page", description = "Replaces the title and text")
    @ApiResponse(responseCode = "204", description = "Page saved")
    @ApiResponse(responseCode = "400", description = "Invalid ID, title or text")
    @ApiResponse(responseCode = "404", description = "Page not found")
    public void update(@PathVariable UUID entryId, @Valid @RequestBody JournalEntryRequest request) {
        journalEntries.update(entryId, request.title(), request.content());
    }

    @DeleteMapping("/{entryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a journal page")
    @ApiResponse(responseCode = "204", description = "Page deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Page not found")
    public void delete(@PathVariable UUID entryId) {
        journalEntries.delete(entryId);
    }
}
