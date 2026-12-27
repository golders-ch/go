package ch.golders.backend.api;

import ch.golders.backend.domain.FuelType;

public record VehicleRequest(
                String make,
                String model,
                int seats,
                int doors,
                String transmission,
                String licensePlate,
                double payloadCapacity,
                double cargoVolume,
                FuelType fuelType) {
}