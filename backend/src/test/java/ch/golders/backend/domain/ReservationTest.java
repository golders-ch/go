package ch.golders.backend.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

public class ReservationTest {

    private Vehicle vehicle;
    private Employee employee;
    private LocalDateTime start;
    private LocalDateTime end;

    @BeforeEach
    void setUp() {
        vehicle = new Vehicle("V1", "Car", "ModelX", 4, 4, "Automatic", "ABC123",
                500.0, 300.0, FuelType.PETROL, VehicleStatus.AVAILABLE);
        employee = new Employee("E1", Role.EMPLOYEE);
        start = LocalDateTime.of(2026, 12, 31, 0, 0);
        end = start.plusHours(1);
    }

    @Test
    @DisplayName("Test creating a reservation with valid data")
    public void testReservationWithValidData() {
        Reservation reservation = new Reservation("1", "R1", start, end,
                ReservationStatus.PROVISIONAL, vehicle, employee);

        assertNotNull(reservation);
        assertEquals("1", reservation.getId());
        assertEquals("R1", reservation.getReservationNumber());
        assertEquals(start, reservation.getStartDateTime());
        assertEquals(end, reservation.getEndDateTime());
        assertEquals(ReservationStatus.PROVISIONAL, reservation.getStatus());
        assertSame(vehicle, reservation.getVehicle());
        assertSame(employee, reservation.getEmployee());
    }

