package com.coloredsekai.dashboard.infrastructure.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.coloredsekai.dashboard.application.port.in.ArchiveHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.BookUseCase;
import com.coloredsekai.dashboard.application.port.in.BucketListUseCase;
import com.coloredsekai.dashboard.application.port.in.CalendarEventUseCase;
import com.coloredsekai.dashboard.application.port.in.CreateHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.DeleteHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.GetDailyCheckInUseCase;
import com.coloredsekai.dashboard.application.port.in.GoalUseCase;
import com.coloredsekai.dashboard.application.port.in.GroceryUseCase;
import com.coloredsekai.dashboard.application.port.in.JournalUseCase;
import com.coloredsekai.dashboard.application.port.in.ListActiveHabitsUseCase;
import com.coloredsekai.dashboard.application.port.in.ListMonthEntriesUseCase;
import com.coloredsekai.dashboard.application.port.in.MasterTodoUseCase;
import com.coloredsekai.dashboard.application.port.in.MealPlanUseCase;
import com.coloredsekai.dashboard.application.port.in.MediaUseCase;
import com.coloredsekai.dashboard.application.port.in.NoteToSelfUseCase;
import com.coloredsekai.dashboard.application.port.in.PackingListUseCase;
import com.coloredsekai.dashboard.application.port.in.PlannerUseCase;
import com.coloredsekai.dashboard.application.port.in.PriorityHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.ReadingListUseCase;
import com.coloredsekai.dashboard.application.port.in.RecipeUseCase;
import com.coloredsekai.dashboard.application.port.in.RenameHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.SaveDailyCheckInUseCase;
import com.coloredsekai.dashboard.application.port.in.SetHabitEntryUseCase;
import com.coloredsekai.dashboard.application.port.in.StatsUseCase;
import com.coloredsekai.dashboard.application.port.in.TripUseCase;
import com.coloredsekai.dashboard.application.port.in.VisionBoardUseCase;
import com.coloredsekai.dashboard.application.port.in.WorkoutRoutineUseCase;
import com.coloredsekai.dashboard.application.port.out.BookRepository;
import com.coloredsekai.dashboard.application.port.out.BucketListItemRepository;
import com.coloredsekai.dashboard.application.port.out.CalendarEventRepository;
import com.coloredsekai.dashboard.application.port.out.DailyCheckInRepository;
import com.coloredsekai.dashboard.application.port.out.GoalRepository;
import com.coloredsekai.dashboard.application.port.out.GroceryItemRepository;
import com.coloredsekai.dashboard.application.port.out.HabitEntryRepository;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.application.port.out.JournalEntryRepository;
import com.coloredsekai.dashboard.application.port.out.MasterTodoRepository;
import com.coloredsekai.dashboard.application.port.out.MealIdeaRepository;
import com.coloredsekai.dashboard.application.port.out.MediaRepository;
import com.coloredsekai.dashboard.application.port.out.NoteToSelfRepository;
import com.coloredsekai.dashboard.application.port.out.PackingItemRepository;
import com.coloredsekai.dashboard.application.port.out.PlannerHighlightRepository;
import com.coloredsekai.dashboard.application.port.out.PlannerTaskRepository;
import com.coloredsekai.dashboard.application.port.out.PriorityHabitRepository;
import com.coloredsekai.dashboard.application.port.out.ReadingListItemRepository;
import com.coloredsekai.dashboard.application.port.out.RecipeRepository;
import com.coloredsekai.dashboard.application.port.out.TripRepository;
import com.coloredsekai.dashboard.application.port.out.VisionBoardImageRepository;
import com.coloredsekai.dashboard.application.port.out.WorkoutDayRepository;
import com.coloredsekai.dashboard.application.service.ArchiveHabitService;
import com.coloredsekai.dashboard.application.service.BookService;
import com.coloredsekai.dashboard.application.service.BucketListService;
import com.coloredsekai.dashboard.application.service.CalendarEventService;
import com.coloredsekai.dashboard.application.service.CreateHabitService;
import com.coloredsekai.dashboard.application.service.DeleteHabitService;
import com.coloredsekai.dashboard.application.service.GetDailyCheckInService;
import com.coloredsekai.dashboard.application.service.GoalService;
import com.coloredsekai.dashboard.application.service.GroceryService;
import com.coloredsekai.dashboard.application.service.JournalService;
import com.coloredsekai.dashboard.application.service.ListActiveHabitsService;
import com.coloredsekai.dashboard.application.service.ListMonthEntriesService;
import com.coloredsekai.dashboard.application.service.MasterTodoService;
import com.coloredsekai.dashboard.application.service.MealPlanService;
import com.coloredsekai.dashboard.application.service.MediaService;
import com.coloredsekai.dashboard.application.service.NoteToSelfService;
import com.coloredsekai.dashboard.application.service.PackingListService;
import com.coloredsekai.dashboard.application.service.PlannerService;
import com.coloredsekai.dashboard.application.service.PriorityHabitService;
import com.coloredsekai.dashboard.application.service.ReadingListService;
import com.coloredsekai.dashboard.application.service.RecipeService;
import com.coloredsekai.dashboard.application.service.RenameHabitService;
import com.coloredsekai.dashboard.application.service.SaveDailyCheckInService;
import com.coloredsekai.dashboard.application.service.SetHabitEntryService;
import com.coloredsekai.dashboard.application.service.StatsService;
import com.coloredsekai.dashboard.application.service.TripService;
import com.coloredsekai.dashboard.application.service.VisionBoardService;
import com.coloredsekai.dashboard.application.service.WorkoutRoutineService;

