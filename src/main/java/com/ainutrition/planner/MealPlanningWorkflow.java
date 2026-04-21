package com.ainutrition.planner;

import com.ainutrition.domain.*;

public class MealPlanningWorkflow {

    private final MealPlannerAgent plannerAgent;
    private final DeterministicPlanValidator validator;
    private final int maxIterations;

    public MealPlanningWorkflow(MealPlannerAgent plannerAgent,
                                DeterministicPlanValidator validator,
                                int maxIterations) {
        this.plannerAgent = plannerAgent;
        this.validator = validator;
        this.maxIterations = maxIterations;
    }

    public PlanResult buildPlan(PlanConstraints constraints, UserProfile profile) {
        MealPlanDraft lastDraft = null;
        ValidationReport lastValidation = null;

        for (int i = 0; i < maxIterations; i++) {
            lastDraft = plannerAgent.proposePlan(constraints, i);
            lastValidation = validator.validate(lastDraft, constraints, profile);
            if (lastValidation.allowed()) {
                return new PlanResult(true, i + 1, lastDraft, lastValidation, "Validated plan generated.");
            }
        }

        return new PlanResult(false, maxIterations, lastDraft, lastValidation,
                "Fail-safe triggered: unable to satisfy constraints within max iterations.");
    }

    public record PlanResult(boolean success,
                             int iterations,
                             MealPlanDraft draft,
                             ValidationReport validation,
                             String message) {
    }
}
