package ch.golders.backend.api;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.UUID;

@RestController
@RequestMapping("/vehicles")
public class VehicleController {

    private final VehicleRepository vehicleRepository;

    public VehicleController(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @GetMapping
    public List<Vehicle> getVehicles() {
        return vehicleRepository.findAll();
    }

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

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteVehicle(@PathVariable String id) {
        Vehicle vehicle = vehicleRepository.findById(id);
        if (vehicle == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Vehicle not found");
        }
        vehicleRepository.delete(id);
        return ResponseEntity.ok("Vehicle deleted successfully");
    }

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
