package com.coloredsekai.dashboard.infrastructure.out.persistence.planner;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.CalendarPeriodRepository;
import com.coloredsekai.dashboard.domain.planner.CalendarPeriod;
import com.coloredsekai.dashboard.domain.planner.PeriodColor;
import com.coloredsekai.dashboard.infrastructure.security.CurrentUser;

@Repository
class JdbcCalendarPeriodRepository implements CalendarPeriodRepository {

    private static final String COLUMNS = "id, label, color, start_date, end_date";

    private final JdbcClient jdbc;
    private final CurrentUser currentUser;

    JdbcCalendarPeriodRepository(JdbcClient jdbc, CurrentUser currentUser) {
        this.jdbc = jdbc;
        this.currentUser = currentUser;
    }

    @Override
    public void save(CalendarPeriod period) {
        jdbc.sql("""
                INSERT INTO calendar_periods (id, label, color, start_date, end_date, user_id)
                VALUES (:id, :label, :color, :startDate, :endDate, :userId)
                ON CONFLICT (id) DO UPDATE SET
                    label = EXCLUDED.label,
                    color = EXCLUDED.color,
                    start_date = EXCLUDED.start_date,
                    end_date = EXCLUDED.end_date
                WHERE calendar_periods.user_id = EXCLUDED.user_id
                """)
                .param("userId", currentUser.id())
                .param("id", period.id())
                .param("label", period.label())
                .param("color", period.color().value())
                .param("startDate", period.startDate())
                .param("endDate", period.endDate())
                .update();
    }

    @Override
    public Optional<CalendarPeriod> findById(UUID id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM calendar_periods WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .query((rs, rowNum) -> toPeriod(rs))
                .optional();
    }

    @Override
    public List<CalendarPeriod> findByMonth(YearMonth month) {
        return jdbc.sql("SELECT " + COLUMNS + """
                 FROM calendar_periods
                WHERE user_id = :userId AND start_date <= :to AND end_date >= :from
                ORDER BY start_date, label
                """)
                .param("userId", currentUser.id())
                .param("from", month.atDay(1))
                .param("to", month.atEndOfMonth())
                .query((rs, rowNum) -> toPeriod(rs))
                .list();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM calendar_periods WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .update();
    }

    private static CalendarPeriod toPeriod(ResultSet rs) throws SQLException {
        return new CalendarPeriod(
                rs.getObject("id", UUID.class),
                rs.getString("label"),
                PeriodColor.fromValue(rs.getString("color")),
                rs.getObject("start_date", LocalDate.class),
                rs.getObject("end_date", LocalDate.class));
    }
}
