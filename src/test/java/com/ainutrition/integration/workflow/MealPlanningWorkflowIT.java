package com.ainutrition.integration.workflow;

import com.ainutrition.domain.PlanConstraints;
import com.ainutrition.domain.UserProfile;
import com.ainutrition.integration.config.IntegrationTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Integration: Meal planning workflow")
class MealPlanningWorkflowIT {

    @Test
    @DisplayName("returns validated plan within iteration budget")
    void returnsValidatedPlan() {
        var workflow = IntegrationTestSupport.mealPlanningWorkflow(3);

        var result = workflow.buildPlan(
                new PlanConstraints(3, 40, 900, 2400, Set.of()),
                new UserProfile("plan-user", "US", 29, Set.of(), Set.of(), 100, 2300, 2400)
        );

        assertTrue(result.success());
        assertTrue(result.iterations() <= 3);
        assertNotNull(result.draft());
    }

    @Test
    @DisplayName("returns deterministic fail-safe when constraints are impossible")
    void returnsFailSafeOnImpossibleConstraints() {
        var workflow = IntegrationTestSupport.mealPlanningWorkflow(2);

        var result = workflow.buildPlan(
                new PlanConstraints(2, 500, 250, 100, Set.of()),
                new UserProfile("plan-user-2", "US", 29, Set.of(), Set.of(), 100, 2300, 2400)
        );

        assertFalse(result.success());
        assertEquals(2, result.iterations());
        assertTrue(result.message().contains("Fail-safe"));
    }
}
