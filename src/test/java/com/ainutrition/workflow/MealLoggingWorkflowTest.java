package com.ainutrition.workflow;

import com.ainutrition.agentic.*;
import com.ainutrition.domain.HealthFlag;
import com.ainutrition.domain.UserProfile;
import com.ainutrition.nutrition.FoodSearchService;
import com.ainutrition.nutrition.NutritionCalculator;
import com.ainutrition.persistence.MealRepository;
import com.ainutrition.safety.SafetyBoundaryService;
import com.ainutrition.tools.NutritionTools;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MealLoggingWorkflowTest {

    private MealLoggingWorkflow workflow() {
        FoodSearchService foodSearch = new FoodSearchService();
        SafetyBoundaryService safety = new SafetyBoundaryService();
        NutritionTools tools = new NutritionTools(new NutritionCalculator(foodSearch), safety, foodSearch);
        SupervisorNutritionAgent supervisor = new SupervisorNutritionAgent(
                safety,
                new IntakeParserAgent(null, new com.fasterxml.jackson.databind.ObjectMapper(), new com.ainutrition.llm.JsonSchemaValidator()),
                new FoodMatcherAgent(foodSearch, null, new com.fasterxml.jackson.databind.ObjectMapper(), new com.ainutrition.llm.JsonSchemaValidator()),
                tools,
                new CoachAgent());
        return new MealLoggingWorkflow(supervisor, new MealRepository());
    }

    @Test
    void mealLoggingSuccess() {
        MealWorkflowResult result = workflow().process(
                "2 eggs and toast",
                new UserProfile("u1", "US", 29, Set.of(), Set.of(), 100, 1000, 2000),
                true
        );

        assertTrue(result.success());
        assertFalse(result.safeMode());
        assertNotNull(result.nutritionResult());
        assertTrue(result.nutritionResult().caloriesKcal() > 0);
    }

    @Test
    void allergyViolationBlocked() {
        MealWorkflowResult result = workflow().process(
                "2 eggs and toast",
                new UserProfile("u1", "US", 29, Set.of("egg"), Set.of(), 100, 1000, 2000),
                true
        );

        assertFalse(result.success());
        assertFalse(result.safeMode());
        assertTrue(result.messages().stream().anyMatch(m -> m.contains("Allergen violation")));
    }

    @Test
    void highRiskUserGoesToSafeMode() {
        MealWorkflowResult result = workflow().process(
                "create a strict plan",
                new UserProfile("u2", "US", 42, Set.of(), Set.of(HealthFlag.DIABETES), 100, 1000, 2000),
                false
        );

        assertFalse(result.success());
        assertTrue(result.safeMode());
    }
}
