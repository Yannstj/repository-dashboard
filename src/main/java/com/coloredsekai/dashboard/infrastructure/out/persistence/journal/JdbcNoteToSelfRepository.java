package com.coloredsekai.dashboard.infrastructure.out.persistence.journal;

import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.NoteToSelfRepository;
import com.coloredsekai.dashboard.domain.journal.NoteToSelf;
import com.coloredsekai.dashboard.infrastructure.security.CurrentUser;

@Repository
class JdbcNoteToSelfRepository implements NoteToSelfRepository {

    private final JdbcClient jdbc;
    private final CurrentUser currentUser;

    JdbcNoteToSelfRepository(JdbcClient jdbc, CurrentUser currentUser) {
        this.jdbc = jdbc;
        this.currentUser = currentUser;
    }

    @Override
    public Optional<NoteToSelf> find() {
        return jdbc.sql("SELECT content FROM note_to_self WHERE user_id = :userId")
                .param("userId", currentUser.id())
                .query((rs, rowNum) -> new NoteToSelf(rs.getString("content")))
                .optional();
    }

    @Override
    public void save(NoteToSelf note) {
        jdbc.sql("""
                INSERT INTO note_to_self (content, user_id) VALUES (:content, :userId)
                ON CONFLICT (user_id) DO UPDATE SET content = EXCLUDED.content
                """)
                .param("userId", currentUser.id())
                .param("content", note.content())
                .update();
    }
}
