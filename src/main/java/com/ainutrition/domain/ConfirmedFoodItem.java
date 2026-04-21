package com.ainutrition.domain;

public record ConfirmedFoodItem(
        String foodId,
        String foodName,
        double grams,
        String assumption
) {
}
