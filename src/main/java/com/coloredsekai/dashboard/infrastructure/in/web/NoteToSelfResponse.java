package com.coloredsekai.dashboard.infrastructure.in.web;

import com.coloredsekai.dashboard.domain.NoteToSelf;

import io.swagger.v3.oas.annotations.media.Schema;

public record NoteToSelfResponse(
        @Schema(description = "Texte de la note, vide si jamais écrite")
        String content) {

    static NoteToSelfResponse from(NoteToSelf note) {
        return new NoteToSelfResponse(note.content());
    }
}
