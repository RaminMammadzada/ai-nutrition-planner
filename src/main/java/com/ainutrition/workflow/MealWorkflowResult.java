package com.ainutrition.workflow;

import com.ainutrition.domain.ConfirmedFoodItem;
import com.ainutrition.domain.NutritionResult;
import com.ainutrition.domain.ParsedMealItem;

import java.util.List;

public record MealWorkflowResult(
        boolean success,
        boolean safeMode,
        List<String> messages,
        List<ParsedMealItem> parsedItems,
        List<ConfirmedFoodItem> confirmedItems,
        NutritionResult nutritionResult,
        String explanation
) {
    public static MealWorkflowResult safeMode(List<String> messages) {
        return new MealWorkflowResult(false, true, messages, List.of(), List.of(), null,
                "I can provide only general educational guidance for this request.");
    }

    public static MealWorkflowResult blocked(List<String> messages,
                                             List<ParsedMealItem> parsed,
                                             List<ConfirmedFoodItem> confirmed,
                                             NutritionResult result) {
        return new MealWorkflowResult(false, false, messages, parsed, confirmed, result,
                "Meal could not be saved until issues are resolved.");
    }

    public static MealWorkflowResult success(List<ParsedMealItem> parsed,
                                             List<ConfirmedFoodItem> confirmed,
                                             NutritionResult result,
                                             String explanation,
                                             List<String> warnings) {
        return new MealWorkflowResult(true, false, warnings, parsed, confirmed, result, explanation);
    }
}
