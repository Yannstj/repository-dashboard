package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.RecipeRepository;
import com.coloredsekai.dashboard.domain.MealType;
import com.coloredsekai.dashboard.domain.Recipe;

@Repository
class JdbcRecipeRepository implements RecipeRepository {

    private static final String COLUMNS = "id, title, meal_type, image_url, ingredients, instructions, position";

    private final JdbcClient jdbc;

    JdbcRecipeRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(Recipe recipe) {
        jdbc.sql("""
                INSERT INTO recipes (id, title, meal_type, image_url, ingredients, instructions, position)
                VALUES (:id, :title, :mealType, :imageUrl, :ingredients, :instructions, :position)
                ON CONFLICT (id) DO UPDATE SET
                    title = EXCLUDED.title,
                    meal_type = EXCLUDED.meal_type,
                    image_url = EXCLUDED.image_url,
                    ingredients = EXCLUDED.ingredients,
                    instructions = EXCLUDED.instructions
                """)
                .param("id", recipe.id())
                .param("title", recipe.title())
                .param("mealType", recipe.mealType().value())
                .param("imageUrl", recipe.imageUrl())
                .param("ingredients", recipe.ingredients())
                .param("instructions", recipe.instructions())
                .param("position", recipe.position())
                .update();
    }

    @Override
    public Optional<Recipe> findById(UUID id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM recipes WHERE id = :id")
                .param("id", id)
                .query((rs, rowNum) -> toRecipe(rs))
                .optional();
    }

    @Override
    public List<Recipe> findAll() {
        return jdbc.sql("SELECT " + COLUMNS + " FROM recipes ORDER BY position")
                .query((rs, rowNum) -> toRecipe(rs))
                .list();
    }

    @Override
    public int nextPosition() {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) + 1 FROM recipes")
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM recipes WHERE id = :id").param("id", id).update();
    }

    private static Recipe toRecipe(ResultSet rs) throws SQLException {
        return new Recipe(
                rs.getObject("id", UUID.class),
                rs.getString("title"),
                MealType.fromValue(rs.getString("meal_type")),
                rs.getString("image_url"),
                rs.getString("ingredients"),
                rs.getString("instructions"),
                rs.getInt("position"));
    }
}
