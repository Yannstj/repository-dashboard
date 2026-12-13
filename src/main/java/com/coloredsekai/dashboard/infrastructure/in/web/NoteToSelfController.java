package com.coloredsekai.dashboard.infrastructure.in.web;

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
    @Operation(summary = "Lire la note", description = "Une note jamais écrite renvoie un texte vide")
    @ApiResponse(responseCode = "200", description = "Note actuelle")
    public NoteToSelfResponse get() {
        return NoteToSelfResponse.from(noteToSelf.get());
    }

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Enregistrer la note", description = "Remplace le texte existant")
    @ApiResponse(responseCode = "204", description = "Note enregistrée")
    @ApiResponse(responseCode = "400", description = "Texte manquant ou trop long")
    public void save(@Valid @RequestBody NoteToSelfRequest request) {
        noteToSelf.save(request.content());
    }
}
