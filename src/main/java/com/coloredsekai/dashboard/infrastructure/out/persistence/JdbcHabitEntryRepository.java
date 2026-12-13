package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.HabitEntryRepository;
import com.coloredsekai.dashboard.domain.HabitEntry;
import com.coloredsekai.dashboard.domain.HabitId;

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

    @Override
    public List<HabitEntry> findAllDone() {
        return jdbc.sql("SELECT habit_id, entry_date, done FROM habit_entries WHERE done")
                .query((rs, rowNum) -> toEntry(rs))
                .list();
    }

    @Override
    public List<HabitEntry> findByMonth(YearMonth month) {
        return jdbc.sql("""
                SELECT habit_id, entry_date, done
                FROM habit_entries
                WHERE entry_date BETWEEN :from AND :to
                ORDER BY entry_date, habit_id
                """)
                .param("from", month.atDay(1))
                .param("to", month.atEndOfMonth())
                .query((rs, rowNum) -> toEntry(rs))
                .list();
    }

    private static HabitEntry toEntry(ResultSet rs) throws SQLException {
        return new HabitEntry(
                new HabitId(rs.getObject("habit_id", UUID.class)),
                rs.getObject("entry_date", LocalDate.class),
                rs.getBoolean("done"));
    }
}
