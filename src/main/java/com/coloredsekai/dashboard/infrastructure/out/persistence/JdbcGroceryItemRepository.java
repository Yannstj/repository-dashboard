package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.GroceryItemRepository;
import com.coloredsekai.dashboard.domain.GroceryCategory;
import com.coloredsekai.dashboard.domain.GroceryItem;

@Repository
class JdbcGroceryItemRepository implements GroceryItemRepository {

    private final JdbcClient jdbc;

    JdbcGroceryItemRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(GroceryItem item) {
        jdbc.sql("""
                INSERT INTO grocery_items (id, category, label, done, position)
                VALUES (:id, :category, :label, :done, :position)
                ON CONFLICT (id) DO UPDATE SET label = EXCLUDED.label, done = EXCLUDED.done
                """)
                .param("id", item.id())
                .param("category", item.category().value())
                .param("label", item.label())
                .param("done", item.done())
                .param("position", item.position())
                .update();
    }

    @Override
    public Optional<GroceryItem> findById(UUID id) {
        return jdbc.sql("SELECT id, category, label, done, position FROM grocery_items WHERE id = :id")
                .param("id", id)
                .query((rs, rowNum) -> toItem(rs))
                .optional();
    }

    @Override
    public List<GroceryItem> findAll() {
        return jdbc.sql("SELECT id, category, label, done, position FROM grocery_items ORDER BY position")
                .query((rs, rowNum) -> toItem(rs))
                .list();
    }

    @Override
    public int nextPosition() {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) + 1 FROM grocery_items")
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM grocery_items WHERE id = :id").param("id", id).update();
    }

    private static GroceryItem toItem(ResultSet rs) throws SQLException {
        return new GroceryItem(
                rs.getObject("id", UUID.class),
                GroceryCategory.fromValue(rs.getString("category")),
                rs.getString("label"),
                rs.getBoolean("done"),
                rs.getInt("position"));
    }
}
