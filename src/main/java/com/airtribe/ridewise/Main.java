package com.airtribe.ridewise;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.service.DriverService;
import com.airtribe.ridewise.service.RideService;
import com.airtribe.ridewise.service.RiderService;
import com.airtribe.ridewise.strategy.DefaultFareStrategy;
import com.airtribe.ridewise.strategy.FareStrategy;
import com.airtribe.ridewise.strategy.NearestDriverStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;

import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner =
            new Scanner(System.in);

    private static final RiderService riderService =
            new RiderService();

    private static final DriverService driverService =
            new DriverService();

    private static final RideMatchingStrategy
            matchingStrategy =
            new NearestDriverStrategy();

    private static final FareStrategy fareStrategy =
            new DefaultFareStrategy();

    private static final RideService rideService =
            new RideService(
                    driverService,
                    matchingStrategy,
                    fareStrategy
            );

    public static void main(String[] args) {

        System.out.println(
                "===================================="
        );

        System.out.println(
                "       Welcome to RideWise"
        );

        System.out.println(
                "===================================="
        );

        displayMenu();

        boolean running = true;

        while (running) {

            int choice =
                    readInt("Enter your choice: ");

            try {

                switch (choice) {

                    case 1:
                        addRider();
                        break;

                    case 2:
                        addDriver();
                        break;

                    case 3:
                        viewAvailableDrivers();
                        break;

                    case 4:
                        requestRide();
                        break;

                    case 5:
                        completeRide();
                        break;

                    case 6:
                        viewRides();
                        break;

                    case 7:
                        running = false;

                        System.out.println();
                        System.out.println(
                                "Thank you for using RideWise!"
                        );

                        break;

                    default:
                        System.out.println(
                                "Invalid choice."
                        );
                }

            } catch (NoDriverAvailableException e) {

                System.out.println(
                        "Error: " + e.getMessage()
                );

            } catch (IllegalArgumentException e) {

                System.out.println(
                        "Invalid input: "
                                + e.getMessage()
                );

            } catch (IllegalStateException e) {

                System.out.println(
                        "Operation failed: "
                                + e.getMessage()
                );
            }

            if (running) {
                System.out.println();
                System.out.println(
                        "------------------------------------"
                );
            }
        }

        scanner.close();
    }

    private static void displayMenu() {

        System.out.println();
        System.out.println("====================================");
        System.out.println("           RIDEWISE MENU");
        System.out.println("====================================");
        System.out.println("1. Add Rider");
        System.out.println("2. Add Driver");
        System.out.println("3. View Available Drivers");
        System.out.println("4. Request Ride");
        System.out.println("5. Complete Ride");
        System.out.println("6. View Rides");
        System.out.println("7. Exit");
        System.out.println("------------------------------------");
        System.out.println(
                "Typical flow: Rider → Driver → Ride → Complete"
        );
        System.out.println("------------------------------------");
    }

    private static void addRider() {

        System.out.println();
        System.out.println("========== ADD RIDER ==========");

        System.out.print("Enter rider name: ");

        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                    "Rider name cannot be empty."
            );
        }

        double latitude =
                readDouble("Enter latitude: ");

        double longitude =
                readDouble("Enter longitude: ");

        Location location =
                new Location(latitude, longitude);

        Rider rider =
                riderService.registerRider(
                        name,
                        location
                );

        System.out.println();
        System.out.println(
                "Rider registered successfully!"
        );

        System.out.println(
                "Rider ID: " + rider.getId()
        );

        System.out.println();
        System.out.println(
                "Next: Add a driver using option 2."
        );
    }

    private static void addDriver() {

        System.out.println();
        System.out.println("========== ADD DRIVER ==========");

        System.out.print("Enter driver name: ");

        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                    "Driver name cannot be empty."
            );
        }

        VehicleType vehicleType = readVehicleType();

        double latitude =
                readDouble("Enter latitude: ");

        double longitude =
                readDouble("Enter longitude: ");

        Location location =
                new Location(latitude, longitude);

        Driver driver =
                driverService.registerDriver(
                        name,
                        vehicleType,
                        location
                );

        System.out.println();
        System.out.println(
                "Driver registered successfully!"
        );

        System.out.println(
                "Driver ID: " + driver.getId()
        );

        System.out.println(
                "Status: AVAILABLE"
        );

        System.out.println();
        System.out.println(
                "Next: View available drivers "
                        + "using option 3 or request a ride."
        );
    }

    private static void viewAvailableDrivers() {

        List<Driver> drivers =
                driverService.getAvailableDrivers();

        if (drivers.isEmpty()) {

            System.out.println(
                    "No drivers available."
            );

            return;
        }

        System.out.println();
        System.out.println(
                "========== AVAILABLE DRIVERS =========="
        );

        for (Driver driver : drivers) {

            System.out.println(
                    "ID: " + driver.getId()
                            + " | Name: "
                            + driver.getName()
                            + " | Vehicle: "
                            + driver.getVehicleType()
                            + " | Location: "
                            + driver.getCurrentLocation()
            );
        }
    }

    private static void requestRide() {

        System.out.println();
        System.out.println("========== REQUEST RIDE ==========");

        int riderId =
                readInt("Enter rider ID: ");

        Rider rider =
                riderService.getRiderById(riderId);

        if (rider == null) {
            throw new IllegalArgumentException(
                    "Rider not found."
            );
        }

        System.out.println();
        System.out.println("Select vehicle type:");

        VehicleType vehicleType =
                readVehicleType();

        double distance =
                readDouble("Enter distance in km: ");

        System.out.println();
        System.out.println(
                "Finding the best available "
                        + vehicleType
                        + " driver..."
        );

        Ride ride =
                rideService.requestRide(
                        rider,
                        vehicleType,
                        distance
                );

        System.out.println();
        System.out.println(
                "Ride booked successfully!"
        );

        System.out.println(
                "Ride ID: " + ride.getId()
        );

        System.out.println(
                "Driver: "
                        + ride.getDriver().getName()
        );

        System.out.println(
                "Vehicle: "
                        + ride.getDriver().getVehicleType()
        );

        System.out.println(
                "Distance: "
                        + ride.getDistance()
                        + " km"
        );

        System.out.println(
                "Status: " + ride.getStatus()
        );

        System.out.println();
        System.out.println(
                "Next: Complete the ride using option 5."
        );
    }

    private static void completeRide() {

        System.out.println();
        System.out.println("========== COMPLETE RIDE ==========");

        int rideId =
                readInt("Enter ride ID: ");

        FareReceipt receipt =
                rideService.completeRide(rideId);

        System.out.println();
        System.out.println(
                "Ride completed successfully!"
        );

        System.out.println(
                "Ride ID: "
                        + receipt.getRideId()
        );

        System.out.println(
                "Status: COMPLETED"
        );

        System.out.println(
                "Fare: ₹"
                        + String.format(
                        "%.2f",
                        receipt.getAmount()
                )
        );

        System.out.println(
                "Generated At: "
                        + receipt.getGeneratedAt()
        );

        System.out.println();
        System.out.println(
                "Next: View the completed ride "
                        + "using option 6."
        );
    }

    private static void viewRides() {

        List<Ride> rides =
                rideService.getAllRides();

        if (rides.isEmpty()) {

            System.out.println(
                    "No rides found."
            );

            return;
        }

        System.out.println();
        System.out.println(
                "========== VIEW RIDES =========="
        );

        for (Ride ride : rides) {

            System.out.println(
                    "--------------------------------"
            );

            System.out.println(
                    "Ride ID: "
                            + ride.getId()
            );

            System.out.println(
                    "Rider: "
                            + ride.getRider().getName()
            );

            System.out.println(
                    "Driver: "
                            + (
                            ride.getDriver() != null
                                    ? ride.getDriver().getName()
                                    : "Not Assigned"
                    )
            );

            System.out.println(
                    "Distance: "
                            + ride.getDistance()
                            + " km"
            );

            System.out.println(
                    "Status: "
                            + ride.getStatus()
            );

            if (ride.getFareReceipt() != null) {

                System.out.println(
                        "Fare: ₹"
                                + String.format(
                                "%.2f",
                                ride.getFareReceipt()
                                        .getAmount()
                        )
                );
            }
        }
    }

    private static VehicleType readVehicleType() {

        while (true) {

            System.out.println();
            System.out.println(
                    "1. BIKE"
            );
            System.out.println(
                    "2. AUTO"
            );
            System.out.println(
                    "3. CAR"
            );

            int choice =
                    readInt(
                            "Select vehicle type: "
                    );

            switch (choice) {

                case 1:
                    return VehicleType.BIKE;

                case 2:
                    return VehicleType.AUTO;

                case 3:
                    return VehicleType.CAR;

                default:
                    System.out.println(
                            "Invalid vehicle type."
                    );
            }
        }
    }

    private static int readInt(String message) {

        while (true) {

            try {

                System.out.print(message);

                String input =
                        scanner.nextLine().trim();

                return Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid integer."
                );
            }
        }
    }

    private static double readDouble(
            String message) {

        while (true) {

            try {

                System.out.print(message);

                String input =
                        scanner.nextLine().trim();

                return Double.parseDouble(input);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid number."
                );
            }
        }
    }
}