package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.NoteToSelfRepository;
import com.coloredsekai.dashboard.domain.NoteToSelf;

@Repository
class JdbcNoteToSelfRepository implements NoteToSelfRepository {

    private final JdbcClient jdbc;

    JdbcNoteToSelfRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<NoteToSelf> find() {
        return jdbc.sql("SELECT content FROM note_to_self WHERE id = 1")
                .query((rs, rowNum) -> new NoteToSelf(rs.getString("content")))
                .optional();
    }

    @Override
    public void save(NoteToSelf note) {
        jdbc.sql("""
                INSERT INTO note_to_self (id, content) VALUES (1, :content)
                ON CONFLICT (id) DO UPDATE SET content = EXCLUDED.content
                """)
                .param("content", note.content())
                .update();
    }
}
