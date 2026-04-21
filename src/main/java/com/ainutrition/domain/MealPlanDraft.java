package com.ainutrition.domain;

import java.util.List;

public record MealPlanDraft(
        List<MealPlanDay> days,
        String rationale
) {
}
