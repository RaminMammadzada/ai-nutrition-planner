package com.ainutrition.domain;

import java.util.Set;

public record UserProfile(
        String userId,
        String locale,
        int age,
        Set<String> allergies,
        Set<HealthFlag> healthFlags,
        int minCalories,
        int maxCalories,
        int maxSodiumMg
) {
}
