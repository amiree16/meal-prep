package com.amiree16.mealprep.domain;

public class Quantity {
    private final double amount;
    private final Unit unit;
    public Quantity(double amount, Unit unit) { this.amount = amount; this.unit = unit; }
    public double amount() { return amount; }
    public Unit unit() { return unit; }
}
