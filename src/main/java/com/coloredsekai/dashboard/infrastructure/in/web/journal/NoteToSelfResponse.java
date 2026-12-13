package com.coloredsekai.dashboard.infrastructure.in.web.journal;

import com.coloredsekai.dashboard.domain.journal.NoteToSelf;

import io.swagger.v3.oas.annotations.media.Schema;

public record NoteToSelfResponse(
        @Schema(description = "Note text, empty if never written")
        String content) {

    static NoteToSelfResponse from(NoteToSelf note) {
        return new NoteToSelfResponse(note.content());
    }
}
