package com.coloredsekai.dashboard.infrastructure.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.coloredsekai.dashboard.application.port.in.BookUseCase;
import com.coloredsekai.dashboard.application.port.in.BucketListItemUseCase;
import com.coloredsekai.dashboard.application.port.in.CalendarEventUseCase;
import com.coloredsekai.dashboard.application.port.in.CalendarPeriodUseCase;
import com.coloredsekai.dashboard.application.port.in.DailyCheckInUseCase;
import com.coloredsekai.dashboard.application.port.in.GoalUseCase;
import com.coloredsekai.dashboard.application.port.in.GroceryItemUseCase;
import com.coloredsekai.dashboard.application.port.in.HabitEntryUseCase;
import com.coloredsekai.dashboard.application.port.in.HabitUseCase;
import com.coloredsekai.dashboard.application.port.in.JournalEntryUseCase;
import com.coloredsekai.dashboard.application.port.in.MasterTodoUseCase;
import com.coloredsekai.dashboard.application.port.in.MealIdeaUseCase;
import com.coloredsekai.dashboard.application.port.in.MediaUseCase;
import com.coloredsekai.dashboard.application.port.in.NoteToSelfUseCase;
import com.coloredsekai.dashboard.application.port.in.PackingItemUseCase;
import com.coloredsekai.dashboard.application.port.in.PlannerHighlightUseCase;
import com.coloredsekai.dashboard.application.port.in.PlannerTaskUseCase;
import com.coloredsekai.dashboard.application.port.in.PlannerWeekUseCase;
import com.coloredsekai.dashboard.application.port.in.PriorityHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.ReadingListItemUseCase;
import com.coloredsekai.dashboard.application.port.in.RecipeUseCase;
import com.coloredsekai.dashboard.application.port.in.StatsUseCase;
import com.coloredsekai.dashboard.application.port.in.TripUseCase;
import com.coloredsekai.dashboard.application.port.in.UserImageUseCase;
import com.coloredsekai.dashboard.application.port.in.VisionBoardImageUseCase;
import com.coloredsekai.dashboard.application.port.in.WorkoutDayUseCase;
import com.coloredsekai.dashboard.application.port.out.BookRepository;
import com.coloredsekai.dashboard.application.port.out.BucketListItemRepository;
import com.coloredsekai.dashboard.application.port.out.CalendarEventRepository;
import com.coloredsekai.dashboard.application.port.out.CalendarPeriodRepository;
import com.coloredsekai.dashboard.application.port.out.DailyCheckInRepository;
import com.coloredsekai.dashboard.application.port.out.GoalRepository;
import com.coloredsekai.dashboard.application.port.out.GroceryItemRepository;
import com.coloredsekai.dashboard.application.port.out.HabitEntryRepository;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.application.port.out.ImageStorage;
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
import com.coloredsekai.dashboard.application.port.out.UserImageRepository;
import com.coloredsekai.dashboard.application.port.out.VisionBoardImageRepository;
import com.coloredsekai.dashboard.application.port.out.WorkoutDayRepository;
import com.coloredsekai.dashboard.application.service.food.GroceryItemService;
import com.coloredsekai.dashboard.application.service.food.MealIdeaService;
import com.coloredsekai.dashboard.application.service.food.RecipeService;
import com.coloredsekai.dashboard.application.service.goal.GoalService;
import com.coloredsekai.dashboard.application.service.goal.VisionBoardImageService;
import com.coloredsekai.dashboard.application.service.habit.HabitEntryService;
import com.coloredsekai.dashboard.application.service.habit.HabitService;
import com.coloredsekai.dashboard.application.service.habit.PriorityHabitService;
import com.coloredsekai.dashboard.application.service.image.UserImageService;
import com.coloredsekai.dashboard.application.service.journal.DailyCheckInService;
import com.coloredsekai.dashboard.application.service.journal.JournalEntryService;
import com.coloredsekai.dashboard.application.service.journal.NoteToSelfService;
import com.coloredsekai.dashboard.application.service.media.BookService;
import com.coloredsekai.dashboard.application.service.media.MediaService;
import com.coloredsekai.dashboard.application.service.media.ReadingListItemService;
import com.coloredsekai.dashboard.application.service.planner.CalendarEventService;
import com.coloredsekai.dashboard.application.service.planner.CalendarPeriodService;
import com.coloredsekai.dashboard.application.service.planner.MasterTodoService;
import com.coloredsekai.dashboard.application.service.planner.PlannerHighlightService;
import com.coloredsekai.dashboard.application.service.planner.PlannerTaskService;
import com.coloredsekai.dashboard.application.service.planner.PlannerWeekService;
import com.coloredsekai.dashboard.application.service.stats.StatsService;
import com.coloredsekai.dashboard.application.service.travel.BucketListItemService;
import com.coloredsekai.dashboard.application.service.travel.PackingItemService;
import com.coloredsekai.dashboard.application.service.travel.TripService;
import com.coloredsekai.dashboard.application.service.workout.WorkoutDayService;

