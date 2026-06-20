import service.DriverService;
import service.RideService;
import service.RiderService;
import strategy.DefaultFareStrategy;
import strategy.NearestDriverStrategy;
import strategy.PeakHourFareStrategy;

public class Main {
    public static void main(String[] args) {
        RiderService riderService = new RiderService();
        DriverService driverService = new DriverService();
        RideService rideService = new RideService(
                riderService,
                driverService,
                new NearestDriverStrategy(),
                new PeakHourFareStrategy(new DefaultFareStrategy())
        );

        new ConsoleMenu(riderService, driverService, rideService).start();
    }
}
