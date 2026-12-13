package com.coloredsekai.dashboard.infrastructure.out.persistence.travel;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.BucketListItemRepository;
import com.coloredsekai.dashboard.domain.travel.BucketListItem;
import com.coloredsekai.dashboard.infrastructure.security.CurrentUser;

@Repository
class JdbcBucketListItemRepository implements BucketListItemRepository {

    private final JdbcClient jdbc;
    private final CurrentUser currentUser;

    JdbcBucketListItemRepository(JdbcClient jdbc, CurrentUser currentUser) {
        this.jdbc = jdbc;
        this.currentUser = currentUser;
    }

    @Override
    public void save(BucketListItem item) {
        jdbc.sql("""
                INSERT INTO bucket_list_items (id, label, done, position, user_id)
                VALUES (:id, :label, :done, :position, :userId)
                ON CONFLICT (id) DO UPDATE SET label = EXCLUDED.label, done = EXCLUDED.done
                WHERE bucket_list_items.user_id = EXCLUDED.user_id
                """)
                .param("userId", currentUser.id())
                .param("id", item.id())
                .param("label", item.label())
                .param("done", item.done())
                .param("position", item.position())
                .update();
    }

    @Override
    public Optional<BucketListItem> findById(UUID id) {
        return jdbc.sql("SELECT id, label, done, position FROM bucket_list_items WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .query((rs, rowNum) -> toItem(rs))
                .optional();
    }

    @Override
    public List<BucketListItem> findAll() {
        return jdbc.sql("SELECT id, label, done, position FROM bucket_list_items WHERE user_id = :userId ORDER BY position")
                .param("userId", currentUser.id())
                .query((rs, rowNum) -> toItem(rs))
                .list();
    }

    @Override
    public int nextPosition() {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) + 1 FROM bucket_list_items WHERE user_id = :userId")
                .param("userId", currentUser.id())
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM bucket_list_items WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .update();
    }

    private static BucketListItem toItem(ResultSet rs) throws SQLException {
        return new BucketListItem(
                rs.getObject("id", UUID.class), rs.getString("label"), rs.getBoolean("done"), rs.getInt("position"));
    }
}
