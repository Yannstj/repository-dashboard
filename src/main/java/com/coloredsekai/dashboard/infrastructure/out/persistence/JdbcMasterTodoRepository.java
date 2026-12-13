package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.MasterTodoRepository;
import com.coloredsekai.dashboard.domain.MasterTodo;

@Repository
class JdbcMasterTodoRepository implements MasterTodoRepository {

    private final JdbcClient jdbc;

    JdbcMasterTodoRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(MasterTodo todo) {
        jdbc.sql("""
                INSERT INTO master_todos (id, label, done, position)
                VALUES (:id, :label, :done, :position)
                ON CONFLICT (id) DO UPDATE SET label = EXCLUDED.label, done = EXCLUDED.done
                """)
                .param("id", todo.id())
                .param("label", todo.label())
                .param("done", todo.done())
                .param("position", todo.position())
                .update();
    }

    @Override
    public Optional<MasterTodo> findById(UUID id) {
        return jdbc.sql("SELECT id, label, done, position FROM master_todos WHERE id = :id")
                .param("id", id)
                .query((rs, rowNum) -> toTodo(rs))
                .optional();
    }

    @Override
    public List<MasterTodo> findAll() {
        return jdbc.sql("SELECT id, label, done, position FROM master_todos ORDER BY position")
                .query((rs, rowNum) -> toTodo(rs))
                .list();
    }

    @Override
    public int nextPosition() {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) + 1 FROM master_todos")
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM master_todos WHERE id = :id").param("id", id).update();
    }

    private static MasterTodo toTodo(ResultSet rs) throws SQLException {
        return new MasterTodo(
                rs.getObject("id", UUID.class), rs.getString("label"), rs.getBoolean("done"), rs.getInt("position"));
    }
}
