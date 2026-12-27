package ch.golders.backend.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class VehicleTest {

    private Vehicle vehicle0;

    @BeforeEach
    public void setUp() {
        vehicle0 = new Vehicle("1", "Toyota", "Corolla", 5, 4, "Automatic", "ABC123", 500, 300, FuelType.PETROL);
    }

    @DisplayName("Test renting a vehicle")
    @Test
    public void testRentVehicle() {
        vehicle0.rent();
        assertEquals(VehicleStatus.RENTED, vehicle0.getStatus());
    }

    @DisplayName("Test renting a vehicle that is not available")
    @Test
    public void testRentVehicleNotAvailable() {
        vehicle0.rent();
        assertEquals(VehicleStatus.RENTED, vehicle0.getStatus());
        assertThrows(IllegalStateException.class, () -> vehicle0.rent());
        assertEquals(VehicleStatus.RENTED, vehicle0.getStatus());
    }

    @DisplayName("Test returning a rented vehicle")
    @Test
    public void testReturnVehicle() {
        vehicle0.rent();
        vehicle0.returnVehicle();
        assertEquals(VehicleStatus.AVAILABLE, vehicle0.getStatus());
    }

    @DisplayName("Test returning a vehicle that is not rented")
    @Test
    public void testReturnVehicleNotRented() {
        assertThrows(IllegalStateException.class, () -> vehicle0.returnVehicle());
        assertEquals(VehicleStatus.AVAILABLE, vehicle0.getStatus());
    }
}
