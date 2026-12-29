package ch.golders.backend.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import ch.golders.backend.domain.Employee;
import ch.golders.backend.domain.EmployeeRepository;
import ch.golders.backend.domain.FuelType;
import ch.golders.backend.domain.Reservation;
import ch.golders.backend.domain.ReservationRepository;
import ch.golders.backend.domain.ReservationStatus;
import ch.golders.backend.domain.Role;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleRepository;
import ch.golders.backend.domain.VehicleStatus;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:reservationApiTest;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Transactional
class ReservationControllerTest {

        private static final String RESERVATION_JSON = """
                        {
                          "vehicleId": "test-vehicle",
                          "startDateTime": "2030-05-10T08:00:00",
                          "endDateTime": "2030-05-10T12:00:00"
                        }
                        """;

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private VehicleRepository vehicleRepository;

        @Autowired
        private EmployeeRepository employeeRepository;

        @Autowired
        private ReservationRepository reservationRepository;

        private Employee employee;
        private Vehicle vehicle;

        @BeforeEach
        void setUp() {
                employee = new Employee("test-employee", Role.EMPLOYEE);
                vehicle = new Vehicle("test-vehicle", "VW", "Golf", 5, 4,
                                "Manual", "ZH-10001", 400, 300, FuelType.PETROL);
                employeeRepository.save(employee);
                vehicleRepository.save(vehicle);
        }

        private void saveReservation(ReservationStatus status) {
                Reservation reservation = new Reservation("test-reservation", "GO-12345678",
                                LocalDateTime.of(2030, 5, 10, 9, 0),
                                LocalDateTime.of(2030, 5, 10, 13, 0),
                                status, vehicle, employee);
                reservationRepository.save(reservation);
        }

        private void assertStoredStatus(ReservationStatus expected) {
                Reservation stored = reservationRepository.findById("test-reservation");
                assertEquals(expected, stored.getStatus());
        }

        @DisplayName("Test creating a provisional reservation")
        @Test
        void testCreateProvisionalReservation() throws Exception {
                String response = mockMvc.perform(post("/reservations")
                                .param("employeeId", "test-employee")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(RESERVATION_JSON))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").isNotEmpty())
                                .andExpect(jsonPath("$.status").value("PROVISIONAL"))
                                .andExpect(jsonPath("$.employeeId").value("test-employee"))
                                .andExpect(jsonPath("$.vehicleId").value("test-vehicle"))
                                .andExpect(jsonPath("$.startDateTime").value("2030-05-10T08:00:00"))
                                .andExpect(jsonPath("$.endDateTime").value("2030-05-10T12:00:00"))
                                .andReturn().getResponse().getContentAsString();

                String reservationNumber = JsonPath.read(response, "$.reservationNumber");
                assertTrue(reservationNumber.startsWith("GO-"));

                String id = JsonPath.read(response, "$.id");
                Reservation stored = reservationRepository.findById(id);
                assertEquals(reservationNumber, stored.getReservationNumber());
                assertEquals(ReservationStatus.PROVISIONAL, stored.getStatus());
        }

