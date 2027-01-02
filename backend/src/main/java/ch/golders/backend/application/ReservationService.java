package ch.golders.backend.application;

import ch.golders.backend.domain.ReservationRepository;
import ch.golders.backend.domain.Reservation;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleStatus;
import ch.golders.backend.domain.ReservationStatus;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.time.LocalDateTime;
import ch.golders.backend.domain.Employee;
import ch.golders.backend.domain.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.golders.backend.domain.VehicleRepository;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final VehicleRepository vehicleRepository;
    private final EmployeeRepository employeeRepository;

    public ReservationService(ReservationRepository reservationRepository, VehicleRepository vehicleRepository,
            EmployeeRepository employeeRepository) {
        this.reservationRepository = reservationRepository;
        this.vehicleRepository = vehicleRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public Reservation createReservation(String employeeId, String vehicleId,
            LocalDateTime startDateTime, LocalDateTime endDateTime) {
        Vehicle vehicle = vehicleRepository.findByIdForUpdate(vehicleId);
        if (vehicle == null) {
            throw new NoSuchElementException("Vehicle not found");
        }
        Employee employee = findEmployee(employeeId);

        String id = UUID.randomUUID().toString();
        Reservation reservation = new Reservation(id, "GO-" + id.substring(0, 8).toUpperCase(),
                startDateTime, endDateTime, ReservationStatus.PROVISIONAL, vehicle, employee);
        reserve(reservation);
        return reservation;
    }

    public Reservation findReservation(String id) {
        Reservation reservation = reservationRepository.findById(id);
        if (reservation == null) {
            throw new NoSuchElementException("Reservation not found");
        }
        return reservation;
    }

    public List<Reservation> findReservationsByEmployee(String employeeId) {
        return reservationRepository.findByEmployee(findEmployee(employeeId));
    }

    private Employee findEmployee(String id) {
        Employee employee = employeeRepository.findByEntraId(id);
        if (employee == null) {
            throw new NoSuchElementException("Employee not found");
        }
        return employee;
    }

    List<Reservation> getReservationsByVehicle(Vehicle vehicle) {
        return reservationRepository.findByVehicle(vehicle);
    }

    private boolean reservationsOverlap(Reservation first, Reservation second) {
        return first.getEndDateTime().isAfter(second.getStartDateTime())
                && second.getEndDateTime().isAfter(first.getStartDateTime());
    }

    private boolean overlapsExistingReservations(Reservation newReservation) {
        List<Reservation> existingReservations = getReservationsByVehicle(newReservation.getVehicle());
        for (Reservation existingReservation : existingReservations) {
            if (reservationsOverlap(newReservation, existingReservation)
                    && existingReservation.getStatus() != ReservationStatus.CANCELLED) {
                return true;
            }
        }
        return false;
    }

    public void reserve(Reservation newReservation) {
        if (newReservation.getVehicle().getStatus() == VehicleStatus.INACTIVE) {
            throw new IllegalStateException("Inactive vehicles cannot be reserved.");
        }
        if (overlapsExistingReservations(newReservation)) {
            throw new IllegalStateException("The reservation overlaps an existing reservation.");
        }
        reservationRepository.save(newReservation);
    }

    public void cancel(Reservation reservation) {
        reservation.cancel();
        reservationRepository.save(reservation);
    }

    public void confirm(Reservation reservation) {
        reservation.confirm();
        reservationRepository.save(reservation);
    }

    @Transactional
    public void activate(Reservation reservation) {
        if (reservation.getVehicle().getStatus() != VehicleStatus.AVAILABLE) {
            throw new IllegalStateException("Vehicle is not available for rent.");
        }
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new IllegalStateException("Reservation is not confirmed.");
        }
        reservation.activate();
        reservation.getVehicle().rent();
        reservationRepository.save(reservation);
        vehicleRepository.save(reservation.getVehicle());
    }

    @Transactional
    public void complete(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new IllegalStateException("Reservation is not active.");
        }
        if (reservation.getVehicle().getStatus() != VehicleStatus.RENTED) {
            throw new IllegalStateException("Vehicle is not currently rented.");
        }
        reservation.complete();
        reservation.getVehicle().returnVehicle();
        reservationRepository.save(reservation);
        vehicleRepository.save(reservation.getVehicle());
    }

}
