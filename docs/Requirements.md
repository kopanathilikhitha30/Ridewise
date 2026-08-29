# RideWise - Requirements

## 1. Overview

RideWise is a console-based ride booking system that allows riders to request rides and drivers to be matched based on vehicle type and driver selection strategy.

The system demonstrates object-oriented design, SOLID principles, Strategy Pattern, service-layer business logic, exception handling, and in-memory data management.

---

## 2. Functional Requirements

### 2.1 Rider Management

The system should allow a rider to:

* Register with a name.
* Provide their current latitude and longitude.
* Receive a unique rider ID.
* Retrieve a rider using the rider ID.

### 2.2 Driver Management

The system should allow a driver to:

* Register with a name.
* Select a vehicle type.
* Provide their current latitude and longitude.
* Receive a unique driver ID.
* Have an initial availability status of `AVAILABLE`.
* Maintain the number of active rides.
* Become unavailable when assigned to a ride.
* Become available again when the ride is completed or cancelled.

Supported vehicle types:

* BIKE
* AUTO
* CAR

### 2.3 Ride Request

A rider should be able to request a ride by providing:

* Rider ID
* Vehicle type
* Distance in kilometres

The system should:

1. Validate the rider.
2. Validate the requested vehicle type.
3. Validate the distance.
4. Ensure the rider does not already have an active ride.
5. Find an available driver matching the requested vehicle type.
6. Assign the driver to the ride.
7. Mark the driver unavailable.
8. Increment the driver's active ride count.
9. Create and store the ride.

### 2.4 Driver Matching

The system supports different driver matching strategies through the `RideMatchingStrategy` interface.

#### Nearest Driver Strategy

Selects the available driver with the requested vehicle type who is geographically closest to the rider.

#### Least Active Driver Strategy

Selects the available driver with the requested vehicle type who has the fewest active rides.

The matching strategy can be changed without modifying `RideService`.

### 2.5 Ride Completion

A ride can be completed only when its status is `ASSIGNED`.

On completion:

* Fare is calculated.
* A fare receipt is generated.
* Ride status becomes `COMPLETED`.
* The driver becomes available.
* The driver's active ride count is decremented.

### 2.6 Ride Cancellation

A ride can be cancelled only when its status is:

* `REQUESTED`, or
* `ASSIGNED`

When a driver has been assigned, cancellation makes the driver available again and decrements the driver's active ride count.

### 2.7 Ride History

The system should allow all rides to be viewed.

For each ride, the system displays relevant information such as:

* Ride ID
* Rider
* Driver
* Distance
* Status
* Fare, when available

---

## 3. Validation and Error Handling

### Rider Validation

* Rider name cannot be null or empty.
* Rider location cannot be null.
* A non-existing rider ID cannot be used to request a ride.

### Driver Validation

* Driver name cannot be null or empty.
* Vehicle type cannot be null.
* Driver location cannot be null.
* A non-existing driver ID cannot be used for availability updates.

### Location Validation

Latitude must be within:

`-90 <= latitude <= 90`

Longitude must be within:

`-180 <= longitude <= 180`

The boundary values `-90`, `90`, `-180`, and `180` are valid.

### Ride Validation

* Rider cannot be null.
* Vehicle type cannot be null.
* Distance must be greater than zero.
* A rider cannot have more than one active ride.
* A ride must exist before it can be completed or cancelled.
* Only an assigned ride can be completed.
* Only a requested or assigned ride can be cancelled.
* A driver must be available and have the requested vehicle type to be assigned.

### Driver Availability

A driver assigned to an active ride becomes unavailable.

A driver becomes available again after:

* Ride completion
* Ride cancellation

---

## 4. Ride Status

A ride can have the following states:

* `REQUESTED`
* `ASSIGNED`
* `COMPLETED`
* `CANCELLED`

Typical flow:

`REQUESTED → ASSIGNED → COMPLETED`

Cancellation may occur from:

`REQUESTED → CANCELLED`

or:

`ASSIGNED → CANCELLED`

---

## 5. Non-Functional Requirements

### Maintainability

Business logic is separated into services, domain models, and strategies.

### Extensibility

New driver matching strategies can be introduced by implementing `RideMatchingStrategy`.

New fare calculation strategies can be introduced by implementing `FareStrategy`.

### Testability

Core business rules are implemented in service classes rather than directly in the console UI.

### Simplicity

The current implementation uses in-memory collections and does not require a database.

---

## 6. Assumptions

* Rider IDs, driver IDs, and ride IDs are unique within their respective entity types.
* Duplicate rider or driver names are allowed.
* The system currently operates in memory.
* Distance entered for a ride represents the ride distance in kilometres.
* If multiple eligible drivers are equally close, the first eligible driver encountered by the matching strategy is selected.
* The system currently supports a single ride request at a time through the console application.
