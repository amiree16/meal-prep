package com.amiree16.mealprep.service;

import com.amiree16.mealprep.domain.*;
import java.time.*;
import java.util.EnumMap;

public class MealPlannerService {
    public MealPlan createWeek(LocalDate weekStart){return new MealPlan(weekStart);}
    public void assign (MealPlan plan, DayOfWeek day, MealSlot slot, Recipe recipe, int servings){
        plan.day(day).set(slot, new PlannedMeal(recipe, servings));
    }
}
