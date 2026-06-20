package service;

import model.Driver;
import model.FareReceipt;
import model.Ride;
import model.RideStatus;
import model.Rider;
import model.VehicleType;
import strategy.FareStrategy;
import strategy.RideMatchingStrategy;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RideService {

    private final RiderService riderService;
    private final DriverService driverService;
    private final RideMatchingStrategy matchingStrategy;
    private final FareStrategy fareStrategy;

    private final Map<String, Ride> rides = new HashMap<>();
    private int rideCounter = 1;

    public RideService(RiderService riderService,
                       DriverService driverService,
                       RideMatchingStrategy matchingStrategy,
                       FareStrategy fareStrategy) {
        this.riderService = riderService;
        this.driverService = driverService;
        this.matchingStrategy = matchingStrategy;
        this.fareStrategy = fareStrategy;
    }

    /**
     * Request a ride for an existing rider. Automatically matches a driver using
     * the configured RideMatchingStrategy.
     */
    public Ride requestRide(String riderId, double distanceKm, VehicleType vehicleType) {
        Rider rider = riderService.getRider(riderId);

        List<Driver> available = driverService.getAvailableDrivers();
        Driver driver = matchingStrategy.findDriver(rider, available);

        String rideId = "RIDE-" + rideCounter++;
        Ride ride = new Ride(rideId, rider, driver, distanceKm, vehicleType);
        ride.setStatus(RideStatus.ASSIGNED);
        driverService.setDriverAvailability(driver.getId(), false);

        rides.put(rideId, ride);
        System.out.println("Ride created: " + ride);
        return ride;
    }

    /**
     * Complete a ride: updates status, frees the driver, and calculates the fare
     * using the configured FareStrategy. The receipt is stored on the ride.
     */
    public Ride completeRide(String rideId) {
        Ride ride = getRide(rideId);
        ride.setStatus(RideStatus.COMPLETED);
        driverService.setDriverAvailability(ride.getDriver().getId(), true);
        driverService.incrementCompletedRides(ride.getDriver().getId());

        double amount = fareStrategy.calculateFare(ride);
        ride.setFareReceipt(new FareReceipt(rideId, amount));

        System.out.println("Ride " + rideId + " completed. Fare: ₹" + amount);
        return ride;
    }

    /** Mark a ride as CANCELLED and free the driver. */
    public Ride cancelRide(String rideId) {
        return updateStatus(rideId, RideStatus.CANCELLED, true);
    }

    /** Generic status update — use completeRide / cancelRide for terminal states. */
    public Ride updateRideStatus(String rideId, RideStatus newStatus) {
        boolean releaseDriver = (newStatus == RideStatus.COMPLETED || newStatus == RideStatus.CANCELLED);
        return updateStatus(rideId, newStatus, releaseDriver);
    }

    /**
     * Return the fare receipt calculated when the ride was completed.
     */
    public FareReceipt generateFareReceipt(String rideId) {
        Ride ride = getRide(rideId);
        if (ride.getStatus() != RideStatus.COMPLETED || ride.getFareReceipt() == null) {
            throw new IllegalStateException(
                    "Fare receipt is only available for COMPLETED rides. Current status: " + ride.getStatus());
        }
        FareReceipt receipt = ride.getFareReceipt();
        System.out.println("Fare receipt: " + receipt);
        return receipt;
    }

    public Ride getRide(String rideId) {
        Ride ride = rides.get(rideId);
        if (ride == null) {
            throw new IllegalArgumentException("Ride not found: " + rideId);
        }
        return ride;
    }

    public Map<String, Ride> getAllRides() {
        return Collections.unmodifiableMap(rides);
    }

    // --- private helpers ---

    private Ride updateStatus(String rideId, RideStatus newStatus, boolean releaseDriver) {
        Ride ride = getRide(rideId);
        ride.setStatus(newStatus);
        if (releaseDriver) {
            driverService.setDriverAvailability(ride.getDriver().getId(), true);
        }
        System.out.println("Ride " + rideId + " status updated to " + newStatus);
        return ride;
    }
}
