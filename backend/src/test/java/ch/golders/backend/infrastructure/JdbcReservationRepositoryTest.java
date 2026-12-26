package ch.golders.backend.infrastructure;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import ch.golders.backend.domain.*;

class JdbcReservationRepositoryTest {
    @TempDir
    Path directory;

    private JdbcReservationRepository reservations;
    private JdbcVehicleRepository vehicles;
    private JdbcEmployeeRepository employees;
    private final Employee employee = new Employee("e1", Role.EMPLOYEE);
    private final Vehicle vehicle = new Vehicle("v1", "VW", "Golf", 5, 5, "Manual",
            "TG-123", 400, 300, FuelType.PETROL);

    private void openDatabase() {
        var source = new DriverManagerDataSource("jdbc:h2:file:" + directory.resolve("test"), "sa", "");
        new ResourceDatabasePopulator(new ClassPathResource("schema.sql")).execute(source);
        var jdbc = new JdbcTemplate(source);
        vehicles = new JdbcVehicleRepository(jdbc);
        employees = new JdbcEmployeeRepository(jdbc);
        reservations = new JdbcReservationRepository(jdbc, vehicles, employees);
    }

    @BeforeEach
    void setUp() {
        openDatabase();
        vehicles.save(vehicle);
        employees.save(employee);
    }

    private Reservation booking(String id, ReservationStatus status) {
        var start = LocalDateTime.of(2027, 1, 1, 10, 0);
        return new Reservation(id, "R-" + id, start, start.plusHours(1), status, vehicle, employee);
    }

    @Test
    void readsUpdatedBookingAfterReopeningFile() {
        reservations.save(booking("1", ReservationStatus.PROVISIONAL));
        var confirmed = booking("1", ReservationStatus.CONFIRMED);
        reservations.save(confirmed);
        vehicles.save(new Vehicle("v1", "VW", "Golf", 5, 5, "Manual",
                "TG-456", 400, 300, FuelType.PETROL));
        openDatabase();

        var loaded = reservations.findById("1");
        assertEquals("R-1", loaded.getReservationNumber());
        assertEquals(confirmed.getStartDateTime(), loaded.getStartDateTime());
        assertEquals(confirmed.getEndDateTime(), loaded.getEndDateTime());
        assertEquals(ReservationStatus.CONFIRMED, loaded.getStatus());
        assertEquals("TG-456", loaded.getVehicle().getLicensePlate());
        assertEquals("e1", loaded.getEmployee().getEntraId());
        assertEquals(1, reservations.findByVehicle(vehicle).size());
    }

    @Test
    void filtersByVehicleAndEmployeeIndependently() {
        var other = new Employee("e2", Role.EMPLOYEE);
        employees.save(other);
        var first = booking("1", ReservationStatus.CONFIRMED);
        reservations.save(first);
        reservations.save(new Reservation("2", "R-2", first.getEndDateTime(),
                first.getEndDateTime().plusHours(1), ReservationStatus.CONFIRMED, vehicle, other));

        assertEquals(2, reservations.findByVehicle(vehicle).size());
        assertEquals(1, reservations.findByEmployee(other).size());
        assertEquals("2", reservations.findByEmployee(other).get(0).getId());
        var unused = new Vehicle("v2", "VW", "Polo", 5, 5, "Manual", "TG-999", 400, 300, FuelType.PETROL);
        assertTrue(reservations.findByVehicle(unused).isEmpty());
        assertNull(reservations.findById("missing"));
    }
}
