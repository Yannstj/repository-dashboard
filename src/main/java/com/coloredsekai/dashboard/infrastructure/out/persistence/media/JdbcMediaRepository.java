package com.coloredsekai.dashboard.infrastructure.out.persistence.media;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.MediaRepository;
import com.coloredsekai.dashboard.domain.media.Media;
import com.coloredsekai.dashboard.domain.media.MediaKind;
import com.coloredsekai.dashboard.domain.media.WatchStatus;
import com.coloredsekai.dashboard.infrastructure.security.CurrentUser;

@Repository
class JdbcMediaRepository implements MediaRepository {

    private static final String COLUMNS =
            "id, kind, title, poster_url, genre, rating, status, watched_on, review, position";

    private final JdbcClient jdbc;
    private final CurrentUser currentUser;

    JdbcMediaRepository(JdbcClient jdbc, CurrentUser currentUser) {
        this.jdbc = jdbc;
        this.currentUser = currentUser;
    }

    @Override
    public void save(Media media) {
        jdbc.sql("""
                INSERT INTO media (id, kind, title, poster_url, genre, rating, status, watched_on, review, position, user_id)
                VALUES (:id, :kind, :title, :posterUrl, :genre, :rating, :status, :watchedOn, :review, :position, :userId)
                ON CONFLICT (id) DO UPDATE SET
                    title = EXCLUDED.title,
                    poster_url = EXCLUDED.poster_url,
                    genre = EXCLUDED.genre,
                    rating = EXCLUDED.rating,
                    status = EXCLUDED.status,
                    watched_on = EXCLUDED.watched_on,
                    review = EXCLUDED.review
                WHERE media.user_id = EXCLUDED.user_id
                """)
                .param("userId", currentUser.id())
                .param("id", media.id())
                .param("kind", media.kind().value())
                .param("title", media.title())
                .param("posterUrl", media.posterUrl())
                .param("genre", media.genre())
                .param("rating", media.rating())
                .param("status", media.status().value())
                .param("watchedOn", media.watchedOn())
                .param("review", media.review())
                .param("position", media.position())
                .update();
    }

    @Override
    public Optional<Media> findById(UUID id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM media WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .query((rs, rowNum) -> toMedia(rs))
                .optional();
    }

    @Override
    public List<Media> findAll() {
        return jdbc.sql("SELECT " + COLUMNS + " FROM media WHERE user_id = :userId ORDER BY position")
                .param("userId", currentUser.id())
                .query((rs, rowNum) -> toMedia(rs))
                .list();
    }

    @Override
    public List<Media> findWatchedBetween(LocalDate from, LocalDate to) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM media WHERE user_id = :userId AND status = 'watched' AND watched_on BETWEEN :from AND :to")
                .param("userId", currentUser.id())
                .param("from", from)
                .param("to", to)
                .query((rs, rowNum) -> toMedia(rs))
                .list();
    }

    @Override
    public int nextPosition() {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) + 1 FROM media WHERE user_id = :userId")
                .param("userId", currentUser.id())
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM media WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .update();
    }

    private static Media toMedia(ResultSet rs) throws SQLException {
        return new Media(
                rs.getObject("id", UUID.class),
                MediaKind.fromValue(rs.getString("kind")),
                rs.getString("title"),
                rs.getString("poster_url"),
                rs.getString("genre"),
                rs.getInt("rating"),
                WatchStatus.fromValue(rs.getString("status")),
                rs.getObject("watched_on", LocalDate.class),
                rs.getString("review"),
                rs.getInt("position"));
    }
}
