package com.coloredsekai.dashboard.infra.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.coloredsekai.dashboard.application.port.in.CreateHabitUseCase;
import com.coloredsekai.dashboard.application.port.out.HabitRepository;
import com.coloredsekai.dashboard.application.service.CreateHabitService;

// Les services n'ont pas d'annotation Spring : c'est ici qu'on les branche à leurs ports
@Configuration
class UseCaseConfig {

    @Bean
    CreateHabitUseCase createHabitUseCase(HabitRepository habitRepository) {
        return new CreateHabitService(habitRepository);
    }
}
