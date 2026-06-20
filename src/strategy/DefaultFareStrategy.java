package strategy;

import model.Ride;
import model.VehicleType;

import java.util.EnumMap;
import java.util.Map;

/**
 * Standard fare: base charge + per-km rate, differentiated by vehicle type.
 *
 * To add a new vehicle type, insert one entry into RATES — the formula never changes.
 *
 * BIKE : ₹10 base + ₹5/km
 * AUTO : ₹15 base + ₹8/km
 * CAR  : ₹20 base + ₹12/km
 */
public class DefaultFareStrategy implements FareStrategy {

    private record FareConfig(double baseFare, double perKmRate) {}

    private static final Map<VehicleType, FareConfig> RATES = new EnumMap<>(VehicleType.class);
    static {
        RATES.put(VehicleType.BIKE, new FareConfig(10.0,  5.0));
        RATES.put(VehicleType.AUTO, new FareConfig(15.0,  8.0));
        RATES.put(VehicleType.CAR,  new FareConfig(20.0, 12.0));
    }

    @Override
    public double calculateFare(Ride ride) {
        FareConfig cfg = RATES.getOrDefault(ride.getVehicleType(), RATES.get(VehicleType.CAR));
        return cfg.baseFare() + cfg.perKmRate() * ride.getDistance();
    }
}
