package com.ainutrition.domain;

import java.util.Set;

public record FoodItem(
        String id,
        String name,
        double kcalPer100g,
        double proteinPer100g,
        double carbsPer100g,
        double fatPer100g,
        double fiberPer100g,
        double sodiumMgPer100g,
        Set<String> allergens,
        String source
) {
}
