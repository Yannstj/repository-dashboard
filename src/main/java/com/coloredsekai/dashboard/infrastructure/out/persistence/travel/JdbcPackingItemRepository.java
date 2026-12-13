package com.coloredsekai.dashboard.infrastructure.out.persistence.travel;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.PackingItemRepository;
import com.coloredsekai.dashboard.domain.travel.PackingItem;
import com.coloredsekai.dashboard.infrastructure.security.CurrentUser;

@Repository
class JdbcPackingItemRepository implements PackingItemRepository {

    private final JdbcClient jdbc;
    private final CurrentUser currentUser;

    JdbcPackingItemRepository(JdbcClient jdbc, CurrentUser currentUser) {
        this.jdbc = jdbc;
        this.currentUser = currentUser;
    }

    @Override
    public void save(PackingItem item) {
        jdbc.sql("""
                INSERT INTO packing_items (id, label, notes, done, position, user_id)
                VALUES (:id, :label, :notes, :done, :position, :userId)
                ON CONFLICT (id) DO UPDATE SET
                    label = EXCLUDED.label, notes = EXCLUDED.notes, done = EXCLUDED.done
                WHERE packing_items.user_id = EXCLUDED.user_id
                """)
                .param("userId", currentUser.id())
                .param("id", item.id())
                .param("label", item.label())
                .param("notes", item.notes())
                .param("done", item.done())
                .param("position", item.position())
                .update();
    }

    @Override
    public Optional<PackingItem> findById(UUID id) {
        return jdbc.sql("SELECT id, label, notes, done, position FROM packing_items WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .query((rs, rowNum) -> toItem(rs))
                .optional();
    }

    @Override
    public List<PackingItem> findAll() {
        return jdbc.sql("SELECT id, label, notes, done, position FROM packing_items WHERE user_id = :userId ORDER BY position")
                .param("userId", currentUser.id())
                .query((rs, rowNum) -> toItem(rs))
                .list();
    }

    @Override
    public int nextPosition() {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) + 1 FROM packing_items WHERE user_id = :userId")
                .param("userId", currentUser.id())
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM packing_items WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .update();
    }

    private static PackingItem toItem(ResultSet rs) throws SQLException {
        return new PackingItem(
                rs.getObject("id", UUID.class),
                rs.getString("label"),
                rs.getString("notes"),
                rs.getBoolean("done"),
                rs.getInt("position"));
    }
}
