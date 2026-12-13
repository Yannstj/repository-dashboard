package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.PriorityHabitRepository;
import com.coloredsekai.dashboard.domain.PriorityHabit;

@Repository
class JdbcPriorityHabitRepository implements PriorityHabitRepository {

    private final JdbcClient jdbc;

    JdbcPriorityHabitRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(PriorityHabit habit) {
        jdbc.sql("""
                INSERT INTO priority_habits (id, emoji, text, position)
                VALUES (:id, :emoji, :text, :position)
                ON CONFLICT (id) DO UPDATE SET emoji = EXCLUDED.emoji, text = EXCLUDED.text
                """)
                .param("id", habit.id())
                .param("emoji", habit.emoji())
                .param("text", habit.text())
                .param("position", habit.position())
                .update();
    }

    @Override
    public Optional<PriorityHabit> findById(UUID id) {
        return jdbc.sql("SELECT id, emoji, text, position FROM priority_habits WHERE id = :id")
                .param("id", id)
                .query((rs, rowNum) -> toHabit(rs))
                .optional();
    }

    @Override
    public List<PriorityHabit> findAll() {
        return jdbc.sql("SELECT id, emoji, text, position FROM priority_habits ORDER BY position")
                .query((rs, rowNum) -> toHabit(rs))
                .list();
    }

    @Override
    public int nextPosition() {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) + 1 FROM priority_habits")
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM priority_habits WHERE id = :id").param("id", id).update();
    }

    private static PriorityHabit toHabit(ResultSet rs) throws SQLException {
        return new PriorityHabit(
                rs.getObject("id", UUID.class), rs.getString("emoji"), rs.getString("text"), rs.getInt("position"));
    }
}
