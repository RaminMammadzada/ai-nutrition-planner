package com.ainutrition.persistence;

import com.ainutrition.domain.MealLog;

import java.util.ArrayList;
import java.util.List;

public class MealRepository {

    private final List<MealLog> logs = new ArrayList<>();

    public MealLog save(MealLog mealLog) {
        logs.add(mealLog);
        return mealLog;
    }

    public List<MealLog> all() {
        return List.copyOf(logs);
    }
}
