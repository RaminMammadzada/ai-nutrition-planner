package com.ainutrition.tools;

import com.ainutrition.domain.ConfirmedFoodItem;
import com.ainutrition.domain.NutritionResult;
import com.ainutrition.domain.UserProfile;
import com.ainutrition.domain.ValidationReport;
import com.ainutrition.nutrition.FoodSearchService;
import com.ainutrition.nutrition.NutritionCalculator;
import com.ainutrition.safety.SafetyBoundaryService;

import java.util.List;

public class NutritionTools {

    private final NutritionCalculator calculator;
    private final SafetyBoundaryService safety;
    private final FoodSearchService foodSearch;

    public NutritionTools(NutritionCalculator calculator, SafetyBoundaryService safety, FoodSearchService foodSearch) {
        this.calculator = calculator;
        this.safety = safety;
        this.foodSearch = foodSearch;
    }

    public NutritionResult calculateNutrition(List<ConfirmedFoodItem> items, double confidence, boolean needsConfirmation) {
        return calculator.calculate(items, confidence, needsConfirmation);
    }

    public ValidationReport validateMeal(NutritionResult nutrition, List<ConfirmedFoodItem> items, UserProfile profile) {
        return safety.validateMealConstraints(nutrition, items, profile, foodSearch::byId);
    }
}
