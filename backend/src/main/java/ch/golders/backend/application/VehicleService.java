package ch.golders.backend.application;

import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.golders.backend.domain.Employee;
import ch.golders.backend.domain.EmployeeRepository;
import ch.golders.backend.domain.Reservation;
import ch.golders.backend.domain.ReservationRepository;
import ch.golders.backend.domain.ReservationStatus;
import ch.golders.backend.domain.Role;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleRepository;

@Service
public class VehicleService {
    private final VehicleRepository vehicles;
    private final ReservationRepository reservations;
    private final EmployeeRepository employees;

    public VehicleService(VehicleRepository vehicles, ReservationRepository reservations, EmployeeRepository employees) {
        this.vehicles = vehicles;
        this.reservations = reservations;
        this.employees = employees;
    }

    @Transactional
    public void deactivate(String id, String employeeId) {
        Employee employee = employees.findByEntraId(employeeId);
        if (employee == null || employee.getRole() != Role.ADMIN) {
            throw new SecurityException("Admin role required.");
        }

        Vehicle vehicle = vehicles.findByIdForUpdate(id);
        if (vehicle == null) {
            throw new NoSuchElementException("Vehicle not found.");
        }
        for (Reservation reservation : reservations.findByVehicle(vehicle)) {
            ReservationStatus status = reservation.getStatus();
            if (status != ReservationStatus.CANCELLED && status != ReservationStatus.COMPLETED) {
                throw new IllegalStateException("This vehicle still has open reservations.");
            }
        }
        vehicle.deactivate();
        vehicles.save(vehicle);
    }
}
