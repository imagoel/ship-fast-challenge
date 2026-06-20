package com.shipfast.service;

import com.shipfast.domain.DeliveryTrip;
import com.shipfast.domain.TripStatus;
import com.shipfast.domain.Vehicle;
import com.shipfast.dto.CreateTripRequest;
import com.shipfast.exception.InsufficientCapacityException;
import com.shipfast.exception.ResourceNotFoundException;
import com.shipfast.repository.DeliveryTripRepository;
import com.shipfast.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeliveryTripService {

    private final DeliveryTripRepository tripRepository;
    private final VehicleRepository vehicleRepository;

    public DeliveryTripService(DeliveryTripRepository tripRepository, VehicleRepository vehicleRepository) {
        this.tripRepository = tripRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional
    public DeliveryTrip createTrip(CreateTripRequest request) {
        validateCreateTripRequest(request);

        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not found with id: " + request.vehicleId()));

        if (request.cargoWeightKg() > vehicle.getMaxCapacityKg()) {
            throw new InsufficientCapacityException(
                    "Cargo weight exceeds vehicle maximum capacity");
        }

        DeliveryTrip trip = new DeliveryTrip();
        trip.setVehicle(vehicle);
        trip.setDestination(request.destination());
        trip.setCargoWeightKg(request.cargoWeightKg());
        trip.setDistanceKm(request.distanceKm());
        trip.setStatus(TripStatus.PENDING);

        return tripRepository.save(trip);
    }

    @Transactional
    public DeliveryTrip completeTrip(Long tripId) {
        if (tripId == null) {
            throw new IllegalArgumentException("Trip id is required");
        }

        DeliveryTrip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Delivery trip not found with id: " + tripId));

        Double fuelEfficiency = trip.getVehicle().getFuelEfficiency();
        if (fuelEfficiency == null || fuelEfficiency <= 0) {
            throw new IllegalStateException("Vehicle fuel efficiency must be greater than zero");
        }

        double fuelConsumption = trip.getDistanceKm() / fuelEfficiency;
        trip.setFuelConsumptionLiters(fuelConsumption);
        trip.setStatus(TripStatus.COMPLETED);

        return tripRepository.save(trip);
    }

    @Transactional(readOnly = true)
    public List<DeliveryTrip> getAllTrips() {
        return tripRepository.findAll();
    }

    private void validateCreateTripRequest(CreateTripRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Trip request is required");
        }
        if (request.vehicleId() == null) {
            throw new IllegalArgumentException("Vehicle id is required");
        }
        if (request.destination() == null || request.destination().isBlank()) {
            throw new IllegalArgumentException("Destination is required");
        }
        if (request.cargoWeightKg() == null || request.cargoWeightKg() <= 0) {
            throw new IllegalArgumentException("Cargo weight must be greater than zero");
        }
        if (request.distanceKm() == null || request.distanceKm() <= 0) {
            throw new IllegalArgumentException("Distance must be greater than zero");
        }
    }
}
