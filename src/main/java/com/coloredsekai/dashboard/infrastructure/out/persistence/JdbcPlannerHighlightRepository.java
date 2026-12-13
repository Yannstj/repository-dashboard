package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.PlannerHighlightRepository;
import com.coloredsekai.dashboard.domain.PlannerDay;
import com.coloredsekai.dashboard.domain.PlannerHighlight;

@Repository
class JdbcPlannerHighlightRepository implements PlannerHighlightRepository {

    private final JdbcClient jdbc;

    JdbcPlannerHighlightRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(PlannerHighlight highlight) {
        jdbc.sql("""
                INSERT INTO planner_highlights (id, week_start, day, emoji, text, position)
                VALUES (:id, :weekStart, :day, :emoji, :text, :position)
                ON CONFLICT (id) DO UPDATE SET emoji = EXCLUDED.emoji, text = EXCLUDED.text
                """)
                .param("id", highlight.id())
                .param("weekStart", highlight.weekStart())
                .param("day", highlight.day().value())
                .param("emoji", highlight.emoji())
                .param("text", highlight.text())
                .param("position", highlight.position())
                .update();
    }

    @Override
    public Optional<PlannerHighlight> findById(UUID id) {
        return jdbc.sql("""
                SELECT id, week_start, day, emoji, text, position FROM planner_highlights WHERE id = :id
                """)
                .param("id", id)
                .query((rs, rowNum) -> toHighlight(rs))
                .optional();
    }

    // L'ordre alphabétique des jours n'est pas celui de la semaine : on trie sur l'ordre de l'énumération
    @Override
    public List<PlannerHighlight> findByWeek(LocalDate weekStart) {
        return jdbc.sql("""
                SELECT id, week_start, day, emoji, text, position
                FROM planner_highlights
                WHERE week_start = :weekStart
                ORDER BY position
                """)
                .param("weekStart", weekStart)
                .query((rs, rowNum) -> toHighlight(rs))
                .list()
                .stream()
                .sorted(Comparator.comparing(PlannerHighlight::day))
                .toList();
    }

    @Override
    public int nextPosition(LocalDate weekStart, PlannerDay day) {
        return jdbc.sql("""
                SELECT COALESCE(MAX(position), 0) + 1 FROM planner_highlights
                WHERE week_start = :weekStart AND day = :day
                """)
                .param("weekStart", weekStart)
                .param("day", day.value())
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM planner_highlights WHERE id = :id").param("id", id).update();
    }

    private static PlannerHighlight toHighlight(ResultSet rs) throws SQLException {
        return new PlannerHighlight(
                rs.getObject("id", UUID.class),
                rs.getObject("week_start", LocalDate.class),
                PlannerDay.fromValue(rs.getString("day")),
                rs.getString("emoji"),
                rs.getString("text"),
                rs.getInt("position"));
    }
}
