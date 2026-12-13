package com.coloredsekai.dashboard.application.service.travel;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.coloredsekai.dashboard.application.exception.ResourceNotFoundException;
import com.coloredsekai.dashboard.application.port.in.TripUseCase;
import com.coloredsekai.dashboard.application.port.out.TripRepository;
import com.coloredsekai.dashboard.domain.travel.Trip;
import com.coloredsekai.dashboard.domain.travel.TripTag;

public class TripService implements TripUseCase {

    private final TripRepository tripRepository;

    public TripService(TripRepository tripRepository) {
        this.tripRepository = tripRepository;
    }

    @Override
    public List<Trip> list() {
        return tripRepository.findAll();
    }

    @Override
    public UUID create(String title, String imageUrl, LocalDate startDate, LocalDate endDate, TripTag tag) {
        Trip trip = new Trip(UUID.randomUUID(), title, imageUrl, startDate, endDate, tag);
        tripRepository.save(trip);
        return trip.id();
    }

    @Override
    public void update(
            UUID id, String title, String imageUrl, LocalDate startDate, LocalDate endDate, TripTag tag) {
        find(id);
        tripRepository.save(new Trip(id, title, imageUrl, startDate, endDate, tag));
    }

    @Override
    public void delete(UUID id) {
        find(id);
        tripRepository.delete(id);
    }

    private Trip find(UUID id) {
        return tripRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Trip", id));
    }
}
