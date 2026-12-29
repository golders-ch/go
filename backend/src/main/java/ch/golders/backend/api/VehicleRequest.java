package ch.golders.backend.api;

import ch.golders.backend.domain.FuelType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request body for creating or updating a vehicle.")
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