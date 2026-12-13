package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.CalendarEventRepository;
import com.coloredsekai.dashboard.domain.CalendarEvent;
import com.coloredsekai.dashboard.domain.EventStatus;

@Repository
class JdbcCalendarEventRepository implements CalendarEventRepository {

    private final JdbcClient jdbc;

    JdbcCalendarEventRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(CalendarEvent event) {
        jdbc.sql("""
                INSERT INTO calendar_events (id, event_date, title, status, comment)
                VALUES (:id, :date, :title, :status, :comment)
                ON CONFLICT (id) DO UPDATE SET
                    event_date = EXCLUDED.event_date,
                    title = EXCLUDED.title,
                    status = EXCLUDED.status,
                    comment = EXCLUDED.comment
                """)
                .param("id", event.id())
                .param("date", event.date())
                .param("title", event.title())
                .param("status", event.status().value())
                .param("comment", event.comment())
                .update();
    }

    @Override
    public Optional<CalendarEvent> findById(UUID id) {
        return jdbc.sql("SELECT id, event_date, title, status, comment FROM calendar_events WHERE id = :id")
                .param("id", id)
                .query(JdbcCalendarEventRepository::toEvent)
                .optional();
    }

    @Override
    public List<CalendarEvent> findByMonth(YearMonth month) {
        return jdbc.sql("""
                SELECT id, event_date, title, status, comment
                FROM calendar_events
                WHERE event_date BETWEEN :from AND :to
                ORDER BY event_date, title
                """)
                .param("from", month.atDay(1))
                .param("to", month.atEndOfMonth())
                .query(JdbcCalendarEventRepository::toEvent)
                .list();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM calendar_events WHERE id = :id").param("id", id).update();
    }

    private static CalendarEvent toEvent(ResultSet rs, int rowNum) throws SQLException {
        return new CalendarEvent(
                rs.getObject("id", UUID.class),
                rs.getObject("event_date", LocalDate.class),
                rs.getString("title"),
                EventStatus.fromValue(rs.getString("status")),
                rs.getString("comment"));
    }
}
