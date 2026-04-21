package com.ainutrition.domain;

import java.util.List;

public record NutritionResult(
        double caloriesKcal,
        double proteinG,
        double carbsG,
        double fatG,
        double fiberG,
        double sodiumMg,
        List<String> sourceFoodIds,
        List<String> portionAssumptions,
        double confidence,
        boolean requiresUserConfirmation
) {
}
