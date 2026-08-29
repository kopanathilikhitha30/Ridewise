package com.airtribe.ridewise.service;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.RideStatus;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.strategy.FareStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;

public class RideService {

    private final List<Ride> rides = new ArrayList<>();

    private final DriverService driverService;

    private final RideMatchingStrategy rideMatchingStrategy;

    private final FareStrategy fareStrategy;

    public RideService(
            DriverService driverService,
            RideMatchingStrategy rideMatchingStrategy,
            FareStrategy fareStrategy) {

        this.driverService = driverService;
        this.rideMatchingStrategy =
                rideMatchingStrategy;
        this.fareStrategy = fareStrategy;
    }

    public Ride requestRide(
            Rider rider,
            VehicleType vehicleType,
            double distance) {

        if (rider == null) {
            throw new IllegalArgumentException(
                    "Rider cannot be null."
            );
        }

        if (vehicleType == null) {
            throw new IllegalArgumentException(
                    "Vehicle type cannot be null."
            );
        }

        if (distance <= 0) {
            throw new IllegalArgumentException(
                    "Distance must be greater than zero."
            );
        }

        // A rider can have only one active ride
        // at a time.
        for (Ride existingRide : rides) {

            if (existingRide.getRider().getId()
                    == rider.getId()
                    && (existingRide.getStatus()
                    == RideStatus.REQUESTED
                    || existingRide.getStatus()
                    == RideStatus.ASSIGNED)) {

                throw new IllegalStateException(
                        "Rider already has an active ride. "
                                + "Please complete or cancel the "
                                + "existing ride first."
                );
            }
        }

        Ride ride = new Ride(
                IdGenerator.nextRideId(),
                rider,
                distance
        );

        List<Driver> availableDrivers =
                driverService.getAvailableDrivers();

        Driver driver =
                rideMatchingStrategy.findDriver(
                        rider,
                        availableDrivers,
                        vehicleType
                );

        if (driver == null) {
            throw new NoDriverAvailableException(
                    "No available "
                            + vehicleType
                            + " driver found."
            );
        }

        ride.assignDriver(driver);

        driver.setAvailable(false);
        driver.incrementActiveRides();

        rides.add(ride);

        return ride;
    }

    public FareReceipt completeRide(int rideId) {

        Ride ride = getRideById(rideId);

        if (ride == null) {
            throw new IllegalArgumentException(
                    "Ride not found."
            );
        }

        if (ride.getStatus() != RideStatus.ASSIGNED) {
            throw new IllegalStateException(
                    "Only an assigned ride can be completed."
            );
        }

        double fare =
                fareStrategy.calculateFare(ride);

        FareReceipt receipt =
                new FareReceipt(
                        ride.getId(),
                        fare
                );

        ride.complete(receipt);

        Driver driver = ride.getDriver();

        driver.setAvailable(true);
        driver.decrementActiveRides();

        return receipt;
    }

    public void cancelRide(int rideId) {

        Ride ride = getRideById(rideId);

        if (ride == null) {
            throw new IllegalArgumentException(
                    "Ride not found."
            );
        }

        if (ride.getStatus() != RideStatus.REQUESTED
                && ride.getStatus() != RideStatus.ASSIGNED) {

            throw new IllegalStateException(
                    "Ride cannot be cancelled."
            );
        }

        Driver driver = ride.getDriver();

        if (driver != null) {
            driver.setAvailable(true);
            driver.decrementActiveRides();
        }

        ride.cancel();
    }

    public Ride getRideById(int rideId) {

        for (Ride ride : rides) {

            if (ride.getId() == rideId) {
                return ride;
            }
        }

        return null;
    }

    public List<Ride> getAllRides() {
        return new ArrayList<>(rides);
    }
}