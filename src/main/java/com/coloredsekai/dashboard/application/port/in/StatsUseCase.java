package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface StatsUseCase {

    HabitStats habits(int year);

    BookStats books(int year);

    MediaStats media(int year);

    // The last 8 weeks, oldest first, the current week last
    List<WeekStats> planner();

    // Rate: whole percentage of done over possible days
    record HabitStats(int year, List<MonthRate> monthlyRates, List<HabitRate> habits) {
    }

    record MonthRate(int month, int done, int possible, int rate) {
    }

    record HabitRate(UUID id, String name, int done, int possible, int rate, int currentStreak, int bestStreak) {
    }

    // Average rating is null when no title of the year is rated
    record BookStats(int year, int total, Double averageRating, List<Integer> perMonth) {
    }

    record MediaStats(int year, int movies, int tvShows, Double averageRating, List<Integer> perMonth) {
    }

    record WeekStats(LocalDate weekStart, int total, int done) {
    }
}
