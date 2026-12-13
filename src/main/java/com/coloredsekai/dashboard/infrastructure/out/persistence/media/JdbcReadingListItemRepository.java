package com.coloredsekai.dashboard.infrastructure.out.persistence.media;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.ReadingListItemRepository;
import com.coloredsekai.dashboard.domain.media.ReadingList;
import com.coloredsekai.dashboard.domain.media.ReadingListItem;
import com.coloredsekai.dashboard.infrastructure.security.CurrentUser;

@Repository
class JdbcReadingListItemRepository implements ReadingListItemRepository {

    private final JdbcClient jdbc;
    private final CurrentUser currentUser;

    JdbcReadingListItemRepository(JdbcClient jdbc, CurrentUser currentUser) {
        this.jdbc = jdbc;
        this.currentUser = currentUser;
    }

    @Override
    public void save(ReadingListItem item) {
        jdbc.sql("""
                INSERT INTO reading_list_items (id, list, emoji, text, position, user_id)
                VALUES (:id, :list, :emoji, :text, :position, :userId)
                ON CONFLICT (id) DO UPDATE SET emoji = EXCLUDED.emoji, text = EXCLUDED.text
                WHERE reading_list_items.user_id = EXCLUDED.user_id
                """)
                .param("userId", currentUser.id())
                .param("id", item.id())
                .param("list", item.list().value())
                .param("emoji", item.emoji())
                .param("text", item.text())
                .param("position", item.position())
                .update();
    }

    @Override
    public Optional<ReadingListItem> findById(UUID id) {
        return jdbc.sql("SELECT id, list, emoji, text, position FROM reading_list_items WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .query((rs, rowNum) -> toItem(rs))
                .optional();
    }

    @Override
    public List<ReadingListItem> findAll() {
        return jdbc.sql("SELECT id, list, emoji, text, position FROM reading_list_items WHERE user_id = :userId ORDER BY position")
                .param("userId", currentUser.id())
                .query((rs, rowNum) -> toItem(rs))
                .list();
    }

    @Override
    public int nextPosition() {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) + 1 FROM reading_list_items WHERE user_id = :userId")
                .param("userId", currentUser.id())
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM reading_list_items WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .update();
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
