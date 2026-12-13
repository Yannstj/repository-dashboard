package com.coloredsekai.dashboard.infrastructure.out.persistence.workout;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.WorkoutDayRepository;
import com.coloredsekai.dashboard.domain.workout.WeekDay;
import com.coloredsekai.dashboard.domain.workout.WorkoutDay;
import com.coloredsekai.dashboard.infrastructure.security.CurrentUser;

@Repository
class JdbcWorkoutDayRepository implements WorkoutDayRepository {

    private final JdbcClient jdbc;
    private final CurrentUser currentUser;

    JdbcWorkoutDayRepository(JdbcClient jdbc, CurrentUser currentUser) {
        this.jdbc = jdbc;
        this.currentUser = currentUser;
    }

    @Override
    public List<WorkoutDay> findAll() {
        return jdbc.sql("SELECT day, emoji, text FROM workout_days WHERE user_id = :userId")
                .param("userId", currentUser.id())
                .query((rs, rowNum) -> new WorkoutDay(
                        WeekDay.fromValue(rs.getString("day")), rs.getString("emoji"), rs.getString("text")))
                .list();
    }

    @Override
    public void save(WorkoutDay workoutDay) {
        jdbc.sql("""
                INSERT INTO workout_days (day, emoji, text, user_id) VALUES (:day, :emoji, :text, :userId)
                ON CONFLICT (user_id, day) DO UPDATE SET emoji = EXCLUDED.emoji, text = EXCLUDED.text
                """)
                .param("userId", currentUser.id())
                .param("day", workoutDay.day().value())
                .param("emoji", workoutDay.emoji())
                .param("text", workoutDay.text())
                .update();
    }
}
