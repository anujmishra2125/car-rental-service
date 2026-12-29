
# Car Rental Service

## Overview

A full-stack car rental application developed using Java, Spring Boot and React. The application allows users to search for available vehicles, reserve a car, modify an existing reservation and cancel a reservation.

The application is designed using object-oriented principles with a focus on maintainability, separation of concerns and extensibility.

## Technology Stack

### Backend

- Java 21
- Spring Boot 4.1.0
- Spring Data JPA
- Hibernate
- H2 Database
- Maven
- Lombok
- JUnit

### Frontend

- React
- TypeScript
- Vite
- CSS
- ESLint

## Features

- Search available vehicle types for a selected rental period.
- Calculate rental prices based on vehicle-specific pricing rules.
- Display available rental options in ascending order of total price.
- Reserve a single vehicle.
- Modify an existing reservation.
- Cancel an existing reservation.
- Check vehicle availability for overlapping rental periods.
- Persist reservation data across application restarts.
- Input validation and centralized exception handling.

## Pricing Rules

| Vehicle Type | Pricing |
| --- | --- |
| Sedan | $20/day for less than 10 days, otherwise $15/day |
| SUV | $15/day + $0.50 per mile |
| Van | $22/day + 10% cleaning fee on the total rental amount |
| Pickup Truck | $30/day + 10% surcharge if the driver has held a licence for less than 3 years |

## Project Structure

```text
CAR Rental Programme/
├── Backend/
│   └── rental-service/
│       ├── src/
│       ├── .mvn/
│       ├── pom.xml
│       ├── mvnw
│       └── mvnw.cmd
├── UI/
│   └── rental-ui/
│       ├── src/
│       ├── package.json
│       └── package-lock.json
└── README.md
```

## Prerequisites

- JDK 21 or compatible newer version
- Node.js 24 recommended
- npm

Maven installation is not required as the project includes the Maven Wrapper.

## Running the Application

### 1. Start the Backend

Navigate to the backend directory:

```bash
cd Backend/rental-service
```

For macOS/Linux:

```bash
./mvnw spring-boot:run
```

For Windows:

```bash
mvnw.cmd spring-boot:run
```

The backend will be available at:

http://localhost:8080

### 2. Start the Frontend

Open a separate terminal from the project root:

```bash
cd UI/rental-ui
npm ci
npm run dev
```

The frontend will normally be available at:

http://localhost:5173

## REST API Endpoints

| HTTP Method | Endpoint | Description |
| --- | --- | --- |
| POST | /api/reservations/options | Get available rental options |
| POST | /api/reservations | Reserve a car |
| PUT | /api/reservations/{id} | Modify a reservation |
| DELETE | /api/reservations/{id} | Cancel a reservation |

## Sample API Requests

### 1. Get Available Rental Options

POST /api/reservations/options

Request:

```json
{
  "startDate": "2027-01-05",
  "endDate": "2027-01-10",
  "dailyMileage": 40,
  "licenseYears": 2
}
```

Expected response, assuming all vehicle types are available:

```json
[
  {
    "vehicleType": "SEDAN",
    "totalAmount": 100.00
  },
  {
    "vehicleType": "VAN",
    "totalAmount": 121.00
  },
  {
    "vehicleType": "PICKUP_TRUCK",
    "totalAmount": 165.00
  },
  {
    "vehicleType": "SUV",
    "totalAmount": 175.00
  }
]
```

### 2. Reserve a Car

POST /api/reservations

Request:

```json
{
  "vehicleType": "SEDAN",
  "startDate": "2027-01-05",
  "endDate": "2027-01-10",
  "dailyMileage": 40,
  "licenseYears": 2
}
```

The API returns the reservation details, including the reservation ID, assigned vehicle, total amount and reservation status.

### 3. Modify a Reservation

PUT /api/reservations/{id}

Request:

```json
{
  "vehicleType": "SEDAN",
  "startDate": "2027-01-05",
  "endDate": "2027-01-15",
  "dailyMileage": 40,
  "licenseYears": 2
}
```

The application checks the availability of the originally reserved vehicle for the modified rental period and recalculates the total rental amount.

### 4. Cancel a Reservation

DELETE /api/reservations/{id}

The reservation status is updated to CANCELLED, making the vehicle available for future reservations during that rental period.

## Design Decisions

### 1. Layered Architecture

The backend follows a layered architecture to maintain separation of concerns between API handling, business logic and database operations.

