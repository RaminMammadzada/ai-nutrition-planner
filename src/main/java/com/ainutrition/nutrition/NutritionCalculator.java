package com.ainutrition.nutrition;

import com.ainutrition.domain.ConfirmedFoodItem;
import com.ainutrition.domain.FoodItem;
import com.ainutrition.domain.NutritionResult;

import java.util.ArrayList;
import java.util.List;

public class NutritionCalculator {

    private final FoodSearchService foodSearchService;

    public NutritionCalculator(FoodSearchService foodSearchService) {
        this.foodSearchService = foodSearchService;
    }

    public NutritionResult calculate(List<ConfirmedFoodItem> items, double confidence, boolean requiresConfirmation) {
        double calories = 0;
        double protein = 0;
        double carbs = 0;
        double fat = 0;
        double fiber = 0;
        double sodium = 0;
        List<String> sourceIds = new ArrayList<>();
        List<String> assumptions = new ArrayList<>();

        for (ConfirmedFoodItem item : items) {
            FoodItem food = foodSearchService.byId(item.foodId());
            if (food == null) {
                continue;
            }
            double ratio = item.grams() / 100.0;
            calories += food.kcalPer100g() * ratio;
            protein += food.proteinPer100g() * ratio;
            carbs += food.carbsPer100g() * ratio;
            fat += food.fatPer100g() * ratio;
            fiber += food.fiberPer100g() * ratio;
            sodium += food.sodiumMgPer100g() * ratio;
            sourceIds.add(food.id());
            assumptions.add(item.assumption());
        }

        return new NutritionResult(round(calories), round(protein), round(carbs), round(fat), round(fiber),
                round(sodium), sourceIds, assumptions, confidence, requiresConfirmation);
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
