package ch.golders.backend.infrastructure;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import ch.golders.backend.domain.FuelType;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleStatus;

class JdbcVehicleRepositoryTest {

    private JdbcTemplate jdbcTemplate;
    private JdbcVehicleRepository repository;

    @BeforeEach
    void setUp() {
        var dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");
        new ResourceDatabasePopulator(new ClassPathResource("schema.sql")).execute(dataSource);
        jdbcTemplate = new JdbcTemplate(dataSource);
        repository = new JdbcVehicleRepository(jdbcTemplate);
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.execute("SHUTDOWN");
    }

    @Test
    @DisplayName("Test saving and reading a Reservation including its status")
    void savesAndReadsAReservationIncludingItsStatus() {
        var vehicle = new Vehicle("v1", "Toyota", "Corolla", 5, 4, "Automatic",
                "ZH-123", 450.5, 280.5, FuelType.PETROL, VehicleStatus.MAINTENANCE);
        repository.save(vehicle);

        var loaded = repository.findById("v1");
        assertNotNull(loaded);
        assertEquals("Toyota", loaded.getMake());
        assertEquals("ZH-123", loaded.getLicensePlate());
        assertEquals(450.5, loaded.getPayloadCapacity());
        assertEquals(280.5, loaded.getCargoVolume());
        assertEquals(FuelType.PETROL, loaded.getFuelType());
        assertEquals(VehicleStatus.MAINTENANCE, loaded.getStatus());
        assertEquals(1, repository.findAll().size());

        repository.delete(loaded);
        assertNull(repository.findById("v1"));
        assertTrue(repository.findAll().isEmpty());
    }
}