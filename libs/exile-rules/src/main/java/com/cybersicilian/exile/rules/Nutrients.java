package com.cybersicilian.exile.rules;

/** Eco's four nutrients, per food (0..30 each is the expected range). */
public record Nutrients(double carbs, double protein, double fat, double vitamins) {
    public static final Nutrients ZERO = new Nutrients(0, 0, 0, 0);

    public double total() {
        return carbs + protein + fat + vitamins;
    }

    public Nutrients plus(Nutrients o) {
        return new Nutrients(carbs + o.carbs, protein + o.protein, fat + o.fat, vitamins + o.vitamins);
    }

    public Nutrients times(double k) {
        return new Nutrients(carbs * k, protein * k, fat * k, vitamins * k);
    }

    public double[] asArray() {
        return new double[] {carbs, protein, fat, vitamins};
    }
}
