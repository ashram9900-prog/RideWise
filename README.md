# RideWise

A console-based ride-hailing simulation built in Java. Riders request rides, drivers are matched automatically, and fares are calculated on completion — all driven by swappable strategy implementations.

---

## Features

- Register riders and drivers
- Match drivers to riders using pluggable matching strategies
- Calculate fares using pluggable fare strategies (with optional peak-hour surcharge)
- Complete and track rides via an interactive console menu

---

## Project Structure

```
src/
├── Main.java                          # Entry point — wires services and launches menu
├── ConsoleMenu.java                   # Interactive console menu
│
├── model/
│   ├── Rider.java                     # Rider entity
│   ├── Driver.java                    # Driver entity (tracks availability, completed rides)
│   ├── Ride.java                      # Ride entity (links rider, driver, fare receipt)
│   ├── FareReceipt.java               # Immutable receipt generated on ride completion
│   ├── VehicleType.java               # Enum: BIKE, AUTO, CAR
│   └── RideStatus.java                # Enum: REQUESTED, ASSIGNED, COMPLETED, CANCELLED, ...
│
├── service/
│   ├── RiderService.java              # Register riders, look up by ID
│   ├── DriverService.java             # Register drivers, manage availability, list available
│   └── RideService.java               # Request ride, assign driver, calculate fare, complete ride
│
└── strategy/
    ├── RideMatchingStrategy.java      # Interface: findDriver(Rider, List<Driver>)
    ├── NearestDriverStrategy.java     # Matches driver in same location; falls back to first available
    ├── LeastActiveDriverStrategy.java # Matches driver with fewest completed rides
    ├── FareStrategy.java              # Interface: calculateFare(Ride)
    ├── DefaultFareStrategy.java       # Base fare + per-km rate by vehicle type
    └── PeakHourFareStrategy.java      # Decorator — applies 1.5× multiplier during peak hours
```

---

## How to Run

**Requirements:** Java 16+ (uses records and switch expressions)

```bash
# From the project root
javac -d out src/model/*.java src/strategy/*.java src/service/*.java src/*.java
java -cp out Main
```

---

## Console Menu

```
=== RideWise ===
1. Add Rider
2. Add Driver
3. View Available Drivers
4. View All Riders
5. Request Ride
6. Complete Ride
7. View Rides
8. Exit
```

**Sample session:**

```
1  → Add Rider       : ID=R1, Name=Alice, Location=Koramangala
2  → Add Driver      : ID=D1, Name=Ravi,  Location=Koramangala
4  → Request Ride    : Rider=R1, Distance=8, Vehicle=CAR
5  → Complete Ride   : Ride=RIDE-1  →  Fare: ₹116.00
6  → View Rides      : lists all rides with status
```

---

## Fare Calculation

| Vehicle | Base Fare | Per km | Example (8 km) |
|---------|-----------|--------|----------------|
| BIKE    | ₹10       | ₹5     | ₹50            |
| AUTO    | ₹15       | ₹8     | ₹79            |
| CAR     | ₹20       | ₹12    | ₹116           |

**Peak-hour surcharge (×1.5):** 07:00–10:00 and 17:00–20:00

Fare is calculated automatically when a ride is completed.

---

## Extending the System

**Add a new matching strategy:**
```java
public class HighestRatedDriverStrategy implements RideMatchingStrategy {
    @Override
    public Driver findDriver(Rider rider, List<Driver> drivers) { ... }
}
```
Pass it to `RideService` in `Main.java` — no other code changes needed.

**Add a new fare strategy:**
```java
public class NightSurgeFareStrategy implements FareStrategy {
    @Override
    public double calculateFare(Ride ride) { ... }
}
```
`PeakHourFareStrategy` wraps any `FareStrategy`, so strategies can be stacked:
```java
new PeakHourFareStrategy(new NightSurgeFareStrategy(new DefaultFareStrategy()))
```

**Add a new vehicle type:**  
Add the enum value to `VehicleType` and one entry to the `RATES` map in `DefaultFareStrategy` — the formula never changes.

---

## Design Principles

| Principle | How it's applied |
|-----------|-----------------|
| **Strategy Pattern** | `RideMatchingStrategy` and `FareStrategy` are injected into `RideService` — swap implementations without touching service code |
| **Open/Closed** | New strategies and vehicle types are added by extension, not modification |
| **Dependency Inversion** | `RideService` depends on interfaces, never on concrete strategy classes |
| **Low Coupling** | Driver state is mutated only through `DriverService`; `ConsoleMenu` calls service methods only |
