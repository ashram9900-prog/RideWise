import model.FareReceipt;
import model.Ride;
import model.VehicleType;
import service.DriverService;
import service.RideService;
import service.RiderService;

import java.util.Scanner;

public class ConsoleMenu {

    private final RiderService riderService;
    private final DriverService driverService;
    private final RideService rideService;
    private final Scanner scanner;

    public ConsoleMenu(RiderService riderService, DriverService driverService, RideService rideService) {
        this.riderService = riderService;
        this.driverService = driverService;
        this.rideService = rideService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> addRider();
                case 2 -> addDriver();
                case 3 -> viewAvailableDrivers();
                case 4 -> viewAllRiders();
                case 5 -> requestRide();
                case 6 -> completeRide();
                case 7 -> viewRides();
                case 8 -> running = false;
                default -> System.out.println("Invalid option. Please enter 1-8.");
            }
        }
        System.out.println("Goodbye!");
    }

    // ── Menu options ──────────────────────────────────────────────────────────

    private void addRider() {
        String id = readString("Rider ID: ");
        String name = readString("Name: ");
        String location = readString("Location: ");
        try {
            riderService.registerRider(id, name, location);
            System.out.println("Rider registered successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void addDriver() {
        String id = readString("Driver ID: ");
        String name = readString("Name: ");
        String location = readString("Location: ");
        try {
            driverService.registerDriver(id, name, location);
            System.out.println("Driver registered successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewAvailableDrivers() {
        var drivers = driverService.getAvailableDrivers();
        if (drivers.isEmpty()) {
            System.out.println("No available drivers.");
        } else {
            System.out.println("Available drivers:");
            drivers.forEach(d -> System.out.println("  " + d));
        }
    }

    private void viewAllRiders() {
        var riders = riderService.getAllRiders();
        if (riders.isEmpty()) {
            System.out.println("No riders registered.");
        } else {
            System.out.println("All riders:");
            riders.values().forEach(r -> System.out.println("  " + r));
        }
    }

    private void requestRide() {
        String riderId = readString("Rider ID: ");
        double distance = readDouble("Distance (km): ");
        VehicleType vehicleType = readVehicleType();
        try {
            Ride ride = rideService.requestRide(riderId, distance, vehicleType);
            System.out.println("Ride requested: " + ride.getId()
                    + " | Driver: " + ride.getDriver().getName());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void completeRide() {
        String rideId = readString("Ride ID: ");
        try {
            Ride ride = rideService.completeRide(rideId);
            FareReceipt receipt = rideService.generateFareReceipt(ride.getId());
            System.out.printf("Ride completed. Fare: ₹%.2f%n", receipt.getAmount());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewRides() {
        var rides = rideService.getAllRides();
        if (rides.isEmpty()) {
            System.out.println("No rides found.");
        } else {
            System.out.println("All rides:");
            rides.values().forEach(r -> System.out.println("  " + r));
        }
    }

    // ── Input helpers ─────────────────────────────────────────────────────────

    private void printMenu() {
        System.out.println();
        System.out.println("=== RideWise ===");
        System.out.println("1. Add Rider");
        System.out.println("2. Add Driver");
        System.out.println("3. View Available Drivers");
        System.out.println("4. View All Riders");
        System.out.println("5. Request Ride");
        System.out.println("6. Complete Ride");
        System.out.println("7. View Rides");
        System.out.println("8. Exit");
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim();
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (value > 0) return value;
                System.out.println("Distance must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private VehicleType readVehicleType() {
        while (true) {
            System.out.print("Vehicle type (BIKE / AUTO / CAR): ");
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                return VehicleType.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid vehicle type. Enter BIKE, AUTO, or CAR.");
            }
        }
    }
}
