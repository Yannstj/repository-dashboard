package com.coloredsekai.dashboard.infrastructure.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.coloredsekai.dashboard.application.port.in.ArchiveHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.CreateHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.DeleteHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.GetDailyCheckInUseCase;
import com.coloredsekai.dashboard.application.port.in.ListActiveHabitsUseCase;
import com.coloredsekai.dashboard.application.port.in.ListMonthEntriesUseCase;
import com.coloredsekai.dashboard.application.port.in.RenameHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.SaveDailyCheckInUseCase;
import com.coloredsekai.dashboard.application.port.in.SetHabitEntryUseCase;
import com.coloredsekai.dashboard.application.port.out.DailyCheckInRepository;
import com.coloredsekai.dashboard.application.port.out.HabitEntryRepository;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.application.service.ArchiveHabitService;
import com.coloredsekai.dashboard.application.service.CreateHabitService;
import com.coloredsekai.dashboard.application.service.DeleteHabitService;
import com.coloredsekai.dashboard.application.service.GetDailyCheckInService;
import com.coloredsekai.dashboard.application.service.ListActiveHabitsService;
import com.coloredsekai.dashboard.application.service.ListMonthEntriesService;
import com.coloredsekai.dashboard.application.service.RenameHabitService;
import com.coloredsekai.dashboard.application.service.SaveDailyCheckInService;
import com.coloredsekai.dashboard.application.service.SetHabitEntryService;

// Les services n'ont pas d'annotation Spring : c'est ici qu'on les branche à leurs ports
@Configuration
class UseCaseConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    CreateHabitUseCase createHabitUseCase(HabitRepository habitRepository) {
        return new CreateHabitService(habitRepository);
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
}
