package com.coloredsekai.dashboard.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.travel.Trip;

public interface TripRepository {

    // Creates the trip if its id is unknown, updates it otherwise (upsert)
    void save(Trip trip);

    Optional<Trip> findById(UUID id);

    // Sorted by start date then title
    List<Trip> findAll();

    void delete(UUID id);
}
