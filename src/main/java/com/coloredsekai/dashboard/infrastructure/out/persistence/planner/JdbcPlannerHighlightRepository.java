package com.coloredsekai.dashboard.infrastructure.out.persistence.planner;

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
import com.coloredsekai.dashboard.domain.planner.PlannerDay;
import com.coloredsekai.dashboard.domain.planner.PlannerHighlight;
import com.coloredsekai.dashboard.infrastructure.security.CurrentUser;

@Repository
class JdbcPlannerHighlightRepository implements PlannerHighlightRepository {

    private final JdbcClient jdbc;
    private final CurrentUser currentUser;

    JdbcPlannerHighlightRepository(JdbcClient jdbc, CurrentUser currentUser) {
        this.jdbc = jdbc;
        this.currentUser = currentUser;
    }

    @Override
    public void save(PlannerHighlight highlight) {
        jdbc.sql("""
                INSERT INTO planner_highlights (id, week_start, day, emoji, text, position, user_id)
                VALUES (:id, :weekStart, :day, :emoji, :text, :position, :userId)
                ON CONFLICT (id) DO UPDATE SET emoji = EXCLUDED.emoji, text = EXCLUDED.text
                WHERE planner_highlights.user_id = EXCLUDED.user_id
                """)
                .param("userId", currentUser.id())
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
                SELECT id, week_start, day, emoji, text, position FROM planner_highlights WHERE user_id = :userId AND id = :id
                """)
                .param("userId", currentUser.id())
                .param("id", id)
                .query((rs, rowNum) -> toHighlight(rs))
                .optional();
    }

    // Alphabetical order of days is not the week order: sort on the enum order
    @Override
    public List<PlannerHighlight> findByWeek(LocalDate weekStart) {
        return jdbc.sql("""
                SELECT id, week_start, day, emoji, text, position
                FROM planner_highlights
                WHERE user_id = :userId AND week_start = :weekStart
                ORDER BY position
                """)
                .param("userId", currentUser.id())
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
                WHERE user_id = :userId AND week_start = :weekStart AND day = :day
                """)
                .param("userId", currentUser.id())
                .param("weekStart", weekStart)
                .param("day", day.value())
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM planner_highlights WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .update();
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
