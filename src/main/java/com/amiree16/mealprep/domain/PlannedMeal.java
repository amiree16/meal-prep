package com.amiree16.mealprep.domain;

public class PlannedMeal {
    private final Recipe recipe;
    private final int servings;

    public PlannedMeal(Recipe recipe, int servings) {
        this.recipe = recipe;
        this.servings = servings;
    }
    public Recipe getRecipe() {return recipe;}
    public int getServings() {return servings;}
    @Override
    public String toString() {
        return recipe.getName() + " (serves " + servings + ")";
    }
}
