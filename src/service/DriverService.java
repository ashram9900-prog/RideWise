package service;

import model.Driver;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DriverService {

    private final Map<String, Driver> drivers = new HashMap<>();

    public Driver registerDriver(String id, String name, String location) {
        if (drivers.containsKey(id)) {
            throw new IllegalArgumentException("Driver already registered with id: " + id);
        }
        Driver driver = new Driver(id, name, location);
        drivers.put(id, driver);
        System.out.println("Registered: " + driver);
        return driver;
    }

    public Driver getDriver(String id) {
        Driver driver = drivers.get(id);
        if (driver == null) {
            throw new IllegalArgumentException("Driver not found: " + id);
        }
        return driver;
    }

    public List<Driver> getAvailableDrivers() {
        return drivers.values().stream()
                .filter(Driver::isAvailable)
                .collect(Collectors.toList());
    }

    public void setDriverAvailability(String driverId, boolean available) {
        getDriver(driverId).setAvailable(available);
    }

    public void incrementCompletedRides(String driverId) {
        getDriver(driverId).incrementCompletedRides();
    }

    public Map<String, Driver> getAllDrivers() {
        return Collections.unmodifiableMap(drivers);
    }
}
