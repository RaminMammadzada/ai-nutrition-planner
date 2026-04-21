package com.ainutrition.integration.config;

import com.ainutrition.agentic.*;
import com.ainutrition.llm.JsonSchemaValidator;
import com.ainutrition.nutrition.FoodSearchService;
import com.ainutrition.nutrition.NutritionCalculator;
import com.ainutrition.persistence.MealRepository;
import com.ainutrition.planner.DeterministicPlanValidator;
import com.ainutrition.planner.MealPlannerAgent;
import com.ainutrition.planner.MealPlanningWorkflow;
import com.ainutrition.safety.SafetyBoundaryService;
import com.ainutrition.tools.NutritionTools;
import com.ainutrition.workflow.MealLoggingWorkflow;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class IntegrationTestSupport {

    private IntegrationTestSupport() {
    }

    public static MealLoggingWorkflow mealLoggingWorkflow() {
        FoodSearchService foodSearch = new FoodSearchService();
        SafetyBoundaryService safety = new SafetyBoundaryService();
        NutritionCalculator calculator = new NutritionCalculator(foodSearch);
        NutritionTools tools = new NutritionTools(calculator, safety, foodSearch);

        SupervisorNutritionAgent supervisor = new SupervisorNutritionAgent(
                safety,
                new IntakeParserAgent(null, new ObjectMapper(), new JsonSchemaValidator()),
                new FoodMatcherAgent(foodSearch, null, new ObjectMapper(), new JsonSchemaValidator()),
                tools,
                new CoachAgent()
        );

        return new MealLoggingWorkflow(supervisor, new MealRepository());
    }

    public static MealPlanningWorkflow mealPlanningWorkflow(int maxIterations) {
        NutritionCalculator calculator = new NutritionCalculator(new FoodSearchService());
        return new MealPlanningWorkflow(
                new MealPlannerAgent(),
                new DeterministicPlanValidator(calculator),
                maxIterations
        );
    }
}