    @Test
    @DisplayName("Test rejecting an empty ID")
    public void testReservationWithEmptyId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("", "R1", start, end,
                    ReservationStatus.PROVISIONAL, vehicle, employee);
        });
    }

    @Test
    @DisplayName("Test rejecting a blank ID")
    public void testReservationWithBlankId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("   ", "R1", start, end,
                    ReservationStatus.PROVISIONAL, vehicle, employee);
        });
    }

    @Test
    @DisplayName("Test rejecting a null ID")
    public void testReservationWithNullId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation(null, "R1", start, end,
                    ReservationStatus.PROVISIONAL, vehicle, employee);
        });
    }

    @Test
    @DisplayName("Test rejecting an empty reservation number")
    public void testReservationWithEmptyNumber() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("1", "", start, end,
                    ReservationStatus.PROVISIONAL, vehicle, employee);
        });
    }

    @Test
    @DisplayName("Test rejecting a blank reservation number")
    public void testReservationWithBlankNumber() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("1", "   ", start, end,
                    ReservationStatus.PROVISIONAL, vehicle, employee);
        });
    }

    @Test
    @DisplayName("Test rejecting a null reservation number")
    public void testReservationWithNullNumber() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("1", null, start, end,
                    ReservationStatus.PROVISIONAL, vehicle, employee);
        });
    }

    @Test
    @DisplayName("Test rejecting a null start time")
    public void testReservationWithNullStart() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("1", "R1", null, end,
                    ReservationStatus.PROVISIONAL, vehicle, employee);
        });
    }

    @Test
    @DisplayName("Test rejecting a null end time")
    public void testReservationWithNullEnd() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("1", "R1", start, null,
                    ReservationStatus.PROVISIONAL, vehicle, employee);
        });
    }

    @Test
    @DisplayName("Test rejecting equal start and end times")
    public void testReservationWithEqualTimes() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("1", "R1", start, start,
                    ReservationStatus.PROVISIONAL, vehicle, employee);
        });
    }

    @Test
    @DisplayName("Test rejecting an end before the start")
    public void testReservationWithEndBeforeStart() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("1", "R1", end, start,
                    ReservationStatus.PROVISIONAL, vehicle, employee);
        });
    }

    @Test
    @DisplayName("Test rejecting a null status")
    public void testReservationWithNullStatus() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("1", "R1", start, end,
                    null, vehicle, employee);
        });
    }

    @Test
    @DisplayName("Test rejecting a null vehicle")
    public void testReservationWithNullVehicle() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("1", "R1", start, end,
                    ReservationStatus.PROVISIONAL, null, employee);
        });
    }

    @Test
    @DisplayName("Test rejecting a null employee")
    public void testReservationWithNullEmployee() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Reservation("1", "R1", start, end,
                    ReservationStatus.PROVISIONAL, vehicle, null);
        });
    }

    private Reservation createReservation(ReservationStatus status) {
        return new Reservation("1", "R1", start, end, status, vehicle, employee);
    }

    @Test
    @DisplayName("Test cancelling a provisional reservation")
    public void testCancelProvisional() {
        Reservation reservation = createReservation(ReservationStatus.PROVISIONAL);

        reservation.cancel();

        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }

    @Test
    @DisplayName("Test cancelling a confirmed reservation")
    public void testCancelConfirmed() {
        Reservation reservation = createReservation(ReservationStatus.CONFIRMED);

        reservation.cancel();

        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }

    @Test
    @DisplayName("Test rejecting cancellation of a active reservation")
    public void testCannotCancelActive() {
        Reservation reservation = createReservation(ReservationStatus.ACTIVE);

        assertThrows(IllegalStateException.class, () -> {
            reservation.cancel();
        });
        assertEquals(ReservationStatus.ACTIVE, reservation.getStatus());
    }

    @Test
    @DisplayName("Test rejecting cancellation of a completed reservation")
    public void testCannotCancelCompleted() {
        Reservation reservation = createReservation(ReservationStatus.COMPLETED);

        assertThrows(IllegalStateException.class, () -> {
            reservation.cancel();
        });
        assertEquals(ReservationStatus.COMPLETED, reservation.getStatus());
    }

    @Test
    @DisplayName("Test rejecting cancellation of a cancelled reservation")
    public void testCannotCancelCancelled() {
        Reservation reservation = createReservation(ReservationStatus.CANCELLED);

        assertThrows(IllegalStateException.class, () -> {
            reservation.cancel();
        });
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }

    @Test
    @DisplayName("Test activating a confirmed reservation")
    public void testActivateConfirmed() {
        Reservation reservation = createReservation(ReservationStatus.CONFIRMED);

        reservation.activate();

        assertEquals(ReservationStatus.ACTIVE, reservation.getStatus());
    }

    @Test
    @DisplayName("Test rejecting activation of a provisional reservation")
    public void testCannotActivateProvisional() {
        Reservation reservation = createReservation(ReservationStatus.PROVISIONAL);

        assertThrows(IllegalStateException.class, () -> {
            reservation.activate();
        });
        assertEquals(ReservationStatus.PROVISIONAL, reservation.getStatus());
    }

    @Test
    @DisplayName("Test rejecting activation of an active reservation")
    public void testCannotActivateActive() {
        Reservation reservation = createReservation(ReservationStatus.ACTIVE);

        assertThrows(IllegalStateException.class, () -> {
            reservation.activate();
        });
        assertEquals(ReservationStatus.ACTIVE, reservation.getStatus());
    }

    @Test
    @DisplayName("Test rejecting activation of a completed reservation")
    public void testCannotActivateCompleted() {
        Reservation reservation = createReservation(ReservationStatus.COMPLETED);

        assertThrows(IllegalStateException.class, () -> {
            reservation.activate();
        });
        assertEquals(ReservationStatus.COMPLETED, reservation.getStatus());
    }

    @Test
    @DisplayName("Test rejecting activation of a cancelled reservation")
    public void testCannotActivateCancelled() {
        Reservation reservation = createReservation(ReservationStatus.CANCELLED);

        assertThrows(IllegalStateException.class, () -> {
            reservation.activate();
        });
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }

    @Test
    @DisplayName("Test completing an active reservation")
    public void testCompleteActive() {

        Reservation reservation = createReservation(ReservationStatus.ACTIVE);

        reservation.complete();

        assertEquals(ReservationStatus.COMPLETED, reservation.getStatus());
    }

    @Test
    @DisplayName("Test rejecting completion of a provisional reservation")
    public void testCannotCompleteProvisional() {
        Reservation reservation = createReservation(ReservationStatus.PROVISIONAL);

        assertThrows(IllegalStateException.class, () -> {
            reservation.complete();
        });
        assertEquals(ReservationStatus.PROVISIONAL, reservation.getStatus());
    }

    @Test
    @DisplayName("Test rejecting completion of a confirmed reservation")
    public void testCannotCompleteConfirmed() {
        Reservation reservation = createReservation(ReservationStatus.CONFIRMED);

        assertThrows(IllegalStateException.class, () -> {
            reservation.complete();
        });
        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
    }

    @Test
    @DisplayName("Test rejecting completion of a cancelled reservation")
    public void testCannotCompleteCancelled() {
        Reservation reservation = createReservation(ReservationStatus.CANCELLED);

        assertThrows(IllegalStateException.class, () -> {
            reservation.complete();
        });
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }

    @Test
    @DisplayName("Test rejecting completion of a completed reservation")
    public void testCannotCompleteCompleted() {
        Reservation reservation = createReservation(ReservationStatus.COMPLETED);

        assertThrows(IllegalStateException.class, () -> {
            reservation.complete();
        });
        assertEquals(ReservationStatus.COMPLETED, reservation.getStatus());
    }
}