# RideWise - Object Relationships

## 1. Rider and Location

A `Rider` has a `Location`.

Relationship:

`Rider → Location`

A rider's location is used during driver matching.

---

## 2. Driver and Location

A `Driver` has a current `Location`.

Relationship:

`Driver → Location`

The driver's current location is used to determine proximity to the rider.

---

## 3. Rider and Ride

A `Ride` belongs to a `Rider`.

Relationship:

`Rider → Ride`

A rider may have multiple rides over time, but only one active ride at a time.

Example:

```text
Rider 1
 |
 +-- Ride 1 → COMPLETED
 |
 +-- Ride 2 → COMPLETED
 |
 +-- Ride 3 → ASSIGNED
```

Ride 3 is currently active, so another ride cannot be requested until Ride 3 is completed or cancelled.

---

## 4. Ride and Driver

A `Ride` may have a `Driver`.

Relationship:

`Ride → Driver`

Before driver assignment:

```text
Ride → Driver = null
```

After assignment:

```text
Ride → Driver 1
```

When a ride is completed or cancelled, the driver becomes available again.

---

## 5. Ride and FareReceipt

A completed `Ride` has a `FareReceipt`.

Relationship:

`Ride → FareReceipt`

Before completion:

```text
Ride → FareReceipt = null
```

After completion:

```text
Ride
 |
 +-- FareReceipt
```

The receipt contains the calculated fare and generated timestamp.

---

## 6. RideService Dependencies

`RideService` depends on three collaborators:

```text
RideService
 |
 +-- DriverService
 |
 +-- RideMatchingStrategy
 |
 +-- FareStrategy
```

### DriverService

Provides available drivers and manages driver state.

### RideMatchingStrategy

Determines which eligible driver should be selected.

### FareStrategy

Determines the fare after a ride is completed.

---

## 7. Strategy Relationship

`RideMatchingStrategy` is an interface.

It has multiple implementations:

```text
             RideMatchingStrategy
                    |
          +---------+---------+
          |                   |
          ↓                   ↓
NearestDriverStrategy   LeastActiveDriverStrategy
```

This allows `RideService` to work with different matching algorithms without knowing their implementation details.

---

## 8. Fare Strategy Relationship

The fare calculation follows the same Strategy Pattern:

```text
             FareStrategy
                  |
                  ↓
        DefaultFareStrategy
```

Additional fare strategies can be introduced without modifying the ride service.

---

## 9. Main Application Relationships

`Main` acts as the console/application entry point.

It coordinates user input and invokes services.

```text
Main
 |
 +-- RiderService
 |
 +-- DriverService
 |
 +-- RideService
```

`Main` should not contain core ride business rules.

Business rules remain inside the service and domain layers.

---

## 10. Ride Lifecycle

The relationships can be viewed through the ride lifecycle:

```text
Rider
  |
  | requests
  ↓
Ride (REQUESTED)
  |
  | matching strategy
  ↓
Driver
  |
  | assigned
  ↓
Ride (ASSIGNED)
  |
  +----------------+
  |                |
  ↓                ↓
Complete          Cancel
  |                |
  ↓                ↓
COMPLETED        CANCELLED
  |                |
  ↓                ↓
Driver           Driver
AVAILABLE        AVAILABLE
