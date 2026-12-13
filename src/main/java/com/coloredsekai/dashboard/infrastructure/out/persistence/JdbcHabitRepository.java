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

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.exception.PositionAlreadyTakenException;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.domain.Habit;
import com.coloredsekai.dashboard.domain.HabitCategory;
import com.coloredsekai.dashboard.domain.HabitId;
import com.coloredsekai.dashboard.domain.HabitName;

@Repository
class JdbcHabitRepository implements HabitRepository {

    private final JdbcClient jdbc;

    JdbcHabitRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(Habit habit) {
        try {
            jdbc.sql("""
                    INSERT INTO habits (id, title, position, category, created_at, archived_at)
                    VALUES (:id, :title, :position, :category, :createdAt, :archivedAt)
                    ON CONFLICT (id) DO UPDATE SET
                        title = EXCLUDED.title,
                        position = EXCLUDED.position,
                        category = EXCLUDED.category,
                        archived_at = EXCLUDED.archived_at
                    """)
                    .param("id", habit.id().value())
                    .param("title", habit.name().value())
                    .param("position", habit.position())
                    .param("category", habit.category().value())
                    .param("createdAt", toOffsetDateTime(habit.createdAt()), Types.TIMESTAMP_WITH_TIMEZONE)
                    .param("archivedAt", toOffsetDateTime(habit.archivedAt().orElse(null)), Types.TIMESTAMP_WITH_TIMEZONE)
                    .update();
        } catch (DuplicateKeyException e) {
            // Safety net: two simultaneous creations can both pass the service check
            throw new PositionAlreadyTakenException(habit.position());
        }
    }

    @Override
    public boolean existsActiveWithPosition(int position, HabitCategory category) {
        return jdbc.sql("""
                SELECT EXISTS (
                    SELECT 1 FROM habits
                    WHERE position = :position AND category = :category AND archived_at IS NULL)
                """)
                .param("position", position)
                .param("category", category.value())
                .query(Boolean.class)
                .single();
    }

    @Override
    public void delete(HabitId id) {
        jdbc.sql("DELETE FROM habits WHERE id = :id")
                .param("id", id.value())
                .update();
    }

    @Override
    public Optional<Habit> findById(HabitId id) {
        return jdbc.sql("SELECT id, title, position, category, created_at, archived_at FROM habits WHERE id = :id")
                .param("id", id.value())
                .query(this::toHabit)
                .optional();
    }

    @Override
    public List<Habit> findAllActive(HabitCategory category) {
        return jdbc.sql("""
                SELECT id, title, position, category, created_at, archived_at FROM habits
                WHERE category = :category AND archived_at IS NULL
                ORDER BY position
                """)
                .param("category", category.value())
                .query(this::toHabit)
                .list();
    }

    @Override
    public List<Habit> findAllActive() {
        return jdbc.sql("""
                SELECT id, title, position, category, created_at, archived_at FROM habits
                WHERE archived_at IS NULL
                ORDER BY category, position
                """)
                .query(this::toHabit)
                .list();
    }

    private Habit toHabit(ResultSet rs, int rowNum) throws SQLException {
        OffsetDateTime archivedAt = rs.getObject("archived_at", OffsetDateTime.class);
        return Habit.restore(
                new HabitId(rs.getObject("id", UUID.class)),
                new HabitName(rs.getString("title")),
                rs.getInt("position"),
                HabitCategory.fromValue(rs.getString("category")),
                rs.getObject("created_at", OffsetDateTime.class).toInstant(),
                archivedAt == null ? null : archivedAt.toInstant());
    }

    // The JDBC driver reads and writes a TIMESTAMPTZ via OffsetDateTime, not Instant
    private static OffsetDateTime toOffsetDateTime(Instant instant) {
        return instant == null ? null : instant.atOffset(ZoneOffset.UTC);
    }
}
