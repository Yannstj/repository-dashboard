package com.coloredsekai.dashboard.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public final class Habit {
    private final HabitId id;
    private HabitName name;
    private int position;
    private Instant archivedAt;

    private Habit(HabitId id, HabitName name, int position, Instant archivedAt) {
        this.id = id;
        this.name = name;
        this.position = position;
        this.archivedAt = archivedAt;
    }

    public static Habit create(HabitName name, int position) {
        Objects.requireNonNull(name, "Habit name must not be null");
        return new Habit(HabitId.generate(), name, position, null);
    }

    // Reconstruit une habitude déjà existante (lue en base) : garde son id, contrairement à create
    public static Habit restore(HabitId id, HabitName name, int position, Instant archivedAt) {
        return new Habit(id, name, position, archivedAt);
    }

    public void rename(HabitName newName) {
        this.name = Objects.requireNonNull(newName, "Habit name must not be null");
    }

    // Idempotent : une habitude déjà archivée garde sa date d'origine (le purge se base dessus)
    public void archive(Instant at) {
        Objects.requireNonNull(at, "Archive date must not be null");
        if (archivedAt == null) {
            archivedAt = at;
        }
    }

    public HabitId id() {
        return id;
    }

    public HabitName name() {
        return name;
    }

    public int position() {
        return position;
    }

    public Optional<Instant> archivedAt() {
        return Optional.ofNullable(archivedAt);
    }
}
