package com.airtribe.ridewise.model;

public class Driver {

    private final int id;
    private final String name;
    private final VehicleType vehicleType;

    private Location currentLocation;
    private boolean available;
    private int activeRides;

    public Driver(
            int id,
            String name,
            VehicleType vehicleType,
            Location currentLocation) {

        this.id = id;
        this.name = name;
        this.vehicleType = vehicleType;
        this.currentLocation = currentLocation;
        this.available = true;
        this.activeRides = 0;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public Location getCurrentLocation() {
        return currentLocation;
    }

    public boolean isAvailable() {
        return available;
    }

    public int getActiveRides() {
        return activeRides;
    }

    public void setCurrentLocation(Location currentLocation) {
        this.currentLocation = currentLocation;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void incrementActiveRides() {
        activeRides++;
    }

    public void decrementActiveRides() {
        if (activeRides > 0) {
            activeRides--;
        }
    }

    @Override
    public String toString() {
        return "Driver{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", vehicleType=" + vehicleType +
                ", currentLocation=" + currentLocation +
                ", available=" + available +
                ", activeRides=" + activeRides +
                '}';
    }
}