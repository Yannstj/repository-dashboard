package com.coloredsekai.dashboard.infrastructure.in.web.travel;

import com.coloredsekai.dashboard.domain.travel.Trip;
import com.coloredsekai.dashboard.infrastructure.in.web.shared.CreatedResponse;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.TripUseCase;
import com.coloredsekai.dashboard.domain.travel.TripTag;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/trips")
@Tag(name = "Trips")
public class TripController {

    private final TripUseCase trips;

    public TripController(TripUseCase trips) {
        this.trips = trips;
    }

    @GetMapping
    @Operation(summary = "List trips", description = "Sorted by start date then title")
    @ApiResponse(responseCode = "200", description = "Trips")
    public List<TripResponse> list() {
        return trips.list().stream().map(TripResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a trip")
    @ApiResponse(responseCode = "201", description = "Trip created")
    @ApiResponse(responseCode = "400", description = "Invalid title, image, dates or tag")
    public CreatedResponse create(@Valid @RequestBody TripRequest request) {
        return new CreatedResponse(trips.create(
                request.title(),
                request.imageUrl(),
                request.startDate(),
                request.endDate(),
                TripTag.fromValue(request.tag())));
    }

    @PutMapping("/{tripId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update a trip", description = "Replaces all its fields")
    @ApiResponse(responseCode = "204", description = "Trip updated")
    @ApiResponse(responseCode = "400", description = "Invalid ID, title, image, dates or tag")
    @ApiResponse(responseCode = "404", description = "Trip not found")
    public void update(@PathVariable UUID tripId, @Valid @RequestBody TripRequest request) {
        trips.update(
                tripId,
                request.title(),
                request.imageUrl(),
                request.startDate(),
                request.endDate(),
                TripTag.fromValue(request.tag()));
    }

    @DeleteMapping("/{tripId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a trip")
    @ApiResponse(responseCode = "204", description = "Trip deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID")
    @ApiResponse(responseCode = "404", description = "Trip not found")
    public void delete(@PathVariable UUID tripId) {
        trips.delete(tripId);
    }
}
