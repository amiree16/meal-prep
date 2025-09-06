package com.amiree16.mealprep.domain;
import java.util.List;
public class Recipe {
    private final String name;
    private final int defaultServings;
    private final List<RecipeIngredient> ingredients;

    public Recipe(String name, int defaultServings, List<RecipeIngredient> ingredients) {
        this.name = name;
        this.defaultServings = defaultServings;
        this.ingredients = List.copyOf(ingredients);
    }

    public String getName() {
        return name;
    }
    public int getDefaultServings() {
        return defaultServings;
    }
    public List<RecipeIngredient> getIngredients() {return ingredients;}

    @Override
    public String toString() {
        return name + " (serves" + defaultServings + "): " + ingredients;
    }

}
