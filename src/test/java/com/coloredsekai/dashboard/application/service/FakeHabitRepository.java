package com.coloredsekai.dashboard.application.service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.domain.Habit;
import com.coloredsekai.dashboard.domain.HabitId;

class FakeHabitRepository implements HabitRepository {

    private final Map<HabitId, Habit> store = new HashMap<>();

    @Override
    public void save(Habit habit) {
        store.put(habit.id(), habit);
    }

    @Override
    public Optional<Habit> findById(HabitId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Habit> findAllActive() {
        return store.values().stream()
                .filter(habit -> habit.archivedAt().isEmpty())
                .sorted(Comparator.comparingInt(Habit::position))
                .toList();
    }

    @Override
    public boolean existsActiveWithPosition(int position) {
        return findAllActive().stream().anyMatch(habit -> habit.position() == position);
    }
}
