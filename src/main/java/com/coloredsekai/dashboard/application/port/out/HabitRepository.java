package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;

import com.coloredsekai.dashboard.domain.habit.Habit;
import com.coloredsekai.dashboard.domain.habit.HabitCategory;
import com.coloredsekai.dashboard.domain.habit.HabitId;

public interface HabitRepository {

    // Creates the habit if its id is unknown, updates it otherwise (upsert)
    void save(Habit habit);

    Optional<Habit> findById(HabitId id);

    // Deletes the habit and, by cascade, all its entries
    void delete(HabitId id);

    // Non-archived habits of a category, sorted by ascending position
    List<Habit> findAllActive(HabitCategory category);

    // Non-archived habits of every category
    List<Habit> findAllActive();

    // Position is unique per category among active habits
    boolean existsActiveWithPosition(int position, HabitCategory category);
}