        @DisplayName("Test creating a reservation with invalid time range")
        @Test
        void testCreateReservationRejectsInvalidTimeRange() throws Exception {
                String invalidDates = """
                                {
                                  "vehicleId": "test-vehicle",
                                  "startDateTime": "2030-05-10T12:00:00",
                                  "endDateTime": "2030-05-10T08:00:00"
                                }
                                """;

                mockMvc.perform(post("/reservations")
                                .param("employeeId", "test-employee")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidDates))
                                .andExpect(status().isBadRequest());
        }

        @DisplayName("Test creating a reservation without employee ID")
        @Test
        void testCreateReservationRejectsMissingEmployeeId() throws Exception {
                mockMvc.perform(post("/reservations")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(RESERVATION_JSON))
                                .andExpect(status().isBadRequest());
        }

        @DisplayName("Test creating a reservation with unknown employee")
        @Test
        void testCreateReservationRejectsUnknownEmployee() throws Exception {
                mockMvc.perform(post("/reservations")
                                .param("employeeId", "missing-employee")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(RESERVATION_JSON))
                                .andExpect(status().isNotFound());
        }

        @DisplayName("Test creating a reservation with unknown vehicle")
        @Test
        void testCreateReservationRejectsUnknownVehicle() throws Exception {
                vehicleRepository.delete(vehicle.getId());

                mockMvc.perform(post("/reservations")
                                .param("employeeId", "test-employee")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(RESERVATION_JSON))
                                .andExpect(status().isNotFound());
        }

        @DisplayName("Test creating a reservation that overlaps with an existing reservation")
        @Test
        void testCreateReservationRejectsOverlappingReservation() throws Exception {
                saveReservation(ReservationStatus.CONFIRMED);

                mockMvc.perform(post("/reservations")
                                .param("employeeId", "test-employee")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(RESERVATION_JSON))
                                .andExpect(status().isConflict());

                assertStoredStatus(ReservationStatus.CONFIRMED);
                assertEquals(1, reservationRepository.findByVehicle(vehicle).size());
        }

        @DisplayName("Test getting a reservation by ID")
        @Test
        void testGetReservationById() throws Exception {
                saveReservation(ReservationStatus.CONFIRMED);

                mockMvc.perform(get("/reservations/{id}", "test-reservation"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value("test-reservation"))
                                .andExpect(jsonPath("$.reservationNumber").value("GO-12345678"))
                                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                                .andExpect(jsonPath("$.employeeId").value("test-employee"))
                                .andExpect(jsonPath("$.vehicleId").value("test-vehicle"))
                                .andExpect(jsonPath("$.startDateTime").value("2030-05-10T09:00:00"))
                                .andExpect(jsonPath("$.endDateTime").value("2030-05-10T13:00:00"));
        }

        @DisplayName("Test getting an unknown reservation returns not found")
        @Test
        void testGetUnknownReservationReturnsNotFound() throws Exception {
                mockMvc.perform(get("/reservations/{id}", "missing-reservation"))
                                .andExpect(status().isNotFound());
        }

        @DisplayName("Test getting reservations filtered by employee ID")
        @Test
        void testGetReservationsFiltersByEmployeeId() throws Exception {
                saveReservation(ReservationStatus.PROVISIONAL);
                Employee otherEmployee = new Employee("other-employee", Role.EMPLOYEE);
                employeeRepository.save(otherEmployee);
                reservationRepository.save(new Reservation("other-reservation", "GO-87654321",
                                LocalDateTime.of(2030, 5, 11, 9, 0),
                                LocalDateTime.of(2030, 5, 11, 13, 0),
                                ReservationStatus.CONFIRMED, vehicle, otherEmployee));

                mockMvc.perform(get("/reservations").param("employeeId", "test-employee"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].id").value("test-reservation"))
                                .andExpect(jsonPath("$[0].employeeId").value("test-employee"));

                mockMvc.perform(get("/reservations").param("employeeId", "other-employee"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].id").value("other-reservation"));
        }

        @DisplayName("Test getting reservations for an employee without reservations")
        @Test
        void testGetReservationsForEmployeeWithoutReservations() throws Exception {
                mockMvc.perform(get("/reservations").param("employeeId", "test-employee"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$").isEmpty());
        }

        @DisplayName("Test getting reservations for an unknown employee returns not found")
        @Test
        void testGetReservationsForUnknownEmployeeReturnsNotFound() throws Exception {
                mockMvc.perform(get("/reservations").param("employeeId", "missing-employee"))
                                .andExpect(status().isNotFound());
        }

        @DisplayName("Test confirming a provisional reservation")
        @Test
        void testConfirmProvisionalReservation() throws Exception {
                saveReservation(ReservationStatus.PROVISIONAL);

                mockMvc.perform(patch("/reservations/{id}/confirm", "test-reservation"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value("test-reservation"))
                                .andExpect(jsonPath("$.status").value("CONFIRMED"));

                assertStoredStatus(ReservationStatus.CONFIRMED);
        }

        @DisplayName("Test cannot confirm a reservation twice")
        @Test
        void testCannotConfirmTwice() throws Exception {
                saveReservation(ReservationStatus.CONFIRMED);

                mockMvc.perform(patch("/reservations/{id}/confirm", "test-reservation"))
                                .andExpect(status().isConflict());

                assertStoredStatus(ReservationStatus.CONFIRMED);
        }

        @DisplayName("Test cancelling a confirmed reservation")
        @Test
        void testCancelConfirmedReservation() throws Exception {
                saveReservation(ReservationStatus.CONFIRMED);

                mockMvc.perform(patch("/reservations/{id}/cancel", "test-reservation"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value("test-reservation"))
                                .andExpect(jsonPath("$.status").value("CANCELLED"));

                assertStoredStatus(ReservationStatus.CANCELLED);
        }

        @DisplayName("Test cannot cancel an active reservation")
        @Test
        void testCannotCancelActiveReservation() throws Exception {
                vehicle.rent();
                vehicleRepository.save(vehicle);
                saveReservation(ReservationStatus.ACTIVE);

                mockMvc.perform(patch("/reservations/{id}/cancel", "test-reservation"))
                                .andExpect(status().isConflict());

                assertStoredStatus(ReservationStatus.ACTIVE);
                assertEquals(VehicleStatus.RENTED, vehicleRepository.findById(vehicle.getId()).getStatus());
        }

        @DisplayName("Test picking up a confirmed reservation")
        @Test
        void testPickupConfirmedReservation() throws Exception {
                saveReservation(ReservationStatus.CONFIRMED);

                mockMvc.perform(patch("/reservations/{id}/pickup", "test-reservation"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value("test-reservation"))
                                .andExpect(jsonPath("$.status").value("ACTIVE"));

                assertStoredStatus(ReservationStatus.ACTIVE);
                assertEquals(VehicleStatus.RENTED, vehicleRepository.findById(vehicle.getId()).getStatus());
        }

        @DisplayName("Test cannot pick up a reservation before confirmation")
        @Test
        void testCannotPickUpBeforeConfirmation() throws Exception {
                saveReservation(ReservationStatus.PROVISIONAL);

                mockMvc.perform(patch("/reservations/{id}/pickup", "test-reservation"))
                                .andExpect(status().isConflict());

                assertStoredStatus(ReservationStatus.PROVISIONAL);
                assertEquals(VehicleStatus.AVAILABLE, vehicleRepository.findById(vehicle.getId()).getStatus());
        }

        @Test
        @DisplayName("Test cannot pick up a rented vehicle")
        void testCannotPickUpRentedVehicle() throws Exception {
                vehicle.rent();
                vehicleRepository.save(vehicle);
                saveReservation(ReservationStatus.CONFIRMED);

                mockMvc.perform(patch("/reservations/{id}/pickup", "test-reservation"))
                                .andExpect(status().isConflict());

                assertStoredStatus(ReservationStatus.CONFIRMED);
                assertEquals(VehicleStatus.RENTED, vehicleRepository.findById(vehicle.getId()).getStatus());
        }

        @Test
        @DisplayName("Test returning a rented vehicle")
        void testReturnRentedVehicle() throws Exception {
                vehicle.rent();
                vehicleRepository.save(vehicle);
                saveReservation(ReservationStatus.ACTIVE);

                mockMvc.perform(patch("/reservations/{id}/return", "test-reservation"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value("test-reservation"))
                                .andExpect(jsonPath("$.status").value("COMPLETED"));

                assertStoredStatus(ReservationStatus.COMPLETED);
                assertEquals(VehicleStatus.AVAILABLE, vehicleRepository.findById(vehicle.getId()).getStatus());
        }

        @DisplayName("Test cannot return a vehicle before pickup")
        @Test
        void testCannotReturnBeforePickup() throws Exception {
                saveReservation(ReservationStatus.CONFIRMED);

                mockMvc.perform(patch("/reservations/{id}/return", "test-reservation"))
                                .andExpect(status().isConflict());

                assertStoredStatus(ReservationStatus.CONFIRMED);
                assertEquals(VehicleStatus.AVAILABLE, vehicleRepository.findById(vehicle.getId()).getStatus());
        }

}
