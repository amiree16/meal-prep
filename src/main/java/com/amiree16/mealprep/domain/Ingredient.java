package com.amiree16.mealprep.domain;

import jdk.jfr.Category;

public class Ingredient {
    private final String name;
    private final Category category;

    public Ingredient(String name, Category category){
        this.name = name;
        this.category = category;
    }

    public String getName() {
        return name;
    }
    public Category getCategory() {return category;}

    @Override
    public String toString() {
        return name + " (" + category + ")";
    }
}