// Services have no Spring annotation: they are wired to their ports here
@Configuration
class UseCaseConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    CreateHabitUseCase createHabitUseCase(HabitRepository habitRepository, Clock clock) {
        return new CreateHabitService(habitRepository, clock);
    }

    @Bean
    ListActiveHabitsUseCase listActiveHabitsUseCase(HabitRepository habitRepository) {
        return new ListActiveHabitsService(habitRepository);
    }

    @Bean
    RenameHabitUseCase renameHabitUseCase(HabitRepository habitRepository) {
        return new RenameHabitService(habitRepository);
    }

    @Bean
    ArchiveHabitUseCase archiveHabitUseCase(HabitRepository habitRepository, Clock clock) {
        return new ArchiveHabitService(habitRepository, clock);
    }

    @Bean
    DeleteHabitUseCase deleteHabitUseCase(HabitRepository habitRepository) {
        return new DeleteHabitService(habitRepository);
    }

    @Bean
    ListMonthEntriesUseCase listMonthEntriesUseCase(HabitEntryRepository habitEntryRepository) {
        return new ListMonthEntriesService(habitEntryRepository);
    }

    @Bean
    SetHabitEntryUseCase setHabitEntryUseCase(
            HabitRepository habitRepository, HabitEntryRepository habitEntryRepository) {
        return new SetHabitEntryService(habitRepository, habitEntryRepository);
    }

    @Bean
    GetDailyCheckInUseCase getDailyCheckInUseCase(DailyCheckInRepository dailyCheckInRepository) {
        return new GetDailyCheckInService(dailyCheckInRepository);
    }

    @Bean
    SaveDailyCheckInUseCase saveDailyCheckInUseCase(DailyCheckInRepository dailyCheckInRepository) {
        return new SaveDailyCheckInService(dailyCheckInRepository);
    }

    @Bean
    CalendarEventUseCase calendarEventUseCase(CalendarEventRepository calendarEventRepository) {
        return new CalendarEventService(calendarEventRepository);
    }

    @Bean
    MasterTodoUseCase masterTodoUseCase(MasterTodoRepository masterTodoRepository) {
        return new MasterTodoService(masterTodoRepository);
    }

    @Bean
    PlannerUseCase plannerUseCase(
            PlannerTaskRepository plannerTaskRepository,
            PlannerHighlightRepository plannerHighlightRepository,
            Clock clock) {
        return new PlannerService(plannerTaskRepository, plannerHighlightRepository, clock);
    }

    @Bean
    JournalUseCase journalUseCase(JournalEntryRepository journalEntryRepository, Clock clock) {
        return new JournalService(journalEntryRepository, clock);
    }

    @Bean
    PriorityHabitUseCase priorityHabitUseCase(PriorityHabitRepository priorityHabitRepository) {
        return new PriorityHabitService(priorityHabitRepository);
    }

    @Bean
    NoteToSelfUseCase noteToSelfUseCase(NoteToSelfRepository noteToSelfRepository) {
        return new NoteToSelfService(noteToSelfRepository);
    }

    @Bean
    GoalUseCase goalUseCase(GoalRepository goalRepository) {
        return new GoalService(goalRepository);
    }

    @Bean
    VisionBoardUseCase visionBoardUseCase(VisionBoardImageRepository visionBoardImageRepository) {
        return new VisionBoardService(visionBoardImageRepository);
    }

    @Bean
    WorkoutRoutineUseCase workoutRoutineUseCase(WorkoutDayRepository workoutDayRepository) {
        return new WorkoutRoutineService(workoutDayRepository);
    }

    @Bean
    MealPlanUseCase mealPlanUseCase(MealIdeaRepository mealIdeaRepository) {
        return new MealPlanService(mealIdeaRepository);
    }

    @Bean
    GroceryUseCase groceryUseCase(GroceryItemRepository groceryItemRepository) {
        return new GroceryService(groceryItemRepository);
    }

    @Bean
    RecipeUseCase recipeUseCase(RecipeRepository recipeRepository) {
        return new RecipeService(recipeRepository);
    }

    @Bean
    BookUseCase bookUseCase(BookRepository bookRepository) {
        return new BookService(bookRepository);
    }

    @Bean
    ReadingListUseCase readingListUseCase(ReadingListItemRepository readingListItemRepository) {
        return new ReadingListService(readingListItemRepository);
    }

    @Bean
    MediaUseCase mediaUseCase(MediaRepository mediaRepository) {
        return new MediaService(mediaRepository);
    }

    @Bean
    StatsUseCase statsUseCase(
            HabitRepository habitRepository,
            HabitEntryRepository habitEntryRepository,
            BookRepository bookRepository,
            MediaRepository mediaRepository,
            PlannerTaskRepository plannerTaskRepository,
            Clock clock) {
        return new StatsService(
                habitRepository, habitEntryRepository, bookRepository, mediaRepository, plannerTaskRepository, clock);
    }

    @Bean
    TripUseCase tripUseCase(TripRepository tripRepository) {
        return new TripService(tripRepository);
    }

    @Bean
    BucketListUseCase bucketListUseCase(BucketListItemRepository bucketListItemRepository) {
        return new BucketListService(bucketListItemRepository);
    }

    @Bean
    PackingListUseCase packingListUseCase(PackingItemRepository packingItemRepository) {
        return new PackingListService(packingItemRepository);
    }
}
