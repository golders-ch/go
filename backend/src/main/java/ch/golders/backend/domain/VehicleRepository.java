package ch.golders.backend.domain;

import java.util.List;

public interface VehicleRepository {
    void save(Vehicle vehicle);

    Vehicle findById(String id);

    List<Vehicle> findAll();

    boolean update(Vehicle vehicle);

    void delete(String id);
}
