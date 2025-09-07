package com.amiree16.mealprep.service;

import com.amiree16.mealprep.domain.*;

import java.util.*;

public class ShoppingListService {
    private final UnitConverter conv = new UnitConverter();

    public List<String> generateLines(MealPlan plan) {
        Map<Ingredient, Double> grams = new HashMap<>();
        Map<Ingredient, Double> mls   = new HashMap<>();
        Map<Ingredient, Double> pcs   = new HashMap<>();

        plan.allDays().values().forEach(dayPlan -> {
            for (PlannedMeal pm : dayPlan.allMeals().values()) {
                Recipe recipe = pm.getRecipe();
                double factor = (double) pm.getServings() / recipe.getDefaultServings();
                for (RecipeIngredient ri : recipe.getIngredients()) {
                    double scaled = ri.getAmmount() * factor;
                    Quantity norm = conv.normalize(new Quantity(scaled, ri.getUnit()));

                    switch (norm.unit()) {
                        case G  -> grams.merge(ri.getIngredient(), norm.amount(), Double::sum);
                        case ML -> mls.merge(ri.getIngredient(), norm.amount(), Double::sum);
                        case PC -> pcs.merge(ri.getIngredient(), norm.amount(), Double::sum);
                        default -> throw new IllegalStateException("Unexpected unit: " + norm.unit());
                    }
                }
            }
        });

        List<String> out = new ArrayList<>();
        out.add("=== SHOPPING LIST ===");
        out.addAll(formatBucket("PRODUCE", grams, mls, pcs, Category.PRODUCE));
        out.addAll(formatBucket("DAIRY",   grams, mls, pcs, Category.DAIRY));
        out.addAll(formatBucket("MEAT",    grams, mls, pcs, Category.MEAT));
        out.addAll(formatBucket("BAKERY",  grams, mls, pcs, Category.BAKERY));
        out.addAll(formatBucket("PANTRY",  grams, mls, pcs, Category.PANTRY));
        out.addAll(formatBucket("FROZEN",  grams, mls, pcs, Category.FROZEN));
        out.addAll(formatBucket("OTHER",   grams, mls, pcs, Category.OTHER));
        return out;
    }

    private List<String> formatBucket(String title,
                                      Map<Ingredient, Double> grams,
                                      Map<Ingredient, Double> mls,
                                      Map<Ingredient, Double> pcs,
                                      Category category) {
        List<String> lines = new ArrayList<>();
        List<String> items = new ArrayList<>();

        grams.entrySet().stream()
                .filter(e -> e.getKey().getCategory() == category)
                .sorted(Comparator.comparing(e -> e.getKey().getName()))
                .forEach(e -> items.add(e.getKey().getName() + ": " + displayAmount(e.getValue(), Unit.G)));

        mls.entrySet().stream()
                .filter(e -> e.getKey().getCategory() == category)
                .sorted(Comparator.comparing(e -> e.getKey().getName()))
                .forEach(e -> items.add(e.getKey().getName() + ": " + displayAmount(e.getValue(), Unit.ML)));

        pcs.entrySet().stream()
                .filter(e -> e.getKey().getCategory() == category)
                .sorted(Comparator.comparing(e -> e.getKey().getName()))
                .forEach(e -> items.add(e.getKey().getName() + ": " + displayAmount(e.getValue(), Unit.PC)));

        if (!items.isEmpty()) {
            lines.add("\n" + title);
            lines.addAll(items);
        }
        return lines;
    }

    private String displayAmount(double baseAmount, Unit baseUnit) {
        if (baseUnit == Unit.G) {
            if (baseAmount >= 1000) return String.format("%.2f KG", baseAmount / 1000.0);
            return String.format("%.0f G", baseAmount);
        } else if (baseUnit == Unit.ML) {
            if (baseAmount >= 1000) return String.format("%.2f L", baseAmount / 1000.0);
            return String.format("%.0f ML", baseAmount);
        } else {
            return String.format("%.0f PC", baseAmount);
        }
    }
}
