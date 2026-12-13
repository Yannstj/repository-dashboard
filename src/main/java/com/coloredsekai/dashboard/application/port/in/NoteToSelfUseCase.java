package com.coloredsekai.dashboard.application.port.in;

import com.coloredsekai.dashboard.domain.NoteToSelf;

public interface NoteToSelfUseCase {

    // Une note jamais écrite est vide
    NoteToSelf get();

    void save(String content);
}
