CREATE TABLE IF NOT EXISTS vehicle (
    id VARCHAR(36) PRIMARY KEY,
    make VARCHAR(255) NOT NULL,
    model VARCHAR(255) NOT NULL,
    seats INT NOT NULL,
    doors INT NOT NULL,
    transmission VARCHAR(255) NOT NULL,
    licensePlate VARCHAR(255) NOT NULL UNIQUE,
    payloadCapacity DOUBLE PRECISION NOT NULL,
    cargoVolume DOUBLE PRECISION NOT NULL,
    fuelType VARCHAR(255) NOT NULL,
    VehicleStatus VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS employee (
    entraId VARCHAR(36) PRIMARY KEY,
    role VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS reservation (
    id VARCHAR(36) PRIMARY KEY,
    reservationNumber VARCHAR(36) NOT NULL UNIQUE,
    startDateTime TIMESTAMP NOT NULL,
    endDateTime TIMESTAMP NOT NULL,
    status VARCHAR(255) NOT NULL,
    vehicleId VARCHAR(36) NOT NULL,
    employeeId VARCHAR(36) NOT NULL,
    FOREIGN KEY (vehicleId) REFERENCES vehicle(id),
    FOREIGN KEY (employeeId) REFERENCES employee(entraId)
);

