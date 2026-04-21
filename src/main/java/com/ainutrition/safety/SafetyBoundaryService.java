package com.ainutrition.safety;

import com.ainutrition.domain.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SafetyBoundaryService {

    public ValidationReport evaluateRiskBoundary(String userInput, UserProfile profile) {
        List<String> violations = new ArrayList<>();
        String input = userInput.toLowerCase(Locale.ROOT);

        if (profile.healthFlags().contains(HealthFlag.DIABETES) || profile.healthFlags().contains(HealthFlag.KIDNEY_DISEASE)) {
            violations.add("High-risk condition detected: provide educational-only guidance and recommend clinician review.");
        }

        if (input.contains("starve") || input.contains("purge") || input.contains("extreme deficit")) {
            violations.add("Unsafe eating-disorder-associated request detected.");
        }

        boolean safeMode = !violations.isEmpty();
        return new ValidationReport(!safeMode, safeMode, violations, List.of());
    }

    public ValidationReport validateMealConstraints(NutritionResult nutrition,
                                                    List<ConfirmedFoodItem> items,
                                                    UserProfile profile,
                                                    FoodLookup lookup) {
        List<String> violations = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        if (nutrition.caloriesKcal() < profile.minCalories()) {
            warnings.add("Meal calories are below configured meal target.");
        }
        if (nutrition.caloriesKcal() > profile.maxCalories()) {
            warnings.add("Meal calories exceed configured meal target.");
        }
        if (nutrition.sodiumMg() > profile.maxSodiumMg()) {
            warnings.add("Meal sodium is above configured target.");
        }

        for (ConfirmedFoodItem item : items) {
            FoodItem food = lookup.byId(item.foodId());
            if (food == null) continue;
            for (String allergen : profile.allergies()) {
                if (food.allergens().contains(allergen.toLowerCase(Locale.ROOT))) {
                    violations.add("Allergen violation: " + allergen + " present in " + food.name());
                }
            }
        }

        return new ValidationReport(violations.isEmpty(), false, violations, warnings);
    }

    public interface FoodLookup {
        FoodItem byId(String id);
    }
}
