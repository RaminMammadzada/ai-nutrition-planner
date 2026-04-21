package com.ainutrition.persistence;

import com.ainutrition.domain.MealLog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PostgresMealRepository {

    private final Connection connection;

    public PostgresMealRepository(Connection connection) {
        this.connection = connection;
    }

    public void save(MealLog mealLog) {
        String sql = """
                INSERT INTO meals (id, user_id, raw_input, nutrition_json, confidence, requires_confirmation, created_at)
                VALUES (?, ?, ?, ?::jsonb, ?, ?, ?)
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, mealLog.id());
            ps.setString(2, mealLog.userId());
            ps.setString(3, mealLog.rawInput());
            ps.setString(4, mealLog.nutritionResult().toString());
            ps.setDouble(5, mealLog.nutritionResult().confidence());
            ps.setBoolean(6, mealLog.nutritionResult().requiresUserConfirmation());
            ps.setObject(7, mealLog.createdAt());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to save meal", e);
        }
    }
}