// Services have no Spring annotation: they are wired to their ports here
@Configuration
class UseCaseConfig {

    @Bean
    Clock clock(@Value("${app.timezone}") String timezone) {
        return Clock.system(ZoneId.of(timezone));
    }

    @Bean
    HabitUseCase habitUseCase(HabitRepository habitRepository, Clock clock) {
        return new HabitService(habitRepository, clock);
    }

    @Bean
    HabitEntryUseCase habitEntryUseCase(
            HabitRepository habitRepository, HabitEntryRepository habitEntryRepository) {
        return new HabitEntryService(habitRepository, habitEntryRepository);
    }

    @Bean
    PriorityHabitUseCase priorityHabitUseCase(PriorityHabitRepository priorityHabitRepository) {
        return new PriorityHabitService(priorityHabitRepository);
    }

    @Bean
    DailyCheckInUseCase dailyCheckInUseCase(DailyCheckInRepository dailyCheckInRepository) {
        return new DailyCheckInService(dailyCheckInRepository);
    }

    @Bean
    NoteToSelfUseCase noteToSelfUseCase(NoteToSelfRepository noteToSelfRepository) {
        return new NoteToSelfService(noteToSelfRepository);
    }

    @Bean
    JournalEntryUseCase journalEntryUseCase(JournalEntryRepository journalEntryRepository, Clock clock) {
        return new JournalEntryService(journalEntryRepository, clock);
    }

    @Bean
    CalendarEventUseCase calendarEventUseCase(CalendarEventRepository calendarEventRepository) {
        return new CalendarEventService(calendarEventRepository);
    }

    @Bean
    CalendarPeriodUseCase calendarPeriodUseCase(CalendarPeriodRepository calendarPeriodRepository) {
        return new CalendarPeriodService(calendarPeriodRepository);
    }

    @Bean
    MasterTodoUseCase masterTodoUseCase(MasterTodoRepository masterTodoRepository) {
        return new MasterTodoService(masterTodoRepository);
    }

    @Bean
    PlannerTaskUseCase plannerTaskUseCase(PlannerTaskRepository plannerTaskRepository, Clock clock) {
        return new PlannerTaskService(plannerTaskRepository, clock);
    }

    @Bean
    PlannerHighlightUseCase plannerHighlightUseCase(PlannerHighlightRepository plannerHighlightRepository) {
        return new PlannerHighlightService(plannerHighlightRepository);
    }

    @Bean
    PlannerWeekUseCase plannerWeekUseCase(
            PlannerTaskRepository plannerTaskRepository,
            PlannerHighlightRepository plannerHighlightRepository) {
        return new PlannerWeekService(plannerTaskRepository, plannerHighlightRepository);
    }

    @Bean
    GoalUseCase goalUseCase(GoalRepository goalRepository) {
        return new GoalService(goalRepository);
    }

    @Bean
    VisionBoardImageUseCase visionBoardImageUseCase(VisionBoardImageRepository visionBoardImageRepository) {
        return new VisionBoardImageService(visionBoardImageRepository);
    }

    @Bean
    WorkoutDayUseCase workoutDayUseCase(WorkoutDayRepository workoutDayRepository) {
        return new WorkoutDayService(workoutDayRepository);
    }

    @Bean
    MealIdeaUseCase mealIdeaUseCase(MealIdeaRepository mealIdeaRepository) {
        return new MealIdeaService(mealIdeaRepository);
    }

    @Bean
    GroceryItemUseCase groceryItemUseCase(GroceryItemRepository groceryItemRepository) {
        return new GroceryItemService(groceryItemRepository);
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
    ReadingListItemUseCase readingListItemUseCase(ReadingListItemRepository readingListItemRepository) {
        return new ReadingListItemService(readingListItemRepository);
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
    BucketListItemUseCase bucketListItemUseCase(BucketListItemRepository bucketListItemRepository) {
        return new BucketListItemService(bucketListItemRepository);
    }

    @Bean
    PackingItemUseCase packingItemUseCase(PackingItemRepository packingItemRepository) {
        return new PackingItemService(packingItemRepository);
    }

    @Bean
    UserImageUseCase userImageUseCase(
            UserImageRepository userImageRepository, ImageStorage imageStorage, Clock clock) {
        return new UserImageService(userImageRepository, imageStorage, clock);
    }
}
