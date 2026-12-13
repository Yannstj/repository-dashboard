package com.coloredsekai.dashboard.infrastructure.out.persistence.goal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.GoalRepository;
import com.coloredsekai.dashboard.domain.goal.Goal;
import com.coloredsekai.dashboard.domain.goal.GoalHorizon;
import com.coloredsekai.dashboard.domain.goal.GoalStatus;
import com.coloredsekai.dashboard.infrastructure.security.CurrentUser;

@Repository
class JdbcGoalRepository implements GoalRepository {

    private static final String COLUMNS = "id, horizon, emoji, title, image_url, status, position";

    private final JdbcClient jdbc;
    private final CurrentUser currentUser;

    JdbcGoalRepository(JdbcClient jdbc, CurrentUser currentUser) {
        this.jdbc = jdbc;
        this.currentUser = currentUser;
    }

    @Override
    public void save(Goal goal) {
        jdbc.sql("""
                INSERT INTO goals (id, horizon, emoji, title, image_url, status, position, user_id)
                VALUES (:id, :horizon, :emoji, :title, :imageUrl, :status, :position, :userId)
                ON CONFLICT (id) DO UPDATE SET
                    horizon = EXCLUDED.horizon,
                    emoji = EXCLUDED.emoji,
                    title = EXCLUDED.title,
                    image_url = EXCLUDED.image_url,
                    status = EXCLUDED.status
                WHERE goals.user_id = EXCLUDED.user_id
                """)
                .param("userId", currentUser.id())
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
        return jdbc.sql("SELECT " + COLUMNS + " FROM goals WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .query((rs, rowNum) -> toGoal(rs))
                .optional();
    }

    @Override
    public List<Goal> findAll() {
        return jdbc.sql("SELECT " + COLUMNS + " FROM goals WHERE user_id = :userId ORDER BY position")
                .param("userId", currentUser.id())
                .query((rs, rowNum) -> toGoal(rs))
                .list();
    }

    @Override
    public int nextPosition() {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) + 1 FROM goals WHERE user_id = :userId")
                .param("userId", currentUser.id())
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM goals WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .update();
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
