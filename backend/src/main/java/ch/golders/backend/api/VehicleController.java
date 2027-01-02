package ch.golders.backend.api;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleRepository;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

import ch.golders.backend.application.VehicleService;
import java.util.NoSuchElementException;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;

@Tag(name = "Vehicles", description = "Manage company vehicles.")
@RestController
@RequestMapping("/vehicles")
public class VehicleController {

    private final VehicleRepository vehicleRepository;

    private final VehicleService vehicleService;

    public VehicleController(VehicleRepository vehicleRepository, VehicleService vehicleService) {
        this.vehicleRepository = vehicleRepository;
        this.vehicleService = vehicleService;
    }

    @Operation(summary = "Deactivate an available vehicle without open reservations")
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<String> deactivateVehicle(@PathVariable String id, @RequestParam String employeeId) {
        try {
            vehicleService.deactivate(id, employeeId);
            return ResponseEntity.noContent().build();
        } catch (SecurityException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(exception.getMessage());
        } catch (NoSuchElementException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
        } catch (IllegalStateException exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
        }
    }

    @Operation(summary = "Get all vehicles", description = "Retrieves a list of all vehicles in the system.")
    @GetMapping
    public List<Vehicle> getVehicles() {
        return vehicleRepository.findAll();
    }

    @Operation(summary = "Create a new vehicle", description = "Creates a new vehicle by providing the vehicle details.")
    @PostMapping
    public ResponseEntity<String> createVehicle(@RequestBody VehicleRequest request) {
        Vehicle vehicle = new Vehicle(
                UUID.randomUUID().toString(),
                request.make(),
                request.model(),
                request.seats(),
                request.doors(),
                request.transmission(),
                request.licensePlate(),
                request.payloadCapacity(),
                request.cargoVolume(),
                request.fuelType());
        vehicleRepository.save(vehicle);
        return ResponseEntity.status(HttpStatus.CREATED).body("Vehicle created successfully");
    }

    @Operation(summary = "Delete a vehicle", description = "Deletes a vehicle by its unique identifier.")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteVehicle(@PathVariable String id) {
        Vehicle vehicle = vehicleRepository.findById(id);
        if (vehicle == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Vehicle not found");
        }
        vehicleRepository.delete(id);
        return ResponseEntity.ok("Vehicle deleted successfully");
    }

    @Operation(summary = "Update a vehicle", description = "Updates a vehicle's details by its unique identifier.")
    @PutMapping("/{id}")
    public ResponseEntity<String> updateVehicle(@PathVariable String id, @RequestBody VehicleRequest request) {

        Vehicle vehicle = new Vehicle(
                id,
                request.make(),
                request.model(),
                request.seats(),
                request.doors(),
                request.transmission(),
                request.licensePlate(),
                request.payloadCapacity(),
                request.cargoVolume(),
                request.fuelType());
        if (!vehicleRepository.update(vehicle)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Vehicle not found");
        }
        return ResponseEntity.ok("Vehicle updated successfully");
    }

}
