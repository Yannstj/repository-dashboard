package com.coloredsekai.dashboard.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public final class Habit {
    private final HabitId id;
    private HabitName name;
    private int position;
    private final HabitCategory category;
    private Instant archivedAt;

    private Habit(HabitId id, HabitName name, int position, HabitCategory category, Instant archivedAt) {
        this.id = id;
        this.name = name;
        this.position = position;
        this.category = category;
        this.archivedAt = archivedAt;
    }

    public static Habit create(HabitName name, int position, HabitCategory category) {
        Objects.requireNonNull(name, "Habit name must not be null");
        Objects.requireNonNull(category, "Habit category must not be null");
        return new Habit(HabitId.generate(), name, position, category, null);
    }

    // Rebuilds an existing habit (read from the database): keeps its id, unlike create
    public static Habit restore(HabitId id, HabitName name, int position, HabitCategory category, Instant archivedAt) {
        return new Habit(id, name, position, category, archivedAt);
    }

    public void rename(HabitName newName) {
        this.name = Objects.requireNonNull(newName, "Habit name must not be null");
    }

    // Idempotent: an already archived habit keeps its original date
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

    public HabitCategory category() {
        return category;
    }

    public boolean isArchived() {
        return archivedAt != null;
    }

    public Optional<Instant> archivedAt() {
        return Optional.ofNullable(archivedAt);
    }
}
