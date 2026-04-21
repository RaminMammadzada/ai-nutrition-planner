package com.ainutrition.domain;

import java.time.Instant;
import java.util.List;

public record MealLog(
        String id,
        String userId,
        String rawInput,
        List<ConfirmedFoodItem> confirmedItems,
        NutritionResult nutritionResult,
        Instant createdAt
) {
}