```text
React Frontend
      |
      | HTTP / JSON
      v
REST Controller
      |
      v
ReservationService
      |
      v
ReservationServiceImpl
      |
      +----------------------+
      |                      |
      v                      v
PricingService          Repository Layer
      |                      |
      v                      v
Pricing Strategies       H2 Database
```

The responsibilities of each layer are:

- Controller: Handles HTTP requests, input validation and API responses.
- Service: Contains reservation management, availability checks and business logic.
- Strategy: Contains vehicle-specific pricing calculations.
- Repository: Handles database access using Spring Data JPA.
- Entity: Represents persistent domain objects.
- DTO: Defines request and response contracts independently of database entities.
- Exception: Provides centralized exception handling.
- Config: Contains application-level configuration.

This separation makes the application easier to maintain, test and extend.

### 2. Public Service Interface

ReservationService defines the four primary operations required by the application:

- getOptions()
- reserveCar()
- modifyReservation()
- cancelReservation()

The controller depends on the ReservationService interface rather than its concrete implementation.

This keeps the public service contract separate from implementation details.

### 3. Strategy Design Pattern

Each vehicle type has different pricing rules. Instead of maintaining all pricing calculations inside a single method with multiple conditional statements, the application uses the Strategy design pattern.

PricingStrategy defines a common contract for pricing calculations.

The following classes implement this interface:

- SedanPricingStrategy
- SuvPricingStrategy
- VanPricingStrategy
- PickupTruckPricingStrategy

PricingService receives the available strategy implementations through constructor injection and registers them in an EnumMap using VehicleType as the key.

When a rental price is requested, PricingService selects the corresponding strategy and delegates the calculation to it.

This approach keeps vehicle-specific pricing logic independent of reservation management.

It also allows pricing rules to be modified without changing the reservation service.

To introduce a new vehicle type:

1. Add the vehicle type to the VehicleType enum.
2. Implement the PricingStrategy interface for the new vehicle.
3. Register the vehicle inventory and update the frontend options.

The existing reservation workflow and pricing strategy selection logic do not need to be modified.

### 4. Object-Oriented and SOLID Principles

#### Single Responsibility Principle

Each class has a specific responsibility.

ReservationServiceImpl handles reservation management, PricingService selects the appropriate pricing strategy, and individual strategy classes handle vehicle-specific pricing calculations.

#### Open/Closed Principle

The pricing architecture supports extension through additional strategy implementations without modifying existing pricing strategies or the core reservation workflow.

#### Liskov Substitution Principle

All pricing strategy implementations follow the same PricingStrategy contract and can be used through that interface.

#### Interface Segregation Principle

PricingStrategy and ReservationService expose focused contracts relevant to their respective responsibilities.

#### Dependency Inversion Principle

The controller depends on the ReservationService abstraction, and PricingService depends on PricingStrategy implementations through their common interface.

Constructor-based dependency injection is used to reduce coupling and make dependencies explicit.

### 5. Monetary Calculations

BigDecimal is used instead of double for monetary calculations to avoid floating-point precision issues.

The final rental amount is rounded to two decimal places using RoundingMode.HALF_UP.

Pricing calculations are centralized through PricingService to ensure consistent behavior across rental options, reservations and modifications.

### 6. Database Design

The application uses two primary entities:

#### Vehicle

Represents an individual physical vehicle.

- id
- registrationNumber
- vehicleType

#### Reservation

Represents a vehicle reservation.

- id
- vehicle
- startDate
- endDate
- dailyMileage
- licenseYears
- totalAmount
- status

A many-to-one relationship exists between Reservation and Vehicle.

A vehicle can have multiple reservations over different rental periods, while each reservation belongs to a single vehicle.

Vehicle types and reservation statuses are represented using enums and persisted as strings for readability.

### 7. Vehicle Availability Management

Vehicle availability is determined using the requested rental period and existing active reservations.

Two rental periods overlap when:

```text
existingStartDate < requestedEndDate
AND
existingEndDate > requestedStartDate
```

Only reservations with RESERVED status are considered when checking availability.

During modification, the current reservation is excluded from the overlap check to prevent it from conflicting with itself.

The end date is treated as exclusive, allowing another reservation to begin on the same date that an existing reservation ends.

When retrieving rental options, a vehicle type is included only if at least one physical vehicle of that type is available.

The available options are sorted in ascending order of total rental amount.

### 8. Transaction Management and Concurrency

Reservation creation, modification and cancellation are performed within transactional service methods using @Transactional.

Pessimistic write locking is used when retrieving vehicles for reservation operations.

The availability check and reservation update are performed within the same transaction to reduce the risk of concurrent requests reserving the same vehicle for overlapping periods.

