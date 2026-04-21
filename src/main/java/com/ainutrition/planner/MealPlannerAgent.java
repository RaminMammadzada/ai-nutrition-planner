package com.ainutrition.planner;

import com.ainutrition.domain.*;

import java.util.ArrayList;
import java.util.List;

public class MealPlannerAgent {

    public MealPlanDraft proposePlan(PlanConstraints constraints, int iteration) {
        List<MealPlanDay> days = new ArrayList<>();
        for (int day = 1; day <= constraints.days(); day++) {
            double chickenGram = iteration == 0 ? 90 : 150;
            double riceGram = iteration == 0 ? 220 : 150;
            days.add(new MealPlanDay(day, List.of(
                    new ConfirmedFoodItem("fdc_chicken_breast", "chicken breast cooked", chickenGram, "iter-%d chicken".formatted(iteration)),
                    new ConfirmedFoodItem("fdc_white_rice", "white rice cooked", riceGram, "iter-%d rice".formatted(iteration)),
                    new ConfirmedFoodItem("fdc_avocado", "avocado raw", 70, "iter-%d avocado".formatted(iteration))
            )));
        }
        return new MealPlanDraft(days, "Iteration %d proposal".formatted(iteration));
    }
}
