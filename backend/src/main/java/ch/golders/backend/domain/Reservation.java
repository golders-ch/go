package ch.golders.backend.domain;

import java.time.LocalDateTime;

public class Reservation {
    private final String id;
    private final String reservationNumber;
    private final LocalDateTime startDateTime;
    private final LocalDateTime endDateTime;
    private ReservationStatus status;
    private final Vehicle vehicle;
    private final Employee employee;

    public Reservation(String id, String reservationNumber, LocalDateTime startDateTime, LocalDateTime endDateTime,
            ReservationStatus status, Vehicle vehicle, Employee employee) {

        if (reservationNumber == null || reservationNumber.isBlank()) {
            throw new IllegalArgumentException("Reservation number cannot be null or blank.");
        }

        if (endDateTime == null) {
            throw new IllegalArgumentException("End date and time cannot be null.");
        }

        if (startDateTime == null) {
            throw new IllegalArgumentException("Start date and time cannot be null.");
        }

        if (startDateTime.isAfter(endDateTime) || startDateTime.isEqual(endDateTime)) {
            throw new IllegalArgumentException("The start date and time must be before the end date and time.");
        }

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Reservation ID cannot be null or blank.");
        }

        if (status == null) {
            throw new IllegalArgumentException("Reservation status cannot be null.");
        }

        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle cannot be null.");
        }

        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null.");
        }

        this.id = id;
        this.reservationNumber = reservationNumber;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.status = status;
        this.vehicle = vehicle;
        this.employee = employee;
    }

    public String getId() {
        return id;
    }

    public String getReservationNumber() {
        return reservationNumber;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void cancel() {
        if (this.status == ReservationStatus.CANCELLED) {
            throw new IllegalStateException("Reservation is already cancelled.");
        } else if (this.status == ReservationStatus.ACTIVE) {
            throw new IllegalStateException("Reservation cannot be cancelled in the ACTIVE status.");
        } else if (this.status == ReservationStatus.COMPLETED) {
            throw new IllegalStateException("Reservation cannot be cancelled in the COMPLETED status.");
        }
        this.status = ReservationStatus.CANCELLED;
    }

    public void confirm() {
        if (this.status == ReservationStatus.PROVISIONAL) {
            this.status = ReservationStatus.CONFIRMED;
        } else if (this.status == ReservationStatus.CONFIRMED) {
            throw new IllegalStateException("Reservation is already confirmed.");
        } else {
            throw new IllegalStateException("Reservation cannot be confirmed in the current status.");
        }
    }

    public void activate() {
        if (this.status == ReservationStatus.CONFIRMED) {
            this.status = ReservationStatus.ACTIVE;
        } else {
            throw new IllegalStateException("Reservation cannot be activated in the current status.");
        }
    }

    public void complete() {
        if (this.status == ReservationStatus.ACTIVE) {
            this.status = ReservationStatus.COMPLETED;
        } else {
            throw new IllegalStateException("Reservation cannot be completed in the current status.");
        }
    }
}
