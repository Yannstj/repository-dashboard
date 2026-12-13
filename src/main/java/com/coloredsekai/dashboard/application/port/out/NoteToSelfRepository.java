package com.coloredsekai.dashboard.application.port.out;

import java.util.Optional;

import com.coloredsekai.dashboard.domain.journal.NoteToSelf;

public interface NoteToSelfRepository {

    Optional<NoteToSelf> find();

    void save(NoteToSelf note);
}
