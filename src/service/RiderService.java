package service;

import model.Rider;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class RiderService {

    private final Map<String, Rider> riders = new HashMap<>();

    public Rider registerRider(String id, String name, String location) {
        if (riders.containsKey(id)) {
            throw new IllegalArgumentException("Rider already registered with id: " + id);
        }
        Rider rider = new Rider(id, name, location);
        riders.put(id, rider);
        System.out.println("Registered: " + rider);
        return rider;
    }

    public Rider getRider(String id) {
        Rider rider = riders.get(id);
        if (rider == null) {
            throw new IllegalArgumentException("Rider not found: " + id);
        }
        return rider;
    }

    public Map<String, Rider> getAllRiders() {
        return Collections.unmodifiableMap(riders);
    }
}
