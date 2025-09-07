package com.amiree16.mealprep.cli;

import com.amiree16.mealprep.repo.inmem.InMemoryRecipeRepository;
import com.amiree16.mealprep.service.MealPlannerService;

public class App {
    public static void main(String[] args) {
        var repo = new InMemoryRecipeRepository();
        var planner = new MealPlannerService();
        new Menu(repo, planner).run();
    }
}
