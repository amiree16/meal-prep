package com.amiree16.mealprep.domain;

import java.util.EnumMap;
import java.util.Map;

public class DayPlan {
    private final Map<MealSlot, PlannedMeal> meals = new EnumMap<>(MealSlot.class);

    public void set(MealSlot slot, PlannedMeal meal) { meals.put(slot, meal); }

    public PlannedMeal get(MealSlot slot) { return meals.get(slot); }

    public Map<MealSlot, PlannedMeal> allMeals() { return Map.copyOf(meals); }
}
