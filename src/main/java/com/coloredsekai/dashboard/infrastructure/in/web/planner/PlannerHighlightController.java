package com.coloredsekai.dashboard.infrastructure.in.web.planner;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.PlannerHighlightUseCase;
import com.coloredsekai.dashboard.domain.planner.PlannerDay;
import com.coloredsekai.dashboard.infrastructure.in.web.shared.CreatedResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/planner/highlights")
@Tag(name = "Planner highlights")
public class PlannerHighlightController {

    private final PlannerHighlightUseCase plannerHighlights;

    public PlannerHighlightController(PlannerHighlightUseCase plannerHighlights) {
        this.plannerHighlights = plannerHighlights;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a highlight at the end of the day")
    @ApiResponse(responseCode = "201", description = "Highlight created")
    @ApiResponse(responseCode = "400", description = "Invalid week, day, emoji or text")
    public CreatedResponse create(@Valid @RequestBody CreatePlannerHighlightRequest request) {
        return new CreatedResponse(plannerHighlights.create(
                request.weekStart(), PlannerDay.fromValue(request.day()), request.emoji(), request.text()));
    }

    @PutMapping("/{highlightId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update a highlight", description = "Replaces the emoji and text")
    @ApiResponse(responseCode = "204", description = "Highlight updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, emoji or text")
    @ApiResponse(responseCode = "404", description = "Highlight not found")
    public void update(@PathVariable UUID highlightId, @Valid @RequestBody PlannerHighlightRequest request) {
        plannerHighlights.update(highlightId, request.emoji(), request.text());
    }

    @DeleteMapping("/{highlightId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a highlight")
    @ApiResponse(responseCode = "204", description = "Highlight deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Highlight not found")
    public void delete(@PathVariable UUID highlightId) {
        plannerHighlights.delete(highlightId);
    }
}
