package com.coloredsekai.dashboard.domain.habit;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public final class Habit {
    private final HabitId id;
    private HabitName name;
    private int position;
    private final HabitCategory category;
    private final Instant createdAt;
    private Instant archivedAt;

    private Habit(
            HabitId id, HabitName name, int position, HabitCategory category, Instant createdAt, Instant archivedAt) {
        this.id = id;
        this.name = name;
        this.position = position;
        this.category = category;
        this.createdAt = createdAt;
        this.archivedAt = archivedAt;
    }

    public static Habit create(HabitName name, int position, HabitCategory category, Instant createdAt) {
        Objects.requireNonNull(name, "Habit name must not be null");
        Objects.requireNonNull(category, "Habit category must not be null");
        Objects.requireNonNull(createdAt, "Creation date must not be null");
        return new Habit(HabitId.generate(), name, position, category, createdAt, null);
    }

    // Rebuilds an existing habit (read from the database): keeps its id, unlike create
    public static Habit restore(
            HabitId id, HabitName name, int position, HabitCategory category, Instant createdAt, Instant archivedAt) {
        return new Habit(id, name, position, category, createdAt, archivedAt);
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

    public Instant createdAt() {
        return createdAt;
    }

    public boolean isArchived() {
        return archivedAt != null;
    }

    public Optional<Instant> archivedAt() {
        return Optional.ofNullable(archivedAt);
    }
}
