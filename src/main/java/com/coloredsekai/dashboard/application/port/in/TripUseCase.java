package com.coloredsekai.dashboard.application.port.in;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.domain.travel.Trip;
import com.coloredsekai.dashboard.domain.travel.TripTag;

public interface TripUseCase {

    // Sorted by start date then title
    List<Trip> list();

    UUID create(String title, String imageUrl, LocalDate startDate, LocalDate endDate, TripTag tag);

    void update(UUID id, String title, String imageUrl, LocalDate startDate, LocalDate endDate, TripTag tag);

    void delete(UUID id);
}
