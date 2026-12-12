package com.coloredsekai.dashboard.domain;

import java.time.LocalDate;
import java.util.Objects;

// Le check-in d'un jour : textes libres, jamais null (un champ vide est une chaîne vide)
public record DailyCheckIn(
        LocalDate date,
        String gratitude,
        String affirmation,
        String breakfast,
        String lunch,
        String dinner,
        String snacks) {

    public static final int MAX_FIELD_LENGTH = 2000;

    public DailyCheckIn {
        Objects.requireNonNull(date, "Check-in date must not be null");
        gratitude = checked("Gratitude", gratitude);
        affirmation = checked("Affirmation", affirmation);
        breakfast = checked("Breakfast", breakfast);
        lunch = checked("Lunch", lunch);
        dinner = checked("Dinner", dinner);
        snacks = checked("Snacks", snacks);
    }

    public static DailyCheckIn empty(LocalDate date) {
        return new DailyCheckIn(date, "", "", "", "", "", "");
    }

    private static String checked(String fieldName, String value) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.length() > MAX_FIELD_LENGTH) {
            throw new IllegalArgumentException(fieldName + " must not exceed " + MAX_FIELD_LENGTH + " characters");
        }
        return value;
    }
}
