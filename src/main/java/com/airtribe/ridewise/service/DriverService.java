package com.airtribe.ridewise.service;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;

public class DriverService {

    private final List<Driver> drivers = new ArrayList<>();

    public Driver registerDriver(
            String name,
            VehicleType vehicleType,
            Location location) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Driver name cannot be empty."
            );
        }

        if (vehicleType == null) {
            throw new IllegalArgumentException(
                    "Vehicle type cannot be null."
            );
        }

        if (location == null) {
            throw new IllegalArgumentException(
                    "Driver location cannot be null."
            );
        }

        Driver driver = new Driver(
                IdGenerator.nextDriverId(),
                name.trim(),
                vehicleType,
                location
        );

        drivers.add(driver);

        return driver;
    }

    public Driver getDriverById(int id) {

        for (Driver driver : drivers) {

            if (driver.getId() == id) {
                return driver;
            }
        }

        return null;
    }

    public void updateAvailability(
            int driverId,
            boolean available) {

        Driver driver = getDriverById(driverId);

        if (driver == null) {
            throw new IllegalArgumentException(
                    "Driver not found."
            );
        }

        driver.setAvailable(available);
    }

    public List<Driver> getAvailableDrivers() {

        List<Driver> availableDrivers =
                new ArrayList<>();

        for (Driver driver : drivers) {

            if (driver.isAvailable()) {
                availableDrivers.add(driver);
            }
        }

        return availableDrivers;
    }

    public List<Driver> getAllDrivers() {
        return new ArrayList<>(drivers);
    }
}