package com.coloredsekai.dashboard.domain.food;

import java.util.Locale;

public enum GroceryCategory {
    PRODUCE,
    MEAT_SEAFOOD,
    BREAD_BAKERY,
    SNACKS,
    FROZEN_FOODS,
    GRAINS_RICE_PASTA,
    DRINKS,
    SAUCES_DRESSING_CONDIMENTS,
    MISC;

    // Form used by the API and the database: "produce", "meat_seafood"...
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static GroceryCategory fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown grocery category: " + value);
        }
    }
}
