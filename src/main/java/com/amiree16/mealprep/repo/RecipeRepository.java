package com.amiree16.mealprep.repo;

import com.amiree16.mealprep.domain.Recipe;

import java.util.*;

public interface RecipeRepository {
    void saveRecipe(Recipe recipe);
    Optional<Recipe> findByName(String name);
    List<Recipe> findAll();
}
