package strategy;

import model.Driver;
import model.Rider;

import java.util.Comparator;
import java.util.List;

/**
 * Matches the available driver who has completed the fewest rides,
 * distributing workload evenly across the driver pool.
 */
public class LeastActiveDriverStrategy implements RideMatchingStrategy {

    @Override
    public Driver findDriver(Rider rider, List<Driver> drivers) {
        if (drivers.isEmpty()) {
            throw new IllegalStateException("No available drivers for rider: " + rider.getId());
        }
        return drivers.stream()
                .min(Comparator.comparingInt(Driver::getCompletedRides))
                .get();
    }
}
