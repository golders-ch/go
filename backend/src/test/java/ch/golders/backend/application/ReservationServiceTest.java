package ch.golders.backend.application;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.time.LocalDateTime;
import ch.golders.backend.domain.Reservation;
import ch.golders.backend.domain.ReservationRepository;
import ch.golders.backend.domain.ReservationStatus;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.FuelType;
import ch.golders.backend.domain.Employee;
import ch.golders.backend.domain.Role;
import ch.golders.backend.infrastructure.InMemoryReservationRepository;
import ch.golders.backend.infrastructure.InMemoryEmployeeRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;
import ch.golders.backend.domain.VehicleRepository;
import ch.golders.backend.infrastructure.InMemoryVehicleRepository;
import ch.golders.backend.domain.VehicleStatus;

public class ReservationServiceTest {

    private LocalDateTime startDateTime = LocalDateTime.of(2026, 1, 1, 12, 0);
    private Employee employee = new Employee("1234", Role.EMPLOYEE);
    private Vehicle vehicle1 = new Vehicle("1", "VW", "Golf", 4, 5, "Test", "TG123456", 1234, 1234, FuelType.DIESEL);
    private Vehicle vehicle2 = new Vehicle("2", "Audi", "A3", 4, 5, "Test", "ZH123456", 1234, 1234, FuelType.ELECTRIC);

    private Reservation reservation1 = new Reservation("1", "1", startDateTime, startDateTime.plusHours(1),
            ReservationStatus.PROVISIONAL, vehicle1, employee);

    private Reservation reservation2 = new Reservation("2", "2", startDateTime, startDateTime.plusHours(1),
            ReservationStatus.PROVISIONAL, vehicle1, employee);

    private Reservation reservation3 = new Reservation("3", "3", startDateTime.plusHours(1),
            startDateTime.plusHours(2),
            ReservationStatus.PROVISIONAL, vehicle1, employee);

    private Reservation reservation4 = new Reservation("4", "4", startDateTime,
            startDateTime.plusHours(1),
            ReservationStatus.CANCELLED, vehicle1, employee);

    private Reservation reservation5 = new Reservation("5", "5", startDateTime,
            startDateTime.plusHours(1),
            ReservationStatus.PROVISIONAL, vehicle2, employee);

    private Reservation reservation6 = new Reservation("6", "6", startDateTime.plusMinutes(30),
            startDateTime.plusMinutes(90),
            ReservationStatus.PROVISIONAL, vehicle1, employee);

    private Reservation reservation7 = new Reservation("7", "7", startDateTime.minusMinutes(30),
            startDateTime.plusMinutes(30),
            ReservationStatus.PROVISIONAL, vehicle1, employee);

    private Reservation reservation8 = new Reservation("8", "8", startDateTime.minusMinutes(30),
            startDateTime.plusMinutes(30),
            ReservationStatus.ACTIVE, vehicle1, employee);

    private Reservation reservation9 = new Reservation("9", "9", startDateTime.minusMinutes(30),
            startDateTime.plusMinutes(30),
            ReservationStatus.CONFIRMED, vehicle1, employee);

    private Reservation reservation10 = new Reservation("10", "10", startDateTime.minusMinutes(30),
            startDateTime.plusMinutes(30),
            ReservationStatus.COMPLETED, vehicle1, employee);

    private Reservation reservation11 = new Reservation("11", "11", startDateTime.minusMinutes(30),
            startDateTime.plusMinutes(30),
            ReservationStatus.CANCELLED, vehicle1, employee);

    private ReservationRepository reservationRepository = new InMemoryReservationRepository();
    private VehicleRepository vehicleRepository = new InMemoryVehicleRepository();
    private InMemoryEmployeeRepository employeeRepository = new InMemoryEmployeeRepository();
    {
        vehicleRepository.save(vehicle1);
        vehicleRepository.save(vehicle2);
    }

