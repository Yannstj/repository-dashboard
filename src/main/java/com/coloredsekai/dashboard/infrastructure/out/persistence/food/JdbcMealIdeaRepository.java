package com.coloredsekai.dashboard.infrastructure.out.persistence.food;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.MealIdeaRepository;
import com.coloredsekai.dashboard.domain.food.MealIdea;
import com.coloredsekai.dashboard.domain.food.MealType;
import com.coloredsekai.dashboard.infrastructure.security.CurrentUser;

@Repository
class JdbcMealIdeaRepository implements MealIdeaRepository {

    private final JdbcClient jdbc;
    private final CurrentUser currentUser;

    JdbcMealIdeaRepository(JdbcClient jdbc, CurrentUser currentUser) {
        this.jdbc = jdbc;
        this.currentUser = currentUser;
    }

    @Override
    public void save(MealIdea mealIdea) {
        jdbc.sql("""
                INSERT INTO meal_ideas (id, meal_type, name, position, user_id)
                VALUES (:id, :type, :name, :position, :userId)
                ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name
                WHERE meal_ideas.user_id = EXCLUDED.user_id
                """)
                .param("userId", currentUser.id())
                .param("id", mealIdea.id())
                .param("type", mealIdea.type().value())
                .param("name", mealIdea.name())
                .param("position", mealIdea.position())
                .update();
    }

    @Override
    public Optional<MealIdea> findById(UUID id) {
        return jdbc.sql("SELECT id, meal_type, name, position FROM meal_ideas WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .query((rs, rowNum) -> toMealIdea(rs))
                .optional();
    }

    @Override
    public List<MealIdea> findAll() {
        return jdbc.sql("SELECT id, meal_type, name, position FROM meal_ideas WHERE user_id = :userId ORDER BY position")
                .param("userId", currentUser.id())
                .query((rs, rowNum) -> toMealIdea(rs))
                .list();
    }

    @Override
    public int nextPosition() {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) + 1 FROM meal_ideas WHERE user_id = :userId")
                .param("userId", currentUser.id())
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM meal_ideas WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .update();
    }

    private static MealIdea toMealIdea(ResultSet rs) throws SQLException {
        return new MealIdea(
                rs.getObject("id", UUID.class),
                MealType.fromValue(rs.getString("meal_type")),
                rs.getString("name"),
                rs.getInt("position"));
    }
}
