package com.coloredsekai.dashboard.infrastructure.out.persistence.planner;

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
import com.coloredsekai.dashboard.domain.planner.PlannerDay;
import com.coloredsekai.dashboard.domain.planner.PlannerTask;
import com.coloredsekai.dashboard.infrastructure.security.CurrentUser;

@Repository
class JdbcPlannerTaskRepository implements PlannerTaskRepository {

    private final JdbcClient jdbc;
    private final CurrentUser currentUser;

    JdbcPlannerTaskRepository(JdbcClient jdbc, CurrentUser currentUser) {
        this.jdbc = jdbc;
        this.currentUser = currentUser;
    }

    @Override
    public void save(PlannerTask task) {
        jdbc.sql("""
                INSERT INTO planner_tasks (id, week_start, day, label, done, position, created_at, user_id)
                VALUES (:id, :weekStart, :day, :label, :done, :position, :createdAt, :userId)
                ON CONFLICT (id) DO UPDATE SET label = EXCLUDED.label, done = EXCLUDED.done
                WHERE planner_tasks.user_id = EXCLUDED.user_id
                """)
                .param("userId", currentUser.id())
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
        return jdbc.sql("SELECT id, week_start, day, label, done, position, created_at FROM planner_tasks WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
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
                WHERE user_id = :userId AND week_start = :weekStart
                ORDER BY position
                """)
                .param("userId", currentUser.id())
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
                WHERE user_id = :userId AND week_start BETWEEN :first AND :last
                """)
                .param("userId", currentUser.id())
                .param("first", firstWeekStart)
                .param("last", lastWeekStart)
                .query((rs, rowNum) -> toTask(rs))
                .list();
    }

    @Override
    public int nextPosition(LocalDate weekStart, PlannerDay day) {
        return jdbc.sql("""
                SELECT COALESCE(MAX(position), 0) + 1 FROM planner_tasks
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
        jdbc.sql("DELETE FROM planner_tasks WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .update();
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
