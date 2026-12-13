package com.coloredsekai.dashboard.domain;

import java.util.Locale;

public enum WatchStatus {
    // WATCHLIST : à voir un jour ; UP_NEXT : prochain à regarder ; WATCHING : en cours ; WATCHED : vu (il a alors sa critique)
    WATCHLIST,
    UP_NEXT,
    WATCHING,
    WATCHED;

    // Forme utilisée par l'API et la base : "watchlist", "up_next", "watching", "watched"
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static WatchStatus fromValue(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown watch status: " + value);
        }
    }
}
