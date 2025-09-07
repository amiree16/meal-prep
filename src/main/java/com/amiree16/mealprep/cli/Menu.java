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
                5) Generate Shopping List
                0) Exit
                """);
            System.out.print("Choose: ");
            switch (in.nextLine().trim()) {
                case "1" -> addRecipe();
                case "2" -> listRecipes();
                case "3" -> assign(plan);
                case "4" -> printPlan(plan);
                case "5" -> generateShoppingList(plan);
                case "0" -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addRecipe() {
        System.out.print("Recipe name: ");
        String name = in.nextLine().trim();
        int servings = readInt("Default servings (e.g., 2):", 1, 100);

        List<RecipeIngredient> ris = new ArrayList<>();
        while (true) {
            System.out.print("Ingredient name (blank to finish): ");
            String ingName = in.nextLine().trim();
            if (ingName.isEmpty()) break;

            Category cat = Category.PANTRY;
            Ingredient ing = new Ingredient(ingName, cat);

            double amt = readDouble("Amount:", 0.0001);

            Unit unit = readEnum("Unit (choose one):", Unit.class);

            ris.add(new RecipeIngredient(ing, amt, unit));
        }
        Recipe r = new Recipe(name, servings, ris);
        recipes.saveRecipe(r);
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
        int idx = readInt("Pick recipe number:", 1, all.size()) - 1;

        if (idx < 0 || idx >= all.size()) { System.out.println("Invalid."); return; }
        Recipe r = all.get(idx);

        DayOfWeek day = readEnum("Day (MONDAY..SUNDAY):", DayOfWeek.class);

        MealSlot slot = readEnum("Slot:", MealSlot.class);

        int servings = readInt("Servings:", 1, 50);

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
    private boolean yesNo(String prompt) {
        while (true) {
            System.out.print(prompt + " [y/n]: ");
            String s = in.nextLine().trim().toLowerCase();
            if (s.equals("y") || s.equals("yes")) return true;
            if (s.equals("n") || s.equals("no")) return false;
            System.out.println("Please type y or n.");
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + " ");
            try {
                int v = Integer.parseInt(in.nextLine().trim());
                if (v < min || v > max) throw new NumberFormatException();
                return v;
            } catch (NumberFormatException e) {
                System.out.printf("Enter a number in [%d..%d].%n", min, max);
            }
        }
    }

    private double readDouble(String prompt, double minInclusive) {
        while (true) {
            System.out.print(prompt + " ");
            try {
                double v = Double.parseDouble(in.nextLine().trim());
                if (v < minInclusive) throw new NumberFormatException();
                return v;
            } catch (NumberFormatException e) {
                System.out.printf("Enter a number >= %.2f.%n", minInclusive);
            }
        }
    }

    private <E extends Enum<E>> E readEnum(String prompt, Class<E> type) {
        System.out.printf("%s %s%n", prompt, java.util.Arrays.toString(type.getEnumConstants()));
        while (true) {
            String s = in.nextLine().trim().toUpperCase();
            try { return java.lang.Enum.valueOf(type, s); }
            catch (IllegalArgumentException e) { System.out.print("Try again: "); }
        }
    }
    private void generateShoppingList(MealPlan plan) {
        var svc = new com.amiree16.mealprep.service.ShoppingListService();
        var lines = svc.generateLines(plan);
        lines.forEach(System.out::println);
    }


}
