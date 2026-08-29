# RideWise - SOLID Principles Reflection

## 1. Single Responsibility Principle (SRP)

A class should have one primary responsibility.

RideWise separates responsibilities across multiple classes.

### RiderService

Responsible for rider registration and rider retrieval.

### DriverService

Responsible for driver registration, availability, and driver retrieval.

### RideService

Responsible for ride-related business logic.

### NearestDriverStrategy

Responsible for nearest-driver selection.

### LeastActiveDriverStrategy

Responsible for least-active-driver selection.

### DefaultFareStrategy

Responsible for fare calculation.

This prevents one large class from handling all application responsibilities.

---

## 2. Open/Closed Principle (OCP)

Software entities should be open for extension but closed for modification.

RideWise uses the Strategy Pattern for driver matching.

```text
RideMatchingStrategy
        |
        +-- NearestDriverStrategy
        |
        +-- LeastActiveDriverStrategy
```

If a new strategy is required, such as:

```text
HighestRatedDriverStrategy
```

it can implement `RideMatchingStrategy`.

`RideService` does not need to be rewritten.

The same principle applies to fare calculation:

```text
FareStrategy
      |
      +-- DefaultFareStrategy
```

A new fare strategy can be added without changing the core ride service.

---

## 3. Liskov Substitution Principle (LSP)

Objects of subclasses or implementations should be usable wherever their abstraction is expected.

`RideService` depends on:

```text
RideMatchingStrategy
```

rather than a concrete strategy.

Therefore either:

```text
NearestDriverStrategy
```

or:

```text
LeastActiveDriverStrategy
```

can be supplied without changing `RideService`.

Both implementations follow the contract defined by the interface.

---

## 4. Interface Segregation Principle (ISP)

Clients should not be forced to depend on methods they do not use.

RideWise uses focused interfaces such as:

```text
RideMatchingStrategy
FareStrategy
```

The interfaces contain only the operations required for their specific responsibilities.

For example, `RideMatchingStrategy` is concerned with selecting a driver and does not contain fare calculation methods.

This keeps interfaces small and focused.

---

## 5. Dependency Inversion Principle (DIP)

High-level modules should depend on abstractions rather than concrete implementations.

`RideService` receives:

```text
RideMatchingStrategy
FareStrategy
```

through its constructor.

Conceptually:

```text
RideService
     |
     +----> RideMatchingStrategy
     |
     +----> FareStrategy
```

Instead of directly creating:

```text
new NearestDriverStrategy()
new DefaultFareStrategy()
```

inside the service, the dependencies are provided from outside.

This makes the service easier to change and test.

---

## 6. Strategy Pattern and SOLID

The Strategy Pattern is the main design pattern used in RideWise.

It allows algorithms to vary independently of the class using them.

Driver matching can vary:

```text
NearestDriverStrategy
LeastActiveDriverStrategy
```

without changing `RideService`.

Fare calculation can also vary through:

```text
FareStrategy
```

This improves extensibility and reduces coupling.

---

## 7. Overall Design Benefit

The application follows a layered structure:

```text
Console / UI
     ↓
Services
     ↓
Strategies
     ↓
Domain Models
```

Each layer has a clear responsibility.

The design therefore remains relatively easy to extend, test, and maintain while avoiding unnecessary complexity.