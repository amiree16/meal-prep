package com.amiree16.mealprep.repo.inmem;

import com.amiree16.mealprep.domain.Recipe;
import com.amiree16.mealprep.repo.RecipeRepository;

import java.util.*;

public class InMemoryRecipeRepository implements RecipeRepository {
    private final Map<String, Recipe> byName = new HashMap<>();
    @Override public void saveRecipe(Recipe recipe) {
        byName.put(recipe.getName().toLowerCase(), recipe);
    }
    @Override public Optional<Recipe> findByName(String name){
        return Optional.ofNullable(byName.get(name.toLowerCase()));
    }
    @Override public List<Recipe> findAll(){
        return new ArrayList<>(byName.values());
    }
}