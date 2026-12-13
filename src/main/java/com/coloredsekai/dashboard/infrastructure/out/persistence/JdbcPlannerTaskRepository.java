package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.PlannerTaskRepository;
import com.coloredsekai.dashboard.domain.PlannerDay;
import com.coloredsekai.dashboard.domain.PlannerTask;

@Repository
class JdbcPlannerTaskRepository implements PlannerTaskRepository {

    private final JdbcClient jdbc;

    JdbcPlannerTaskRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(PlannerTask task) {
        jdbc.sql("""
                INSERT INTO planner_tasks (id, week_start, day, label, done, position, created_at)
                VALUES (:id, :weekStart, :day, :label, :done, :position, :createdAt)
                ON CONFLICT (id) DO UPDATE SET label = EXCLUDED.label, done = EXCLUDED.done
                """)
                .param("id", task.id())
                .param("weekStart", task.weekStart())
                .param("day", task.day().value())
                .param("label", task.label())
                .param("done", task.done())
                .param("position", task.position())
                .param("createdAt", task.createdAt().atOffset(ZoneOffset.UTC))
                .update();
    }

    @Override
    public Optional<PlannerTask> findById(UUID id) {
        return jdbc.sql("SELECT id, week_start, day, label, done, position, created_at FROM planner_tasks WHERE id = :id")
                .param("id", id)
                .query((rs, rowNum) -> toTask(rs))
                .optional();
    }

    // Alphabetical order of days is not the week order: sort on the enum order
    @Override
    public List<PlannerTask> findByWeek(LocalDate weekStart) {
        return jdbc.sql("""
                SELECT id, week_start, day, label, done, position, created_at
                FROM planner_tasks
                WHERE week_start = :weekStart
                ORDER BY position
                """)
                .param("weekStart", weekStart)
                .query((rs, rowNum) -> toTask(rs))
                .list()
                .stream()
                .sorted(Comparator.comparing(PlannerTask::day))
                .toList();
    }

    @Override
    public List<PlannerTask> findByWeeks(LocalDate firstWeekStart, LocalDate lastWeekStart) {
        return jdbc.sql("""
                SELECT id, week_start, day, label, done, position, created_at
                FROM planner_tasks
                WHERE week_start BETWEEN :first AND :last
                """)
                .param("first", firstWeekStart)
                .param("last", lastWeekStart)
                .query((rs, rowNum) -> toTask(rs))
                .list();
    }

    @Override
    public int nextPosition(LocalDate weekStart, PlannerDay day) {
        return jdbc.sql("""
                SELECT COALESCE(MAX(position), 0) + 1 FROM planner_tasks
                WHERE week_start = :weekStart AND day = :day
                """)
                .param("weekStart", weekStart)
                .param("day", day.value())
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM planner_tasks WHERE id = :id").param("id", id).update();
    }

    private static PlannerTask toTask(ResultSet rs) throws SQLException {
        return new PlannerTask(
                rs.getObject("id", UUID.class),
                rs.getObject("week_start", LocalDate.class),
                PlannerDay.fromValue(rs.getString("day")),
                rs.getString("label"),
                rs.getBoolean("done"),
                rs.getInt("position"),
                rs.getObject("created_at", OffsetDateTime.class).toInstant());
    }
}
