package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.DailyCheckInRepository;
import com.coloredsekai.dashboard.domain.DailyCheckIn;

@Repository
class JdbcDailyCheckInRepository implements DailyCheckInRepository {

    private final JdbcClient jdbc;

    JdbcDailyCheckInRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<DailyCheckIn> findByDate(LocalDate date) {
        return jdbc.sql("""
                SELECT check_in_date, gratitude, affirmation, breakfast, lunch, dinner, snacks
                FROM daily_check_ins
                WHERE check_in_date = :date
                """)
                .param("date", date)
                .query(this::toCheckIn)
                .optional();
    }

    @Override
    public void save(DailyCheckIn checkIn) {
        jdbc.sql("""
                INSERT INTO daily_check_ins
                    (check_in_date, gratitude, affirmation, breakfast, lunch, dinner, snacks)
                VALUES (:date, :gratitude, :affirmation, :breakfast, :lunch, :dinner, :snacks)
                ON CONFLICT (check_in_date) DO UPDATE SET
                    gratitude = EXCLUDED.gratitude,
                    affirmation = EXCLUDED.affirmation,
                    breakfast = EXCLUDED.breakfast,
                    lunch = EXCLUDED.lunch,
                    dinner = EXCLUDED.dinner,
                    snacks = EXCLUDED.snacks
                """)
                .param("date", checkIn.date())
                .param("gratitude", checkIn.gratitude())
                .param("affirmation", checkIn.affirmation())
                .param("breakfast", checkIn.breakfast())
                .param("lunch", checkIn.lunch())
                .param("dinner", checkIn.dinner())
                .param("snacks", checkIn.snacks())
                .update();
    }

    private DailyCheckIn toCheckIn(ResultSet rs, int rowNum) throws SQLException {
        return new DailyCheckIn(
                rs.getObject("check_in_date", LocalDate.class),
                rs.getString("gratitude"),
                rs.getString("affirmation"),
                rs.getString("breakfast"),
                rs.getString("lunch"),
                rs.getString("dinner"),
                rs.getString("snacks"));
    }
}
