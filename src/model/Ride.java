package model;

public class Ride {
    private String id;
    private Rider rider;
    private Driver driver;
    private double distance;
    private VehicleType vehicleType;
    private RideStatus status;
    private FareReceipt fareReceipt;

    public Ride(String id, Rider rider, Driver driver, double distance, VehicleType vehicleType) {
        this.id = id;
        this.rider = rider;
        this.driver = driver;
        this.distance = distance;
        this.vehicleType = vehicleType;
        this.status = RideStatus.REQUESTED;
    }

    public String getId() { return id; }
    public Rider getRider() { return rider; }
    public Driver getDriver() { return driver; }
    public double getDistance() { return distance; }
    public VehicleType getVehicleType() { return vehicleType; }
    public RideStatus getStatus() { return status; }
    public FareReceipt getFareReceipt() { return fareReceipt; }

    public void setStatus(RideStatus status) { this.status = status; }
    public void setFareReceipt(FareReceipt fareReceipt) { this.fareReceipt = fareReceipt; }

    @Override
    public String toString() {
        return "Ride{id='" + id + "', rider=" + rider.getName() + ", driver=" + driver.getName()
                + ", distance=" + distance + ", vehicleType=" + vehicleType + ", status=" + status + "}";
    }
}
