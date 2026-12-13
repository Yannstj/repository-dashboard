package com.coloredsekai.dashboard.application.service.food;

import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.MealIdeaUseCase;
import com.coloredsekai.dashboard.application.port.out.MealIdeaRepository;
import com.coloredsekai.dashboard.domain.food.MealIdea;
import com.coloredsekai.dashboard.domain.food.MealType;

public class MealIdeaService implements MealIdeaUseCase {

    private final MealIdeaRepository mealIdeaRepository;

    public MealIdeaService(MealIdeaRepository mealIdeaRepository) {
        this.mealIdeaRepository = mealIdeaRepository;
    }

    @Override
    public List<MealIdea> list() {
        return mealIdeaRepository.findAll();
    }

    @Override
    public UUID create(MealType type, String name) {
        MealIdea mealIdea = new MealIdea(UUID.randomUUID(), type, name, mealIdeaRepository.nextPosition());
        mealIdeaRepository.save(mealIdea);
        return mealIdea.id();
    }

    @Override
    public void update(UUID id, String name) {
        MealIdea existing = find(id);
        mealIdeaRepository.save(new MealIdea(id, existing.type(), name, existing.position()));
    }

    @Override
    public void delete(UUID id) {
        find(id);
        mealIdeaRepository.delete(id);
    }

    private MealIdea find(UUID id) {
        return mealIdeaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Meal idea", id));
    }
}
