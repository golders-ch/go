package ch.golders.backend.domain;

public class Vehicle {

    private final String id;
    private final String make;
    private final String model;
    private final int seats;
    private final int doors;
    private final String transmission;
    private final String licensePlate;
    private final double payloadCapacity;
    private final double cargoVolume;
    private final FuelType fuelType;
    private VehicleStatus status;

    public Vehicle(String id, String make, String model, int seats, int doors, String transmission, String licensePlate,
            double payloadCapacity, double cargoVolume, FuelType fuelType) {
        this(id, make, model, seats, doors, transmission, licensePlate, payloadCapacity, cargoVolume, fuelType,
                VehicleStatus.AVAILABLE);
    }

    public Vehicle(String id, String make, String model, int seats, int doors, String transmission, String licensePlate,
            double payloadCapacity, double cargoVolume, FuelType fuelType, VehicleStatus status) {
        this.id = id;
        this.make = make;
        this.model = model;
        this.seats = seats;
        this.doors = doors;
        this.transmission = transmission;
        this.licensePlate = licensePlate;
        this.payloadCapacity = payloadCapacity;
        this.cargoVolume = cargoVolume;
        this.fuelType = fuelType;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public int getSeats() {
        return seats;
    }

    public int getDoors() {
        return doors;
    }

    public String getTransmission() {
        return transmission;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public double getPayloadCapacity() {
        return payloadCapacity;
    }

    public double getCargoVolume() {
        return cargoVolume;
    }

    public FuelType getFuelType() {
        return fuelType;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public void deactivate() {
        if (status != VehicleStatus.AVAILABLE) {
            throw new IllegalStateException("Only available vehicles can be deactivated.");
        }
        status = VehicleStatus.INACTIVE;
    }

    public void rent() {
        if (this.status != VehicleStatus.AVAILABLE) {
            throw new IllegalStateException("Vehicle cannot be rented in the current status.");
        }
        this.status = VehicleStatus.RENTED;
    }

    public void returnVehicle() {
        if (this.status != VehicleStatus.RENTED) {
            throw new IllegalStateException("Vehicle cannot be returned in the current status.");
        }
        this.status = VehicleStatus.AVAILABLE;
    }

}
