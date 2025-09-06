package com.amiree16.mealprep.domain;

public class RecipeIngredient {
    private final Ingredient ingredient;
    private final double ammount;
    private final Unit unit;
    public RecipeIngredient(Ingredient ingredient, double ammount, Unit unit) {
        this.ingredient = ingredient;
        this.ammount = ammount;
        this.unit = unit;
    }

    public Ingredient getIngredient() {return ingredient;}
    public double getAmmount() {return ammount;}
    public Unit getUnit() {return unit;}

    @Override
    public String toString() {
        return ammount + " " + unit + " " + ingredient.getName();
    }

}
