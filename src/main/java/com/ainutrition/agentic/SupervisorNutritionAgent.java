package com.ainutrition.agentic;

import com.ainutrition.domain.*;
import com.ainutrition.observability.TracingSupport;
import com.ainutrition.safety.SafetyBoundaryService;
import com.ainutrition.tools.NutritionTools;
import com.ainutrition.workflow.MealWorkflowResult;

import java.util.List;

public class SupervisorNutritionAgent {

    private final SafetyBoundaryService safety;
    private final IntakeParserAgent parser;
    private final FoodMatcherAgent matcher;
    private final NutritionTools tools;
    private final CoachAgent coach;
    private final TracingSupport tracingSupport;

    public SupervisorNutritionAgent(SafetyBoundaryService safety,
                                    IntakeParserAgent parser,
                                    FoodMatcherAgent matcher,
                                    NutritionTools tools,
                                    CoachAgent coach) {
        this(safety, parser, matcher, tools, coach, new TracingSupport());
    }

    public SupervisorNutritionAgent(SafetyBoundaryService safety,
                                    IntakeParserAgent parser,
                                    FoodMatcherAgent matcher,
                                    NutritionTools tools,
                                    CoachAgent coach,
                                    TracingSupport tracingSupport) {
        this.safety = safety;
        this.parser = parser;
        this.matcher = matcher;
        this.tools = tools;
        this.coach = coach;
        this.tracingSupport = tracingSupport;
    }

    public MealWorkflowResult runMealLogging(String userInput, UserProfile profile) {
        return tracingSupport.traceAgentPath("Supervisor->Safety->Parser->Matcher->Calculator->Validator->Coach", () -> {
            ValidationReport riskCheck = safety.evaluateRiskBoundary(userInput, profile);
            tracingSupport.traceSafetyFlags(riskCheck.violations());
            if (riskCheck.requiresSafeMode()) {
                return MealWorkflowResult.safeMode(riskCheck.violations());
            }

            List<ParsedMealItem> parsed = tracingSupport.traceToolLatency("parse_meal", () -> parser.parse(userInput));
            List<ConfirmedFoodItem> matched = tracingSupport.traceToolLatency("match_foods", () -> matcher.match(parsed));

            boolean needsClarification = parsed.stream().anyMatch(ParsedMealItem::requiresClarification);
            double confidence = parsed.stream().mapToDouble(ParsedMealItem::confidence).average().orElse(0.0);

            NutritionResult result = tracingSupport.traceToolLatency(
                    "calculate_nutrition",
                    () -> tools.calculateNutrition(matched, confidence, needsClarification));
            ValidationReport nutritionValidation = tracingSupport.traceToolLatency(
                    "validate_meal",
                    () -> tools.validateMeal(result, matched, profile));

            if (!nutritionValidation.allowed()) {
                return MealWorkflowResult.blocked(nutritionValidation.violations(), parsed, matched, result);
            }

            String explanation = coach.explain(result);
            return MealWorkflowResult.success(parsed, matched, result, explanation, nutritionValidation.warnings());
        });
    }
}
