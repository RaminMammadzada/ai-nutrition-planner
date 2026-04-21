package com.ainutrition.workflow;

import com.ainutrition.domain.PlanConstraints;
import com.ainutrition.domain.UserProfile;
import com.ainutrition.nutrition.FoodSearchService;
import com.ainutrition.nutrition.NutritionCalculator;
import com.ainutrition.planner.DeterministicPlanValidator;
import com.ainutrition.planner.MealPlannerAgent;
import com.ainutrition.planner.MealPlanningWorkflow;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MealPlanningWorkflowTest {

    @Test
    void succeedsWithinIterationBudget() {
        MealPlanningWorkflow workflow = new MealPlanningWorkflow(
                new MealPlannerAgent(),
                new DeterministicPlanValidator(new NutritionCalculator(new FoodSearchService())),
                3
        );

        var result = workflow.buildPlan(
                new PlanConstraints(2, 40, 800, 2300, Set.of()),
                new UserProfile("u1", "US", 30, Set.of(), Set.of(), 100, 2000, 2300)
        );

        assertTrue(result.success());
        assertTrue(result.iterations() <= 3);
    }

    @Test
    void failSafeWhenUnsatisfiable() {
        MealPlanningWorkflow workflow = new MealPlanningWorkflow(
                new MealPlannerAgent(),
                new DeterministicPlanValidator(new NutritionCalculator(new FoodSearchService())),
                2
        );

        var result = workflow.buildPlan(
                new PlanConstraints(2, 300, 300, 100, Set.of()),
                new UserProfile("u1", "US", 30, Set.of(), Set.of(), 100, 2000, 2300)
        );

        assertFalse(result.success());
        assertEquals(2, result.iterations());
        assertTrue(result.message().contains("Fail-safe"));
    }
}
