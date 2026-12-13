package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.TripRepository;
import com.coloredsekai.dashboard.domain.Trip;
import com.coloredsekai.dashboard.domain.TripTag;

@Repository
class JdbcTripRepository implements TripRepository {

    private static final String COLUMNS = "id, title, image_url, start_date, end_date, tag";

    private final JdbcClient jdbc;

    JdbcTripRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(Trip trip) {
        jdbc.sql("""
                INSERT INTO trips (id, title, image_url, start_date, end_date, tag)
                VALUES (:id, :title, :imageUrl, :startDate, :endDate, :tag)
                ON CONFLICT (id) DO UPDATE SET
                    title = EXCLUDED.title,
                    image_url = EXCLUDED.image_url,
                    start_date = EXCLUDED.start_date,
                    end_date = EXCLUDED.end_date,
                    tag = EXCLUDED.tag
                """)
                .param("id", trip.id())
                .param("title", trip.title())
                .param("imageUrl", trip.imageUrl())
                .param("startDate", trip.startDate())
                .param("endDate", trip.endDate())
                .param("tag", trip.tag().value())
                .update();
    }

    @Override
    public Optional<Trip> findById(UUID id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM trips WHERE id = :id")
                .param("id", id)
                .query((rs, rowNum) -> toTrip(rs))
                .optional();
    }

    @Override
    public List<Trip> findAll() {
        return jdbc.sql("SELECT " + COLUMNS + " FROM trips ORDER BY start_date, title")
                .query((rs, rowNum) -> toTrip(rs))
                .list();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM trips WHERE id = :id").param("id", id).update();
    }

    private static Trip toTrip(ResultSet rs) throws SQLException {
        return new Trip(
                rs.getObject("id", UUID.class),
                rs.getString("title"),
                rs.getString("image_url"),
                rs.getObject("start_date", LocalDate.class),
                rs.getObject("end_date", LocalDate.class),
                TripTag.fromValue(rs.getString("tag")));
    }
}
