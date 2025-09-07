package com.amiree16.mealprep.cli;

import com.amiree16.mealprep.domain.*;
import com.amiree16.mealprep.repo.RecipeRepository;
import com.amiree16.mealprep.service.MealPlannerService;
import com.amiree16.mealprep.domain.Category;

import java.time.*;
import java.util.*;

public class Menu {
    private final Scanner in = new Scanner(System.in);
    private final RecipeRepository recipes;
    private final MealPlannerService planner;

    public Menu(RecipeRepository recipes, MealPlannerService planner) {
        this.recipes = recipes; this.planner = planner;
    }

    public void run() {
        MealPlan plan = planner.createWeek(LocalDate.now());
        while (true) {
            System.out.println("""
                === MealPrep ===
                1) Add recipe
                2) List recipes
                3) Assign recipe to day/slot
                4) Print week plan
                0) Exit
                """);
            System.out.print("Choose: ");
            switch (in.nextLine().trim()) {
                case "1" -> addRecipe();
                case "2" -> listRecipes();
                case "3" -> assign(plan);
                case "4" -> printPlan(plan);
                case "0" -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addRecipe() {
        System.out.print("Recipe name: ");
        String name = in.nextLine().trim();
        System.out.print("Default servings (e.g., 2): ");
        int servings = Integer.parseInt(in.nextLine().trim());

        List<RecipeIngredient> ris = new ArrayList<>();
        while (true) {
            System.out.print("Ingredient name (blank to finish): ");
            String ingName = in.nextLine().trim();
            if (ingName.isEmpty()) break;

            Category cat = Category.PANTRY;
            Ingredient ing = new Ingredient(ingName, cat);

            System.out.print("Amount (number): ");
            double amt = Double.parseDouble(in.nextLine().trim());

            System.out.print("Unit (G,KG,ML,L,PC,TSP,TBSP,CUP): ");
            Unit unit = Unit.valueOf(in.nextLine().trim().toUpperCase());

            ris.add(new RecipeIngredient(ing, amt, unit));
        }
        Recipe r = new Recipe(name, servings, ris);
        recipes.saveRecipe(r); // <-- fix
        System.out.println("Saved recipe: " + r.getName());
    }

    private void listRecipes() {
        var all = recipes.findAll();
        if (all.isEmpty()) { System.out.println("(no recipes)"); return; }
        for (int i = 0; i < all.size(); i++) {
            System.out.println((i + 1) + ") " + all.get(i).getName());
        }
    }

    private void assign(MealPlan plan) {
        var all = recipes.findAll();
        if (all.isEmpty()) { System.out.println("Add recipes first."); return; }
        listRecipes();
        System.out.print("Pick recipe number: ");
        int idx = Integer.parseInt(in.nextLine().trim()) - 1;
        if (idx < 0 || idx >= all.size()) { System.out.println("Invalid."); return; }
        Recipe r = all.get(idx);

        System.out.print("Day (MONDAY..SUNDAY): ");
        DayOfWeek day = DayOfWeek.valueOf(in.nextLine().trim().toUpperCase());

        System.out.print("Slot (BREAKFAST/LUNCH/DINNER): ");
        MealSlot slot = MealSlot.valueOf(in.nextLine().trim().toUpperCase());

        System.out.print("Servings: ");
        int servings = Integer.parseInt(in.nextLine().trim());

        planner.assign(plan, day, slot, r, servings);
        System.out.println("Assigned.");
    }

    private void printPlan(MealPlan plan) {
        System.out.println("Week starting " + plan.getWeekStart());
        plan.allDays().forEach((d, dp) -> {
            System.out.print(d + ": ");
            var list = dp.allMeals().values().stream()
                    .map(pm -> pm.getRecipe().getName() + " x" + pm.getServings())
                    .toList();
            System.out.println(list.isEmpty() ? "-" : String.join(", ", list));
        });
    }
}
