package com.coloredsekai.dashboard.infrastructure.out.persistence.image;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.UserImageRepository;
import com.coloredsekai.dashboard.domain.image.ImageKind;
import com.coloredsekai.dashboard.domain.image.UserImage;
import com.coloredsekai.dashboard.infrastructure.security.CurrentUser;

@Repository
class JdbcUserImageRepository implements UserImageRepository {

    private static final String COLUMNS = "id, kind, content_type, size_bytes, created_at";

    private final JdbcClient jdbc;
    private final CurrentUser currentUser;

    JdbcUserImageRepository(JdbcClient jdbc, CurrentUser currentUser) {
        this.jdbc = jdbc;
        this.currentUser = currentUser;
    }

    @Override
    public void save(UserImage image) {
        jdbc.sql("""
                INSERT INTO user_images (id, user_id, kind, content_type, size_bytes, created_at)
                VALUES (:id, :userId, :kind, :contentType, :sizeBytes, :createdAt)
                """)
                .param("id", image.id())
                .param("userId", currentUser.id())
                .param("kind", image.kind().value())
                .param("contentType", image.contentType())
                .param("sizeBytes", image.sizeBytes())
                .param("createdAt", OffsetDateTime.ofInstant(image.createdAt(), ZoneOffset.UTC),
                        Types.TIMESTAMP_WITH_TIMEZONE)
                .update();
    }

    @Override
    public Optional<UserImage> findById(UUID id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM user_images WHERE id = :id AND user_id = :userId")
                .param("id", id)
                .param("userId", currentUser.id())
                .query(this::toImage)
                .optional();
    }

    @Override
    public List<UserImage> findByKind(ImageKind kind) {
        return jdbc.sql("""
                SELECT %s FROM user_images WHERE user_id = :userId AND kind = :kind
                ORDER BY created_at, id
                """.formatted(COLUMNS))
                .param("userId", currentUser.id())
                .param("kind", kind.value())
                .query(this::toImage)
                .list();
    }

    @Override
    public List<UserImage> findAll() {
        return jdbc.sql("SELECT " + COLUMNS + " FROM user_images WHERE user_id = :userId ORDER BY kind, created_at, id")
                .param("userId", currentUser.id())
                .query(this::toImage)
                .list();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM user_images WHERE id = :id AND user_id = :userId")
                .param("id", id)
                .param("userId", currentUser.id())
                .update();
    }

    private UserImage toImage(ResultSet rs, int rowNum) throws SQLException {
        return new UserImage(
                rs.getObject("id", UUID.class),
                ImageKind.fromValue(rs.getString("kind")),
                rs.getString("content_type"),
                rs.getInt("size_bytes"),
                rs.getObject("created_at", OffsetDateTime.class).toInstant());
    }
}
