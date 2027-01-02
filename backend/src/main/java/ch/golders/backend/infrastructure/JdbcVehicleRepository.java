package ch.golders.backend.infrastructure;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import ch.golders.backend.domain.FuelType;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleRepository;
import ch.golders.backend.domain.VehicleStatus;

@Repository
public class JdbcVehicleRepository implements VehicleRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcVehicleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void save(Vehicle vehicle) {
        jdbcTemplate.update(
                """
                        MERGE INTO vehicle (
                            id, make, model, seats, doors, transmission,
                            licensePlate, payloadCapacity, cargoVolume, fuelType, VehicleStatus
                        ) KEY (id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                vehicle.getId(),
                vehicle.getMake(),
                vehicle.getModel(),
                vehicle.getSeats(),
                vehicle.getDoors(),
                vehicle.getTransmission(),
                vehicle.getLicensePlate(),
                vehicle.getPayloadCapacity(),
                vehicle.getCargoVolume(),
                vehicle.getFuelType().name(),
                vehicle.getStatus().name());
    }

    @Override
    public Vehicle findById(String id) {
        return jdbcTemplate.query(
                "SELECT * FROM vehicle WHERE id = ?",
                this::mapVehicle, id).stream().findFirst().orElse(null);
    }

    @Override
    public Vehicle findByIdForUpdate(String id) {
        return jdbcTemplate.query("SELECT * FROM vehicle WHERE id = ? FOR UPDATE",
                this::mapVehicle, id).stream().findFirst().orElse(null);
    }

    @Override
    public List<Vehicle> findAll() {
        return jdbcTemplate.query("SELECT * FROM vehicle", this::mapVehicle);
    }

    @Override
    public boolean update(Vehicle vehicle) {
        int updated = jdbcTemplate.update(
                """
                UPDATE vehicle SET make = ?, model = ?, seats = ?, doors = ?,
                    transmission = ?, licensePlate = ?, payloadCapacity = ?,
                    cargoVolume = ?, fuelType = ?
                WHERE id = ?
                """,
                vehicle.getMake(), vehicle.getModel(), vehicle.getSeats(),
                vehicle.getDoors(), vehicle.getTransmission(), vehicle.getLicensePlate(),
                vehicle.getPayloadCapacity(), vehicle.getCargoVolume(),
                vehicle.getFuelType().name(), vehicle.getId());
        return updated > 0;
    }

    @Override
    public void delete(String id) {
        jdbcTemplate.update("DELETE FROM vehicle WHERE id = ?", id);
    }

    private Vehicle mapVehicle(ResultSet row, int rowNumber) throws SQLException {
        return new Vehicle(
                row.getString("id"),
                row.getString("make"),
                row.getString("model"),
                row.getInt("seats"),
                row.getInt("doors"),
                row.getString("transmission"),
                row.getString("licensePlate"),
                row.getDouble("payloadCapacity"),
                row.getDouble("cargoVolume"),
                FuelType.valueOf(row.getString("fuelType")),
                VehicleStatus.valueOf(row.getString("VehicleStatus")));
    }
}