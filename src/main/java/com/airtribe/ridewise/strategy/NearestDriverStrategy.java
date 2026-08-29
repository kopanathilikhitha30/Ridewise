package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.model.VehicleType;

import java.util.List;

public class NearestDriverStrategy
        implements RideMatchingStrategy {

    @Override
    public Driver findDriver(
            Rider rider,
            List<Driver> drivers,
            VehicleType vehicleType) {

        Driver nearestDriver = null;
        double minimumDistance = Double.MAX_VALUE;

        for (Driver driver : drivers) {

            if (!driver.isAvailable()) {
                continue;
            }

            if (driver.getVehicleType() != vehicleType) {
                continue;
            }

            double distance = calculateDistance(
                    rider.getLocation(),
                    driver.getCurrentLocation()
            );

            if (distance < minimumDistance) {
                minimumDistance = distance;
                nearestDriver = driver;
            }
        }

        return nearestDriver;
    }

    private double calculateDistance(
            Location riderLocation,
            Location driverLocation) {

        double latitudeDifference =
                riderLocation.getLatitude()
                        - driverLocation.getLatitude();

        double longitudeDifference =
                riderLocation.getLongitude()
                        - driverLocation.getLongitude();

        return Math.sqrt(
                latitudeDifference * latitudeDifference
                        + longitudeDifference * longitudeDifference
        );
    }
}