    @Test
    @DisplayName("Create reservation with existing vehicle and employee")
    void testCreateReservation() {
        employeeRepository.save(employee);
        ReservationService service = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        Reservation created = service.createReservation("1234", "1", startDateTime, startDateTime.plusHours(1));
        assertEquals(ReservationStatus.PROVISIONAL, created.getStatus());
        assertSame(created, reservationRepository.findById(created.getId()));
    }

    @Test
    @DisplayName("Reject reservation when vehicle or employee is missing")
    void testCreateReservationWithMissingReferences() {
        employeeRepository.save(employee);
        ReservationService service = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        assertThrows(java.util.NoSuchElementException.class,
                () -> service.createReservation("1234", "unknown", startDateTime, startDateTime.plusHours(1)));
        assertThrows(java.util.NoSuchElementException.class,
                () -> service.createReservation("unknown", "1", startDateTime, startDateTime.plusHours(1)));
    }

    // Test cases for ReservationService

    @Test
    @DisplayName("Test reserving a single reservation")
    void testReserve() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationService.reserve(reservation1);
        Reservation savedReservation = reservationRepository.findById("1");
        assertSame(reservation1, savedReservation);
    }

    @DisplayName("Test reserving overlapping reservations")
    @Test
    void testReserveOverlapping() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationService.reserve(reservation1);
        assertThrows(IllegalStateException.class, () -> reservationService.reserve(reservation2));
    }

    @DisplayName("Test reserving adjacent reservations")
    @Test
    void testReserveAdjacentReservations() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationService.reserve(reservation1);
        reservationService.reserve(reservation3);
        Reservation savedReservation1 = reservationRepository.findById("1");
        Reservation savedReservation2 = reservationRepository.findById("3");
        assertSame(reservation1, savedReservation1);
        assertSame(reservation3, savedReservation2);
    }

    @DisplayName("Test cancelled reservation not blocking new reservations")
    @Test
    void testCancelledReservationDoesNotBlock() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationRepository.save(reservation4);
        reservationService.reserve(reservation1);
        Reservation savedReservation = reservationRepository.findById("1");
        assertSame(reservation1, savedReservation);
    }

    @DisplayName("Test overlapping reservations for different vehicles")
    @Test
    void testOverlappingReservationsForDifferentVehiclesAreAllowed() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationRepository.save(reservation1);
        reservationService.reserve(reservation5);
        Reservation savedReservation = reservationRepository.findById("1");
        assertSame(reservation1, savedReservation);
        Reservation savedReservation2 = reservationRepository.findById("5");
        assertSame(reservation5, savedReservation2);
    }

    @DisplayName("Test partially overlapping reservations 1")
    @Test
    void testPartiallyOverlappingReservations1() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationService.reserve(reservation1);
        assertThrows(IllegalStateException.class, () -> reservationService.reserve(reservation6));
    }

    @DisplayName("Test partially overlapping reservations 2")
    @Test
    void testPartiallyOverlappingReservations() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationService.reserve(reservation1);
        assertThrows(IllegalStateException.class, () -> reservationService.reserve(reservation7));
    }

    @DisplayName("Cancelling and saving a provisional reservation")
    @Test
    void testCancelingAndSavingProvisionalReservation() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationRepository.save(reservation1);
        reservationService.cancel(reservation1);
        Reservation savedReservation = reservationRepository.findById("1");
        assertEquals(ReservationStatus.CANCELLED, savedReservation.getStatus());
    }

    @DisplayName("Rejecting cancellation of an active reservation")
    @Test
    void testCannotCancelActive() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationRepository.save(reservation8);
        assertThrows(IllegalStateException.class, () -> reservationService.cancel(reservation8));
        Reservation savedReservation = reservationRepository.findById("8");
        assertEquals(ReservationStatus.ACTIVE, savedReservation.getStatus());
    }

    @DisplayName("Confirming a provisional reservation")
    @Test
    void testConfirmingProvisionalReservation() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationRepository.save(reservation1);
        reservationService.confirm(reservation1);
        Reservation savedReservation = reservationRepository.findById("1");
        assertEquals(ReservationStatus.CONFIRMED, savedReservation.getStatus());
    }

    @DisplayName("Rejecting confirmation of a Confirmed reservation")
    @Test
    void testCannotConfirmConfirmed() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationRepository.save(reservation9);
        assertThrows(IllegalStateException.class, () -> reservationService.confirm(reservation9));
        Reservation savedReservation = reservationRepository.findById("9");
        assertEquals(ReservationStatus.CONFIRMED, savedReservation.getStatus());
    }

    @DisplayName("Rejecting confirmation of a Cancelled reservation")
    @Test
    void testCannotConfirmCancelled() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);

        reservationRepository.save(reservation11);
        assertThrows(IllegalStateException.class, () -> reservationService.confirm(reservation11));
        Reservation savedReservation = reservationRepository.findById("11");
        assertEquals(ReservationStatus.CANCELLED, savedReservation.getStatus());
    }

    @DisplayName("Rejecting confirmation of an Active reservation")
    @Test
    void testCannotConfirmActive() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationRepository.save(reservation8);
        assertThrows(IllegalStateException.class, () -> reservationService.confirm(reservation8));
        Reservation savedReservation = reservationRepository.findById("8");
        assertEquals(ReservationStatus.ACTIVE, savedReservation.getStatus());
    }

    @DisplayName("Rejecting confirmation of a Completed reservation")
    @Test
    void testCannotConfirmCompleted() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationRepository.save(reservation10);
        assertThrows(IllegalStateException.class, () -> reservationService.confirm(reservation10));
        Reservation savedReservation = reservationRepository.findById("10");
        assertEquals(ReservationStatus.COMPLETED, savedReservation.getStatus());
    }

    @DisplayName("Activating a Confirmed reservation")
    @Test
    void testActivateConfirmed() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationRepository.save(reservation9);
        reservationService.activate(reservation9);
        Reservation savedReservation = reservationRepository.findById("9");
        assertEquals(ReservationStatus.ACTIVE, savedReservation.getStatus());
    }

    @DisplayName("Rejecting activation of a Cancelled reservation")
    @Test
    void testCannotActivateCancelled() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationRepository.save(reservation11);
        assertThrows(IllegalStateException.class, () -> reservationService.activate(reservation11));
        Reservation savedReservation = reservationRepository.findById("11");
        assertEquals(ReservationStatus.CANCELLED, savedReservation.getStatus());
    }

    @DisplayName("Rejecting activation of an Active reservation")
    @Test
    void testCannotActivateActive() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationRepository.save(reservation8);
        assertThrows(IllegalStateException.class, () -> reservationService.activate(reservation8));
        Reservation savedReservation = reservationRepository.findById("8");
        assertEquals(ReservationStatus.ACTIVE, savedReservation.getStatus());
    }

    @DisplayName("Rejecting completion of a non-Active reservation / Rejecting completion of a reservation with a vehicle not rented")
    @Test
    void testCannotCompleteNonActive() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationRepository.save(reservation9);
        assertThrows(IllegalStateException.class, () -> reservationService.complete(reservation9));
        Reservation savedReservation = reservationRepository.findById("9");
        assertEquals(ReservationStatus.CONFIRMED, savedReservation.getStatus());
    }

    @DisplayName("Successfully completing an Active reservation with a rented vehicle")
    @Test
    void testCompleteActiveReservation() {
        ReservationService reservationService = new ReservationService(reservationRepository, vehicleRepository, employeeRepository);
        reservationRepository.save(reservation6);
        reservationService.confirm(reservation6);
        reservationService.activate(reservation6);
        reservationService.complete(reservation6);
        Reservation savedReservation = reservationRepository.findById("6");
        assertEquals(ReservationStatus.COMPLETED, savedReservation.getStatus());
        Vehicle savedVehicle = vehicleRepository.findById("1");
        assertEquals(VehicleStatus.AVAILABLE, savedVehicle.getStatus());
    }

}
