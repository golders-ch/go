package ch.golders.backend.api;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import ch.golders.backend.domain.ReservationStatus;
import ch.golders.backend.domain.ReservationRepository;
import ch.golders.backend.domain.Reservation;
import ch.golders.backend.domain.EmployeeRepository;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import ch.golders.backend.domain.FuelType;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleRepository;
import ch.golders.backend.domain.VehicleStatus;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:vehicleApiTest;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Transactional
class VehicleControllerTest {

    private static final String VEHICLE_JSON = """
            {
              "make": "Toyota",
              "model": "Corolla",
              "seats": 5,
              "doors": 4,
              "transmission": "Automatic",
              "licensePlate": "ZH-20002",
              "payloadCapacity": 450,
              "cargoVolume": 320,
              "fuelType": "PETROL"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private ReservationRepository reservations;

    @Autowired
    private EmployeeRepository employees;

    private static final String DEACTIVATE = "/vehicles/test-vehicle/deactivate";

    @Test
    void onlyAdminCanDeactivateAndInactiveVehiclesCannotBeBooked() throws Exception {
        vehicleRepository.save(testVehicle());
        mockMvc.perform(patch(DEACTIVATE).param("employeeId", "demo-employee-1"))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch(DEACTIVATE).param("employeeId", "demo-admin"))
                .andExpect(status().isNoContent());
        assertEquals(VehicleStatus.INACTIVE, vehicleRepository.findById("test-vehicle").getStatus());
        mockMvc.perform(post("/reservations").param("employeeId", "demo-employee-1")
                .contentType(MediaType.APPLICATION_JSON).content("""
                  {"vehicleId":"test-vehicle","startDateTime":"2035-01-01T10:00","endDateTime":"2035-01-01T11:00"}
                  """)).andExpect(status().isConflict());
    }

    @Test
    void rentedVehicleCannotBeDeactivated() throws Exception {
        Vehicle car = testVehicle();
        car.rent();
        vehicleRepository.save(car);
        mockMvc.perform(patch(DEACTIVATE).param("employeeId", "demo-admin"))
                .andExpect(status().isConflict());
        assertEquals(VehicleStatus.RENTED, vehicleRepository.findById(car.getId()).getStatus());
    }

    @ParameterizedTest
    @EnumSource(ReservationStatus.class)
    void onlyClosedReservationsAllowDeactivation(ReservationStatus state) throws Exception {
        Vehicle car = testVehicle();
        vehicleRepository.save(car);
        LocalDateTime start = LocalDateTime.of(2035, 1, 1, 10, 0);
        reservations.save(new Reservation("booking", "GO-TEST", start, start.plusHours(1),
                state, car, employees.findByEntraId("demo-employee-1")));
        boolean closed = state == ReservationStatus.CANCELLED || state == ReservationStatus.COMPLETED;
        mockMvc.perform(patch(DEACTIVATE).param("employeeId", "demo-admin"))
                .andExpect(closed ? status().isNoContent() : status().isConflict());
        assertEquals(closed ? VehicleStatus.INACTIVE : VehicleStatus.AVAILABLE,
                vehicleRepository.findById(car.getId()).getStatus());
        assertEquals(car.getId(), reservations.findById("booking").getVehicle().getId());
    }

    private Vehicle testVehicle() {
        return new Vehicle("test-vehicle", "VW", "Golf", 5, 4,
                "Manual", "ZH-10001", 400, 300, FuelType.PETROL);
    }

    @DisplayName("Test retrieving all vehicles")
    @Test
    void testGetVehicles() throws Exception {
        vehicleRepository.save(testVehicle());

        mockMvc.perform(get("/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem("test-vehicle")));
    }

    @DisplayName("Test creating a vehicle")
    @Test
    void testCreateVehicle() throws Exception {
        mockMvc.perform(post("/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VEHICLE_JSON))
                .andExpect(status().isCreated());

        Vehicle created = vehicleRepository.findAll().stream()
                .filter(vehicle -> vehicle.getLicensePlate().equals("ZH-20002"))
                .findFirst().orElseThrow();
        assertEquals("Toyota", created.getMake());
        assertEquals(VehicleStatus.AVAILABLE, created.getStatus());
    }

    @DisplayName("Test updating a vehicle")
    @Test
    void testUpdateVehicle() throws Exception {
        Vehicle existing = testVehicle();
        existing.rent();
        vehicleRepository.save(existing);

        mockMvc.perform(put("/vehicles/{id}", existing.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(VEHICLE_JSON))
                .andExpect(status().isOk());

        Vehicle updated = vehicleRepository.findById(existing.getId());
        assertEquals("Toyota", updated.getMake());
        assertEquals(VehicleStatus.RENTED, updated.getStatus());

        mockMvc.perform(put("/vehicles/{id}", "missing-vehicle")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VEHICLE_JSON))
                .andExpect(status().isNotFound());
    }

    @DisplayName("Test deleting a vehicle")
    @Test
    void testDeleteVehicle() throws Exception {
        Vehicle existing = testVehicle();
        vehicleRepository.save(existing);

        mockMvc.perform(delete("/vehicles/{id}", existing.getId()))
                .andExpect(status().isOk());
        assertNull(vehicleRepository.findById(existing.getId()));

        mockMvc.perform(delete("/vehicles/{id}", existing.getId()))
                .andExpect(status().isNotFound());
    }
}
