package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.JournalEntryRepository;
import com.coloredsekai.dashboard.domain.JournalEntry;

@Repository
class JdbcJournalEntryRepository implements JournalEntryRepository {

    private final JdbcClient jdbc;

    JdbcJournalEntryRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(JournalEntry entry) {
        jdbc.sql("""
                INSERT INTO journal_entries (id, title, content, created_at, updated_at)
                VALUES (:id, :title, :content, :createdAt, :updatedAt)
                ON CONFLICT (id) DO UPDATE SET
                    title = EXCLUDED.title,
                    content = EXCLUDED.content,
                    updated_at = EXCLUDED.updated_at
                """)
                .param("id", entry.id())
                .param("title", entry.title())
                .param("content", entry.content())
                .param("createdAt", toOffsetDateTime(entry.createdAt()), Types.TIMESTAMP_WITH_TIMEZONE)
                .param("updatedAt", toOffsetDateTime(entry.updatedAt()), Types.TIMESTAMP_WITH_TIMEZONE)
                .update();
    }

    @Override
    public Optional<JournalEntry> findById(UUID id) {
        return jdbc.sql("SELECT id, title, content, created_at, updated_at FROM journal_entries WHERE id = :id")
                .param("id", id)
                .query((rs, rowNum) -> toEntry(rs))
                .optional();
    }

    @Override
    public List<JournalEntry> findAll() {
        return jdbc.sql("SELECT id, title, content, created_at, updated_at FROM journal_entries ORDER BY created_at DESC")
                .query((rs, rowNum) -> toEntry(rs))
                .list();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM journal_entries WHERE id = :id").param("id", id).update();
    }

    private static JournalEntry toEntry(ResultSet rs) throws SQLException {
        return new JournalEntry(
                rs.getObject("id", UUID.class),
                rs.getString("title"),
                rs.getString("content"),
                rs.getObject("created_at", OffsetDateTime.class).toInstant(),
                rs.getObject("updated_at", OffsetDateTime.class).toInstant());
    }

    // Le driver JDBC lit et écrit un TIMESTAMPTZ via OffsetDateTime, pas via Instant
    private static OffsetDateTime toOffsetDateTime(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }
}
