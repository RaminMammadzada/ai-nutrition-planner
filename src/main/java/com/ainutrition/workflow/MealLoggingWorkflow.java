package com.ainutrition.workflow;

import com.ainutrition.agentic.SupervisorNutritionAgent;
import com.ainutrition.domain.MealLog;
import com.ainutrition.domain.UserProfile;
import com.ainutrition.persistence.MealRepository;

import java.time.Instant;
import java.util.UUID;

public class MealLoggingWorkflow {

    private final SupervisorNutritionAgent supervisor;
    private final MealRepository mealRepository;

    public MealLoggingWorkflow(SupervisorNutritionAgent supervisor, MealRepository mealRepository) {
        this.supervisor = supervisor;
        this.mealRepository = mealRepository;
    }

    public MealWorkflowResult process(String rawInput, UserProfile profile, boolean userConfirmed) {
        MealWorkflowResult result = supervisor.runMealLogging(rawInput, profile);
        if (result.success() && userConfirmed) {
            MealLog saved = new MealLog(UUID.randomUUID().toString(), profile.userId(), rawInput,
                    result.confirmedItems(), result.nutritionResult(), Instant.now());
            mealRepository.save(saved);
        }
        return result;
    }
}
