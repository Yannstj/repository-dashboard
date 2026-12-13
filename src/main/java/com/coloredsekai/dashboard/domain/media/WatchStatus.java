package com.coloredsekai.dashboard.domain.media;

import java.util.Locale;

public enum WatchStatus {
    // WATCHLIST: to watch someday; UP_NEXT: next to watch; WATCHING: in progress; WATCHED: watched (it then has its review)
    WATCHLIST,
    UP_NEXT,
    WATCHING,
    WATCHED;

    // Form used by the API and the database: "watchlist", "up_next", "watching", "watched"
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
