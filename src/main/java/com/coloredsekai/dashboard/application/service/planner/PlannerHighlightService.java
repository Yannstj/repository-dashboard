package com.coloredsekai.dashboard.application.service.planner;

import java.time.LocalDate;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.PlannerHighlightUseCase;
import com.coloredsekai.dashboard.application.port.out.PlannerHighlightRepository;
import com.coloredsekai.dashboard.domain.planner.PlannerDay;
import com.coloredsekai.dashboard.domain.planner.PlannerHighlight;
import com.coloredsekai.dashboard.domain.planner.PlannerWeek;

public class PlannerHighlightService implements PlannerHighlightUseCase {

    private final PlannerHighlightRepository highlightRepository;

    public PlannerHighlightService(PlannerHighlightRepository highlightRepository) {
        this.highlightRepository = highlightRepository;
    }

    @Override
    public UUID create(LocalDate weekStart, PlannerDay day, String emoji, String text) {
        PlannerWeek.requireMonday(weekStart);
        int position = highlightRepository.nextPosition(weekStart, day);
        PlannerHighlight highlight = new PlannerHighlight(UUID.randomUUID(), weekStart, day, emoji, text, position);
        highlightRepository.save(highlight);
        return highlight.id();
    }

    @Override
    public void update(UUID id, String emoji, String text) {
        PlannerHighlight existing = find(id);
        highlightRepository.save(
                new PlannerHighlight(id, existing.weekStart(), existing.day(), emoji, text, existing.position()));
    }

    @Override
    public void delete(UUID id) {
        find(id);
        highlightRepository.delete(id);
    }

    private PlannerHighlight find(UUID id) {
        return highlightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Planner highlight", id));
    }
}
