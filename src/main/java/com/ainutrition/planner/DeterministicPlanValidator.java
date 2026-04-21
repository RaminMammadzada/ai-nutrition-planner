package com.ainutrition.planner;

import com.ainutrition.domain.*;
import com.ainutrition.nutrition.NutritionCalculator;

import java.util.ArrayList;
import java.util.List;

public class DeterministicPlanValidator {

    private final NutritionCalculator calculator;

    public DeterministicPlanValidator(NutritionCalculator calculator) {
        this.calculator = calculator;
    }

    public ValidationReport validate(MealPlanDraft draft, PlanConstraints constraints, UserProfile profile) {
        List<String> violations = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        for (MealPlanDay day : draft.days()) {
            NutritionResult dayTotal = calculator.calculate(day.items(), 1.0, false);
            if (dayTotal.proteinG() < constraints.minProteinG()) {
                violations.add("Day " + day.dayIndex() + " protein below minimum");
            }
            if (dayTotal.caloriesKcal() > constraints.maxCaloriesPerDay()) {
                violations.add("Day " + day.dayIndex() + " calories exceed max");
            }
            if (dayTotal.sodiumMg() > constraints.maxSodiumMgPerDay()) {
                warnings.add("Day " + day.dayIndex() + " sodium above target");
            }
        }

        return new ValidationReport(violations.isEmpty(), false, violations, warnings);
    }
}
