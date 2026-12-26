package ch.golders.backend.infrastructure;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import ch.golders.backend.domain.Employee;
import ch.golders.backend.domain.EmployeeRepository;
import ch.golders.backend.domain.Reservation;
import ch.golders.backend.domain.ReservationRepository;
import ch.golders.backend.domain.ReservationStatus;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleRepository;

@Repository
public class JdbcReservationRepository implements ReservationRepository {

    private final JdbcTemplate jdbcTemplate;
    private final VehicleRepository vehicleRepository;
    private final EmployeeRepository employeeRepository;

    public JdbcReservationRepository(JdbcTemplate jdbcTemplate, VehicleRepository vehicleRepository,
            EmployeeRepository employeeRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.vehicleRepository = vehicleRepository;
        this.employeeRepository = employeeRepository;
    }

    private Reservation mapReservation(ResultSet row, int rowNumber) throws SQLException {
        Vehicle vehicle = vehicleRepository.findById(row.getString("vehicleId"));
        Employee employee = employeeRepository.findByEntraId(row.getString("employeeId"));

        return new Reservation(
                row.getString("id"),
                row.getString("reservationNumber"),
                row.getTimestamp("startDateTime").toLocalDateTime(),
                row.getTimestamp("endDateTime").toLocalDateTime(),
                ReservationStatus.valueOf(row.getString("status")),
                vehicle,
                employee);
    }

    @Override
    public void save(Reservation reservation) {
        jdbcTemplate.update("""
                MERGE INTO reservation (
                    id, reservationNumber, startDateTime, endDateTime, status, vehicleId, employeeId
                ) KEY (id) VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                reservation.getId(),
                reservation.getReservationNumber(),
                reservation.getStartDateTime(),
                reservation.getEndDateTime(),
                reservation.getStatus().name(),
                reservation.getVehicle().getId(),
                reservation.getEmployee().getEntraId());
    }

    @Override
    public Reservation findById(String id) {
        return jdbcTemplate.query("SELECT * FROM reservation WHERE id = ?",
                this::mapReservation, id)
                .stream().findFirst().orElse(null);
    }

    @Override
    public List<Reservation> findByVehicle(Vehicle vehicle) {
        return jdbcTemplate.query("SELECT * FROM reservation WHERE vehicleId = ?",
                this::mapReservation, vehicle.getId());
    }

    @Override
    public List<Reservation> findByEmployee(Employee employee) {
        return jdbcTemplate.query("SELECT * FROM reservation WHERE employeeId = ?",
                this::mapReservation, employee.getEntraId());
    }
}
