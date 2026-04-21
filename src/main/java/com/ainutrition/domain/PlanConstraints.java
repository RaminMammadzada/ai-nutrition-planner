package com.ainutrition.domain;

import java.util.Set;

public record PlanConstraints(
        int days,
        double minProteinG,
        double maxCaloriesPerDay,
        double maxSodiumMgPerDay,
        Set<String> excludedAllergens
) {
}
