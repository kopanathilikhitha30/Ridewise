# RideWise - Class Model

## 1. Overview

The RideWise class model is divided into:

* Model classes
* Service classes
* Strategy interfaces and implementations
* Exception classes
* Utility classes

---

## 2. Model Classes

### Rider

Represents a person requesting a ride.

Responsibilities:

* Store rider ID.
* Store rider name.
* Store rider location.
* Allow location updates.

Important attributes:

* `id`
* `name`
* `location`

---

### Driver

Represents a driver who can be assigned to rides.

Responsibilities:

* Store driver information.
* Store vehicle type.
* Store current location.
* Track availability.
* Track active rides.

Important attributes:

* `id`
* `name`
* `vehicleType`
* `currentLocation`
* `available`
* `activeRides`

A newly registered driver starts as:

`available = true`

and:

`activeRides = 0`

---

### Ride

Represents a ride requested by a rider.

Responsibilities:

* Store rider.
* Store assigned driver.
* Store distance.
* Track ride status.
* Store fare receipt.
* Change ride state through controlled operations.

Important attributes:

* `id`
* `rider`
* `driver`
* `distance`
* `status`
* `fareReceipt`

Important operations:

* `assignDriver()`
* `complete()`
* `cancel()`

---

### Location

Represents a geographical location.

Attributes:

* `latitude`
* `longitude`

Validation:

* Latitude must be between `-90` and `90`.
* Longitude must be between `-180` and `180`.

---

### FareReceipt

Represents the fare generated after completing a ride.

Contains:

* Ride ID
* Fare amount
* Generated timestamp

---

### VehicleType

Enum representing supported vehicle types:

* `BIKE`
* `AUTO`
* `CAR`

---

### RideStatus

Enum representing the current state of a ride:

* `REQUESTED`
* `ASSIGNED`
* `COMPLETED`
* `CANCELLED`

---

## 3. Service Classes

### RiderService

Responsible for:

* Registering riders.
* Validating rider registration data.
* Finding riders by ID.
* Returning riders.

---

### DriverService

Responsible for:

* Registering drivers.
* Validating driver registration data.
* Finding drivers by ID.
* Updating driver availability.
* Returning available drivers.
* Returning all drivers.

---

### RideService

Responsible for ride business logic.

Responsibilities:

* Request rides.
* Validate ride requests.
* Prevent multiple active rides for the same rider.
* Retrieve available drivers.
* Delegate driver selection to the matching strategy.
* Assign drivers.
* Complete rides.
* Calculate fares through the fare strategy.
* Cancel rides.
* Maintain ride history.

Dependencies:

* `DriverService`
* `RideMatchingStrategy`
* `FareStrategy`

---

## 4. Strategy Classes

### RideMatchingStrategy

Interface defining the driver matching contract.

```text
findDriver(
    Rider rider,
    List<Driver> drivers,
    VehicleType vehicleType
)
```

---

### NearestDriverStrategy

Implements `RideMatchingStrategy`.

Selects the nearest available driver with the requested vehicle type.

---

### LeastActiveDriverStrategy

Implements `RideMatchingStrategy`.

Selects the available driver with the requested vehicle type who has the fewest active rides.

---

### FareStrategy

Interface defining the fare calculation contract.

---

### DefaultFareStrategy

Implements `FareStrategy`.

Provides the default fare calculation logic.

---

## 5. Exception

### NoDriverAvailableException

Raised when no eligible driver is available for the requested vehicle type.

---

## 6. Utility

### IdGenerator

Generates IDs independently for:

* Riders
* Drivers
* Rides

The counters are maintained separately, so IDs are unique within each entity type.

Example:

```text
Rider ID: 1
Driver ID: 1
Ride ID: 1
```

This is valid because these IDs belong to different entity types.

---

## 7. High-Level Dependency Structure

```text
Main
 |
 +-- RiderService
 |
 +-- DriverService
 |
 +-- RideService
       |
       +-- DriverService
       |
       +-- RideMatchingStrategy
       |       |
       |       +-- NearestDriverStrategy
       |       |
       |       +-- LeastActiveDriverStrategy
       |
       +-- FareStrategy
               |
               +-- DefaultFareStrategy