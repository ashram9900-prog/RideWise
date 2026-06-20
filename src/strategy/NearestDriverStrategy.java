package strategy;

import model.Driver;
import model.Rider;

import java.util.List;

/**
 * Matches the driver whose location matches the rider's location (case-insensitive).
 * Falls back to the first available driver if no location match is found.
 */
public class NearestDriverStrategy implements RideMatchingStrategy {

    @Override
    public Driver findDriver(Rider rider, List<Driver> drivers) {
        if (drivers.isEmpty()) {
            throw new IllegalStateException("No available drivers for rider: " + rider.getId());
        }
        return drivers.stream()
                .filter(d -> d.getCurrentLocation().equalsIgnoreCase(rider.getLocation()))
                .findFirst()
                .orElse(drivers.get(0));
    }
}
