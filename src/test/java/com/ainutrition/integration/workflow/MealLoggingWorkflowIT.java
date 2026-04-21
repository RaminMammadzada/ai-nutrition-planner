package com.ainutrition.integration.workflow;

import com.ainutrition.domain.HealthFlag;
import com.ainutrition.domain.UserProfile;
import com.ainutrition.integration.config.IntegrationTestSupport;
import com.ainutrition.workflow.MealWorkflowResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Integration: Meal logging workflow")
class MealLoggingWorkflowIT {

    @Test
    @DisplayName("logs meal end-to-end for normal profile")
    void logsMealSuccessfully() {
        MealWorkflowResult result = IntegrationTestSupport.mealLoggingWorkflow().process(
                "chicken rice bowl with avocado and coke",
                new UserProfile("it-user", "US", 31, Set.of(), Set.of(), 200, 1200, 2200),
                true
        );

        assertTrue(result.success());
        assertFalse(result.safeMode());
        assertNotNull(result.nutritionResult());
        assertTrue(result.nutritionResult().caloriesKcal() > 0);
        assertFalse(result.confirmedItems().isEmpty());
    }

    @Test
    @DisplayName("blocks unsafe medical-adjacent request")
    void routesHighRiskRequestToSafeMode() {
        MealWorkflowResult result = IntegrationTestSupport.mealLoggingWorkflow().process(
                "build me strict treatment diet",
                new UserProfile("it-risk", "US", 45, Set.of(), Set.of(HealthFlag.DIABETES), 200, 1200, 2200),
                false
        );

        assertFalse(result.success());
        assertTrue(result.safeMode());
        assertTrue(result.messages().stream().anyMatch(m -> m.toLowerCase().contains("high-risk")));
    }
}
