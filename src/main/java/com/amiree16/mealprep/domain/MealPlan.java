package com.amiree16.mealprep.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

public class MealPlan {
    private final LocalDate weekStart;
    private final Map<DayOfWeek, DayPlan> days = new EnumMap<>(DayOfWeek.class);

    public MealPlan(LocalDate weekStart) {
        this.weekStart = weekStart;
        for (DayOfWeek day : DayOfWeek.values()) {
            days.put(day, new DayPlan());
        }
    }

    public LocalDate getWeekStart() { return weekStart; }

    public Map<DayOfWeek, DayPlan> allDays() { return Map.copyOf(days); }

    public DayPlan day(DayOfWeek d) { return days.get(d); }
}
