package com.coloredsekai.dashboard.infrastructure.out.persistence.planner;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.CalendarEventRepository;
import com.coloredsekai.dashboard.domain.planner.CalendarEvent;
import com.coloredsekai.dashboard.domain.planner.CalendarKind;
import com.coloredsekai.dashboard.domain.planner.EventStatus;
import com.coloredsekai.dashboard.infrastructure.security.CurrentUser;

@Repository
class JdbcCalendarEventRepository implements CalendarEventRepository {

    private static final String COLUMNS = "id, calendar, event_date, start_time, end_time, title, status, comment";

    private final JdbcClient jdbc;
    private final CurrentUser currentUser;

    JdbcCalendarEventRepository(JdbcClient jdbc, CurrentUser currentUser) {
        this.jdbc = jdbc;
        this.currentUser = currentUser;
    }

    @Override
    public void save(CalendarEvent event) {
        jdbc.sql("""
                INSERT INTO calendar_events (id, calendar, event_date, start_time, end_time, title, status, comment, user_id)
                VALUES (:id, :calendar, :date, :startTime, :endTime, :title, :status, :comment, :userId)
                ON CONFLICT (id) DO UPDATE SET
                    calendar = EXCLUDED.calendar,
                    event_date = EXCLUDED.event_date,
                    start_time = EXCLUDED.start_time,
                    end_time = EXCLUDED.end_time,
                    title = EXCLUDED.title,
                    status = EXCLUDED.status,
                    comment = EXCLUDED.comment
                WHERE calendar_events.user_id = EXCLUDED.user_id
                """)
                .param("userId", currentUser.id())
                .param("id", event.id())
                .param("calendar", event.kind().value())
                .param("date", event.date())
                .param("startTime", event.startTime())
                .param("endTime", event.endTime())
                .param("title", event.title())
                .param("status", event.status().value())
                .param("comment", event.comment())
                .update();
    }

    @Override
    public Optional<CalendarEvent> findById(UUID id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM calendar_events WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .query(JdbcCalendarEventRepository::toEvent)
                .optional();
    }

    @Override
    public List<CalendarEvent> findByMonth(CalendarKind kind, YearMonth month) {
        return jdbc.sql("SELECT " + COLUMNS + """
                 FROM calendar_events
                WHERE user_id = :userId AND calendar = :calendar AND event_date BETWEEN :from AND :to
                ORDER BY event_date, start_time NULLS LAST, title
                """)
                .param("userId", currentUser.id())
                .param("calendar", kind.value())
                .param("from", month.atDay(1))
                .param("to", month.atEndOfMonth())
                .query(JdbcCalendarEventRepository::toEvent)
                .list();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM calendar_events WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .update();
    }

    private static CalendarEvent toEvent(ResultSet rs, int rowNum) throws SQLException {
        return new CalendarEvent(
                rs.getObject("id", UUID.class),
                CalendarKind.fromValue(rs.getString("calendar")),
                rs.getObject("event_date", LocalDate.class),
                rs.getObject("start_time", LocalTime.class),
                rs.getObject("end_time", LocalTime.class),
                rs.getString("title"),
                EventStatus.fromValue(rs.getString("status")),
                rs.getString("comment"));
    }
}
