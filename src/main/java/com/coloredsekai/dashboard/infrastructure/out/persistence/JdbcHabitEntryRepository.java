package com.coloredsekai.dashboard.infrastructure.out.persistence;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.HabitEntryRepository;
import com.coloredsekai.dashboard.domain.HabitEntry;

@Repository
class JdbcHabitEntryRepository implements HabitEntryRepository {

    private final JdbcClient jdbc;

    JdbcHabitEntryRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(HabitEntry entry) {
        jdbc.sql("""
                INSERT INTO habit_entries (habit_id, entry_date, done)
                VALUES (:habitId, :entryDate, :done)
                ON CONFLICT (habit_id, entry_date) DO UPDATE SET done = EXCLUDED.done
                """)
                .param("habitId", entry.habitId().value())
                .param("entryDate", entry.date())
                .param("done", entry.done())
                .update();
    }
}
