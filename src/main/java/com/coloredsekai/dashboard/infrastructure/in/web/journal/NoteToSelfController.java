package com.coloredsekai.dashboard.infrastructure.in.web.journal;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.NoteToSelfUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/note-to-self")
@Tag(name = "Note to self")
public class NoteToSelfController {

    private final NoteToSelfUseCase noteToSelf;

    public NoteToSelfController(NoteToSelfUseCase noteToSelf) {
        this.noteToSelf = noteToSelf;
    }

    @GetMapping
    @Operation(summary = "Read the note", description = "A note never written returns an empty text")
    @ApiResponse(responseCode = "200", description = "Current note")
    public NoteToSelfResponse get() {
        return NoteToSelfResponse.from(noteToSelf.get());
    }

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Save the note", description = "Replaces the existing text")
    @ApiResponse(responseCode = "204", description = "Note saved")
    @ApiResponse(responseCode = "400", description = "Missing or too long text")
    public void save(@Valid @RequestBody NoteToSelfRequest request) {
        noteToSelf.save(request.content());
    }
}
