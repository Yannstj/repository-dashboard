package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.VisionBoardImageRepository;
import com.coloredsekai.dashboard.domain.VisionBoardImage;

@Repository
class JdbcVisionBoardImageRepository implements VisionBoardImageRepository {

    private final JdbcClient jdbc;

    JdbcVisionBoardImageRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(VisionBoardImage image) {
        jdbc.sql("""
                INSERT INTO vision_board_images (id, image_url, position)
                VALUES (:id, :imageUrl, :position)
                ON CONFLICT (id) DO UPDATE SET image_url = EXCLUDED.image_url
                """)
                .param("id", image.id())
                .param("imageUrl", image.imageUrl())
                .param("position", image.position())
                .update();
    }

    @Override
    public Optional<VisionBoardImage> findById(UUID id) {
        return jdbc.sql("SELECT id, image_url, position FROM vision_board_images WHERE id = :id")
                .param("id", id)
                .query((rs, rowNum) -> toImage(rs))
                .optional();
    }

    @Override
    public List<VisionBoardImage> findAll() {
        return jdbc.sql("SELECT id, image_url, position FROM vision_board_images ORDER BY position")
                .query((rs, rowNum) -> toImage(rs))
                .list();
    }

    @Override
    public int nextPosition() {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) + 1 FROM vision_board_images")
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM vision_board_images WHERE id = :id").param("id", id).update();
    }

    private static VisionBoardImage toImage(ResultSet rs) throws SQLException {
        return new VisionBoardImage(
                rs.getObject("id", UUID.class), rs.getString("image_url"), rs.getInt("position"));
    }
}
