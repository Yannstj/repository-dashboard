package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.GoalRepository;
import com.coloredsekai.dashboard.domain.Goal;
import com.coloredsekai.dashboard.domain.GoalHorizon;
import com.coloredsekai.dashboard.domain.GoalStatus;

@Repository
class JdbcGoalRepository implements GoalRepository {

    private static final String COLUMNS = "id, horizon, emoji, title, image_url, status, position";

    private final JdbcClient jdbc;

    JdbcGoalRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(Goal goal) {
        jdbc.sql("""
                INSERT INTO goals (id, horizon, emoji, title, image_url, status, position)
                VALUES (:id, :horizon, :emoji, :title, :imageUrl, :status, :position)
                ON CONFLICT (id) DO UPDATE SET
                    horizon = EXCLUDED.horizon,
                    emoji = EXCLUDED.emoji,
                    title = EXCLUDED.title,
                    image_url = EXCLUDED.image_url,
                    status = EXCLUDED.status
                """)
                .param("id", goal.id())
                .param("horizon", goal.horizon().value())
                .param("emoji", goal.emoji())
                .param("title", goal.title())
                .param("imageUrl", goal.imageUrl())
                .param("status", goal.status().value())
                .param("position", goal.position())
                .update();
    }

    @Override
    public Optional<Goal> findById(UUID id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM goals WHERE id = :id")
                .param("id", id)
                .query((rs, rowNum) -> toGoal(rs))
                .optional();
    }

    @Override
    public List<Goal> findAll() {
        return jdbc.sql("SELECT " + COLUMNS + " FROM goals ORDER BY position")
                .query((rs, rowNum) -> toGoal(rs))
                .list();
    }

    @Override
    public int nextPosition() {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) + 1 FROM goals")
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM goals WHERE id = :id").param("id", id).update();
    }

    private static Goal toGoal(ResultSet rs) throws SQLException {
        return new Goal(
                rs.getObject("id", UUID.class),
                GoalHorizon.fromValue(rs.getString("horizon")),
                rs.getString("emoji"),
                rs.getString("title"),
                rs.getString("image_url"),
                GoalStatus.fromValue(rs.getString("status")),
                rs.getInt("position"));
    }
}
