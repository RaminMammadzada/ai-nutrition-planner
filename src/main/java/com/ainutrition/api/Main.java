package com.ainutrition.api;

import com.ainutrition.agentic.*;
import com.ainutrition.domain.PlanConstraints;
import com.ainutrition.domain.UserProfile;
import com.ainutrition.nutrition.FoodSearchService;
import com.ainutrition.nutrition.NutritionCalculator;
import com.ainutrition.persistence.MealRepository;
import com.ainutrition.planner.DeterministicPlanValidator;
import com.ainutrition.planner.MealPlannerAgent;
import com.ainutrition.planner.MealPlanningWorkflow;
import com.ainutrition.safety.SafetyBoundaryService;
import com.ainutrition.tools.NutritionTools;
import com.ainutrition.workflow.MealLoggingWorkflow;
import com.ainutrition.workflow.MealWorkflowResult;

import java.util.Set;

public class Main {

    public static void main(String[] args) {
        FoodSearchService foodSearch = new FoodSearchService();
        SafetyBoundaryService safety = new SafetyBoundaryService();
        NutritionCalculator calculator = new NutritionCalculator(foodSearch);
        NutritionTools tools = new NutritionTools(calculator, safety, foodSearch);

        SupervisorNutritionAgent supervisor = new SupervisorNutritionAgent(
                safety,
                new IntakeParserAgent(),
                new FoodMatcherAgent(foodSearch),
                tools,
                new CoachAgent());

        MealLoggingWorkflow workflow = new MealLoggingWorkflow(supervisor, new MealRepository());

        UserProfile profile = new UserProfile("user-1", "US", 30, Set.of("peanut"), Set.of(), 250, 1200, 2000);

        MealWorkflowResult result = workflow.process("I ate chicken rice bowl with avocado and a coke", profile, true);
        System.out.println("Meal success: " + result.success());
        System.out.println("Explanation: " + result.explanation());

        MealPlanningWorkflow planningWorkflow = new MealPlanningWorkflow(
                new MealPlannerAgent(),
                new DeterministicPlanValidator(calculator),
                3
        );
        var plan = planningWorkflow.buildPlan(new PlanConstraints(3, 110, 700, 2200, Set.of()), profile);
        System.out.println("Plan success: " + plan.success() + ", iterations=" + plan.iterations());
    }
}
