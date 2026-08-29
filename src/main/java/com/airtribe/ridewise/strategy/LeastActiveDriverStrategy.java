package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.model.VehicleType;

import java.util.List;

public class LeastActiveDriverStrategy
        implements RideMatchingStrategy {

    @Override
    public Driver findDriver(
            Rider rider,
            List<Driver> drivers,
            VehicleType vehicleType) {

        Driver selectedDriver = null;

        for (Driver driver : drivers) {

            if (!driver.isAvailable()) {
                continue;
            }

            if (driver.getVehicleType() != vehicleType) {
                continue;
            }

            if (selectedDriver == null
                    || driver.getActiveRides()
                    < selectedDriver.getActiveRides()) {

                selectedDriver = driver;
            }
        }

        return selectedDriver;
    }
}