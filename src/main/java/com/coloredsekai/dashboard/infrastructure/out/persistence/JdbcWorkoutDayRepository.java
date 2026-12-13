package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.WorkoutDayRepository;
import com.coloredsekai.dashboard.domain.WeekDay;
import com.coloredsekai.dashboard.domain.WorkoutDay;

@Repository
class JdbcWorkoutDayRepository implements WorkoutDayRepository {

    private final JdbcClient jdbc;

    JdbcWorkoutDayRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<WorkoutDay> findAll() {
        return jdbc.sql("SELECT day, emoji, text FROM workout_days")
                .query((rs, rowNum) -> new WorkoutDay(
                        WeekDay.fromValue(rs.getString("day")), rs.getString("emoji"), rs.getString("text")))
                .list();
    }

    @Override
    public void save(WorkoutDay workoutDay) {
        jdbc.sql("""
                INSERT INTO workout_days (day, emoji, text) VALUES (:day, :emoji, :text)
                ON CONFLICT (day) DO UPDATE SET emoji = EXCLUDED.emoji, text = EXCLUDED.text
                """)
                .param("day", workoutDay.day().value())
                .param("emoji", workoutDay.emoji())
                .param("text", workoutDay.text())
                .update();
    }
}