Existing reservations are also retrieved with a pessimistic write lock during modification and cancellation.

The current implementation locks vehicles of the relevant vehicle type. This is a straightforward approach for a small inventory, although it can limit concurrency as the inventory grows.

For a larger production system, more granular locking and dedicated concurrency testing would be appropriate.

### 9. Reservation Cancellation

Cancellation is implemented by updating the reservation status to CANCELLED instead of physically deleting the database record.

This approach preserves reservation history and allows cancelled reservations to be excluded from future availability checks.

### 10. Database Selection

H2 was selected because it is lightweight, embedded and does not require an external database installation.

A file-based configuration is used for the application so that reservation data remains available across application restarts.

Spring Data JPA provides an abstraction over database operations, making it possible to migrate to an external relational database with appropriate configuration and database-specific changes.

### 11. Validation and Exception Handling

Jakarta Bean Validation is used to validate mandatory request fields and non-negative numeric values.

Additional business validations are performed in the service layer, including:

- End date must be after the start date.
- Vehicle availability for the requested rental period.
- Reservation existence and status.
- Availability during reservation modification.
- Prevention of vehicle type changes during modification.

Centralized exception handling keeps error handling separate from the main business logic.

### 12. Frontend Design

The React frontend is divided into reusable components:

- RentalForm: Accepts rental dates, estimated daily mileage and licence duration.
- RentalOptions: Displays available vehicle types and calculated rental prices.
- ManageReservation: Handles reservation modification and cancellation.
- App: Coordinates application state, API operations and user notifications.

API communication is maintained in a separate service file, while TypeScript interfaces define the request and response models.

React Hooks are used for local state management. An external state management library is not required for the current application scope.

The frontend also handles loading states, success notifications and error messages.

## Database Configuration

The application uses an embedded file-based H2 database.

Eight vehicles are initialized using data.sql, with two vehicles available for each vehicle type.

The database is stored locally, and reservation data is retained across application restarts.

### H2 Console

URL: http://localhost:8080/h2-console

| Property | Value |
| --- | --- |
| JDBC URL | jdbc:h2:file:./data/carrental |
| Username | sa |
| Password | Leave blank |

The H2 console is enabled for local development and evaluation purposes.

## Testing and Build

### Backend

From the backend directory:

```bash
./mvnw clean verify
```

The project includes a Spring Boot application context test and dedicated unit tests for all four pricing strategies.

The pricing tests cover the following scenarios:

| Vehicle | Scenario | Expected Amount |
| --- | --- | --- |
| Sedan | 5 days | $100 |
| Sedan | 9 days | $180 |
| Sedan | 10 days | $150 |
| SUV | 5 days, 40 miles/day | $175 |
| SUV | 5 days, 0 miles/day | $75 |
| Van | 5 days | $121 |
| Pickup Truck | 5 days, licence held for 2 years | $165 |
| Pickup Truck | 5 days, licence held for 3 years | $150 |

The pricing tests execute independently of Spring Boot and the database.

A separate in-memory H2 configuration is provided for the application context test to isolate it from persistent application data.

### Frontend

From the frontend directory:

```bash
npm run build
npm run lint
```

### Manual Functional Testing

The following operations were manually verified using Postman and the React frontend:

- Retrieve available rental options.
- Reserve a vehicle.
- Modify an existing reservation.
- Cancel an existing reservation.
- Exclude unavailable vehicle types from rental options.
- Restore vehicle availability after cancellation.
- Retain reservation data across application restarts.

## Assumptions

- The rental duration is calculated as the number of days between the start date and end date.
- The end date is exclusive.
- The estimated daily mileage remains constant throughout the rental period.
- Each reservation is associated with a single physical vehicle.
- Two physical vehicles are initially available for each vehicle type.
- Reservation modifications retain the originally reserved vehicle.
- Cancelled reservations are retained for historical reference.
- All rental amounts are calculated in USD.
- Authentication, customer management and payment processing are outside the current application scope.

## Trade-offs and Future Enhancements

The implementation focuses on the core functional requirements while keeping the architecture simple and maintainable.

For a larger production application, the following enhancements could be considered:

- PostgreSQL or another production-grade relational database.
- Database migration management using Flyway or Liquibase.
- More granular vehicle-level locking for improved concurrency.
- Automated reservation integration and concurrency tests.
- Authentication and authorization.
- Customer and payment management.
- Externalized pricing configuration.

These enhancements are not included in the current implementation to avoid introducing unnecessary complexity beyond the assessment requirements.
