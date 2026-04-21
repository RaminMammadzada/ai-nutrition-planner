package com.ainutrition.domain;

import java.util.List;

public record MealPlanDay(
        int dayIndex,
        List<ConfirmedFoodItem> items
) {
}
