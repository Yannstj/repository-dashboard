package com.coloredsekai.dashboard.application.service.stats;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.stream.IntStream;

import com.coloredsekai.dashboard.application.port.in.StatsUseCase;
import com.coloredsekai.dashboard.application.port.out.BookRepository;
import com.coloredsekai.dashboard.application.port.out.HabitEntryRepository;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.application.port.out.MediaRepository;
import com.coloredsekai.dashboard.application.port.out.PlannerTaskRepository;
import com.coloredsekai.dashboard.domain.media.Book;
import com.coloredsekai.dashboard.domain.habit.Habit;
import com.coloredsekai.dashboard.domain.habit.HabitEntry;
import com.coloredsekai.dashboard.domain.habit.HabitId;
import com.coloredsekai.dashboard.domain.media.Media;
import com.coloredsekai.dashboard.domain.media.MediaKind;
import com.coloredsekai.dashboard.domain.planner.PlannerTask;
import com.coloredsekai.dashboard.domain.stats.Streaks;

public class StatsService implements StatsUseCase {

    private static final int MIN_YEAR = 2000;
    private static final int MAX_YEAR = 2100;
    private static final int PLANNER_WEEKS = 8;

    private final HabitRepository habitRepository;
    private final HabitEntryRepository habitEntryRepository;
    private final BookRepository bookRepository;
    private final MediaRepository mediaRepository;
    private final PlannerTaskRepository plannerTaskRepository;
    private final Clock clock;

    public StatsService(
            HabitRepository habitRepository,
            HabitEntryRepository habitEntryRepository,
            BookRepository bookRepository,
            MediaRepository mediaRepository,
            PlannerTaskRepository plannerTaskRepository,
            Clock clock) {
        this.habitRepository = habitRepository;
        this.habitEntryRepository = habitEntryRepository;
        this.bookRepository = bookRepository;
        this.mediaRepository = mediaRepository;
        this.plannerTaskRepository = plannerTaskRepository;
        this.clock = clock;
    }

    @Override
    public HabitStats habits(int year) {
        requireYear(year);
        LocalDate today = LocalDate.now(clock);
        Map<HabitId, Set<LocalDate>> doneDays = new HashMap<>();
        for (HabitEntry entry : habitEntryRepository.findAllDone()) {
            doneDays.computeIfAbsent(entry.habitId(), id -> new HashSet<>()).add(entry.date());
        }

        int[] monthDone = new int[12];
        int[] monthPossible = new int[12];
        List<HabitRate> habitRates = new ArrayList<>();
        for (Habit habit : habitRepository.findAllActive()) {
            Set<LocalDate> days = doneDays.getOrDefault(habit.id(), Set.of());
            // A habit counts from its creation day (or its oldest tick, if earlier), and never in the future
            LocalDate start = LocalDate.ofInstant(habit.createdAt(), clock.getZone());
            for (LocalDate day : days) {
                start = min(start, day);
            }
            LocalDate first = max(start, LocalDate.of(year, 1, 1));
            LocalDate last = min(today, LocalDate.of(year, 12, 31));
            int done = 0;
            int possible = 0;
            for (Month month : Month.values()) {
                int index = month.ordinal();
                LocalDate from = max(first, LocalDate.of(year, month, 1));
                LocalDate to = min(last, LocalDate.of(year, month, 1).with(TemporalAdjusters.lastDayOfMonth()));
                int monthPossibleDays = from.isAfter(to) ? 0 : (int) ChronoUnit.DAYS.between(from, to) + 1;
                int monthDoneDays = (int) days.stream().filter(day -> !day.isBefore(from) && !day.isAfter(to)).count();
                monthPossible[index] += monthPossibleDays;
                monthDone[index] += monthDoneDays;
                possible += monthPossibleDays;
                done += monthDoneDays;
            }
            habitRates.add(new HabitRate(
                    habit.id().value(),
                    habit.name().value(),
                    done,
                    possible,
                    rate(done, possible),
                    Streaks.current(days, today),
                    Streaks.best(days)));
        }

        List<MonthRate> monthlyRates = IntStream.range(0, 12)
                .mapToObj(index -> new MonthRate(
                        index + 1, monthDone[index], monthPossible[index], rate(monthDone[index], monthPossible[index])))
                .toList();
        return new HabitStats(year, monthlyRates, habitRates);
    }

    @Override
    public BookStats books(int year) {
        requireYear(year);
        List<Book> books = bookRepository.findFinishedBetween(LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
        return new BookStats(
                year,
                books.size(),
                averageRating(books.stream().map(Book::rating).toList(), 1),
                perMonth(books.stream().map(Book::finishedOn).toList()));
    }

    @Override
    public MediaStats media(int year) {
        requireYear(year);
        List<Media> watched = mediaRepository.findWatchedBetween(LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
        return new MediaStats(
                year,
                (int) watched.stream().filter(media -> media.kind() == MediaKind.MOVIE).count(),
                (int) watched.stream().filter(media -> media.kind() == MediaKind.TV).count(),
                // Stored in half stars: divide by 2 to get stars
                averageRating(watched.stream().map(Media::rating).toList(), 2),
                perMonth(watched.stream().map(Media::watchedOn).toList()));
    }

    @Override
    public List<WeekStats> planner() {
        LocalDate currentWeek = LocalDate.now(clock).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate firstWeek = currentWeek.minusWeeks(PLANNER_WEEKS - 1);
        List<PlannerTask> tasks = plannerTaskRepository.findByWeeks(firstWeek, currentWeek);
        return IntStream.range(0, PLANNER_WEEKS)
                .mapToObj(index -> {
                    LocalDate weekStart = firstWeek.plusWeeks(index);
                    List<PlannerTask> weekTasks = tasks.stream()
                            .filter(task -> task.weekStart().equals(weekStart))
                            .toList();
                    return new WeekStats(weekStart, weekTasks.size(), (int) weekTasks.stream().filter(PlannerTask::done).count());
                })
                .toList();
    }

    private static void requireYear(int year) {
        if (year < MIN_YEAR || year > MAX_YEAR) {
            throw new IllegalArgumentException("Year must be between " + MIN_YEAR + " and " + MAX_YEAR);
        }
    }

    private static int rate(int done, int possible) {
        return possible == 0 ? 0 : (int) Math.round(100.0 * done / possible);
    }

    // Ignores unrated titles (0); one decimal; null when none is rated
    private static Double averageRating(List<Integer> ratings, int divisor) {
        OptionalDouble average = ratings.stream().filter(rating -> rating > 0).mapToInt(Integer::intValue).average();
        return average.isPresent() ? Math.round(average.getAsDouble() / divisor * 10) / 10.0 : null;
    }

    // Twelve counters, January first
    private static List<Integer> perMonth(List<LocalDate> days) {
        return IntStream.rangeClosed(1, 12)
                .mapToObj(month -> (int) days.stream().filter(day -> day.getMonthValue() == month).count())
                .toList();
    }

    private static LocalDate max(LocalDate a, LocalDate b) {
        return a.isAfter(b) ? a : b;
    }

    private static LocalDate min(LocalDate a, LocalDate b) {
        return a.isBefore(b) ? a : b;
    }
}
