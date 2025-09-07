package com.amiree16.mealprep.service;

import com.amiree16.mealprep.domain.Quantity;
import com.amiree16.mealprep.domain.Unit;

public class UnitConverter {
    // normalize to base units: G for mass, ML for volume, PC for pieces
    public Quantity normalize(Quantity q) {
        return switch (q.unit()) {
            case KG -> new Quantity(q.amount() * 1000, Unit.G);
            case L  -> new Quantity(q.amount() * 1000, Unit.ML);
            case TBSP -> new Quantity(q.amount() * 15, Unit.ML);
            case TSP  -> new Quantity(q.amount() * 5, Unit.ML);
            case CUP  -> new Quantity(q.amount() * 240, Unit.ML);
            default -> q;
        };
    }
}
