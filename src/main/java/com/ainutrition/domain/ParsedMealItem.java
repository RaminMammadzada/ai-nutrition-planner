package com.ainutrition.domain;

public record ParsedMealItem(
        String rawText,
        String normalizedName,
        double estimatedGrams,
        boolean requiresClarification,
        double confidence
) {
}
