package com.coloredsekai.dashboard.application.port.in;

import com.coloredsekai.dashboard.domain.journal.NoteToSelf;

public interface NoteToSelfUseCase {

    // A note never written is empty
    NoteToSelf get();

    void save(String content);
}
