package com.coloredsekai.dashboard.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.coloredsekai.dashboard.application.port.in.CreateHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.ListActiveHabitsUseCase;
import com.coloredsekai.dashboard.application.port.in.SetHabitEntryUseCase;
import com.coloredsekai.dashboard.application.port.out.HabitEntryRepository;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.application.service.CreateHabitService;
import com.coloredsekai.dashboard.application.service.ListActiveHabitsService;
import com.coloredsekai.dashboard.application.service.SetHabitEntryService;

// Les services n'ont pas d'annotation Spring : c'est ici qu'on les branche à leurs ports
@Configuration
class UseCaseConfig {

    @Bean
    CreateHabitUseCase createHabitUseCase(HabitRepository habitRepository) {
        return new CreateHabitService(habitRepository);
    }

    @Bean
    ListActiveHabitsUseCase listActiveHabitsUseCase(HabitRepository habitRepository) {
        return new ListActiveHabitsService(habitRepository);
    }

    @Bean
    SetHabitEntryUseCase setHabitEntryUseCase(
            HabitRepository habitRepository, HabitEntryRepository habitEntryRepository) {
        return new SetHabitEntryService(habitRepository, habitEntryRepository);
    }
}
