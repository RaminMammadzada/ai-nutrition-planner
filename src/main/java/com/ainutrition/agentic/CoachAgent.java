package com.ainutrition.agentic;

import com.ainutrition.domain.NutritionResult;

public class CoachAgent {

    public String explain(NutritionResult result) {
        return "Estimated meal totals: " + result.caloriesKcal() + " kcal, " + result.proteinG() + "g protein, "
                + result.carbsG() + "g carbs, " + result.fatG() + "g fat. "
                + "Review assumptions before saving.";
    }
}
