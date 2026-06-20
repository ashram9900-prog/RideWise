package strategy;

import model.Ride;

import java.time.LocalTime;

/**
 * Peak-hour surcharge on top of the default fare.
 *
 * Peak windows: 07:00–10:00 and 17:00–20:00.
 * Fare during peak = DefaultFareStrategy fare × PEAK_MULTIPLIER.
 */
public class PeakHourFareStrategy implements FareStrategy {

    private static final double PEAK_MULTIPLIER = 1.5;
    private static final LocalTime MORNING_START = LocalTime.of(7, 0);
    private static final LocalTime MORNING_END   = LocalTime.of(10, 0);
    private static final LocalTime EVENING_START = LocalTime.of(17, 0);
    private static final LocalTime EVENING_END   = LocalTime.of(20, 0);

    private final FareStrategy base;

    public PeakHourFareStrategy(FareStrategy base) {
        this.base = base;
    }

    @Override
    public double calculateFare(Ride ride) {
        double fare = base.calculateFare(ride);
        return isPeakHour(LocalTime.now()) ? fare * PEAK_MULTIPLIER : fare;
    }

    private boolean isPeakHour(LocalTime time) {
        return isBetween(time, MORNING_START, MORNING_END)
                || isBetween(time, EVENING_START, EVENING_END);
    }

    private boolean isBetween(LocalTime time, LocalTime start, LocalTime end) {
        return !time.isBefore(start) && time.isBefore(end);
    }
}
