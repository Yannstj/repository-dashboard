package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.ReadingListItemRepository;
import com.coloredsekai.dashboard.domain.ReadingList;
import com.coloredsekai.dashboard.domain.ReadingListItem;

@Repository
class JdbcReadingListItemRepository implements ReadingListItemRepository {

    private final JdbcClient jdbc;

    JdbcReadingListItemRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(ReadingListItem item) {
        jdbc.sql("""
                INSERT INTO reading_list_items (id, list, emoji, text, position)
                VALUES (:id, :list, :emoji, :text, :position)
                ON CONFLICT (id) DO UPDATE SET emoji = EXCLUDED.emoji, text = EXCLUDED.text
                """)
                .param("id", item.id())
                .param("list", item.list().value())
                .param("emoji", item.emoji())
                .param("text", item.text())
                .param("position", item.position())
                .update();
    }

    @Override
    public Optional<ReadingListItem> findById(UUID id) {
        return jdbc.sql("SELECT id, list, emoji, text, position FROM reading_list_items WHERE id = :id")
                .param("id", id)
                .query((rs, rowNum) -> toItem(rs))
                .optional();
    }

    @Override
    public List<ReadingListItem> findAll() {
        return jdbc.sql("SELECT id, list, emoji, text, position FROM reading_list_items ORDER BY position")
                .query((rs, rowNum) -> toItem(rs))
                .list();
    }

    @Override
    public int nextPosition() {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) + 1 FROM reading_list_items")
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM reading_list_items WHERE id = :id").param("id", id).update();
    }

    private static ReadingListItem toItem(ResultSet rs) throws SQLException {
        return new ReadingListItem(
                rs.getObject("id", UUID.class),
                ReadingList.fromValue(rs.getString("list")),
                rs.getString("emoji"),
                rs.getString("text"),
                rs.getInt("position"));
    }
}
