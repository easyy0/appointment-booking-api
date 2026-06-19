# Appointment Booking API

Spring Boot REST API for booking appointments with specialists, managing available time slots, and handling reservations.

## Tech Stack

* Java 21
* Spring Boot 4.1
* Spring Web MVC
* Spring Data JPA
* Hibernate
* PostgreSQL
* Gradle
* JUnit 5
* Mockito
* MockMvc
* Bean Validation

## Project Scope

The goal of the project is to demonstrate common Spring Boot backend concepts including REST APIs, DTOs, validation, service-layer logic, persistence, and testing.

## Running the Application

The application uses PostgreSQL with the following configuration:

```properties
spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5431}/${DB_NAME:appointmentbooking}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

The application can be configured using the following environment variables:
```properties
DB_HOST=localhost
DB_PORT=5431
DB_NAME=appointmentbooking
DB_USERNAME=YOUR_USERNAME
DB_PASSWORD=YOUR_PASSWORD
```

Copy `.env.example` to `.env` and fill in your database credentials. The application imports `.env` automatically if the file exists.

Hibernate schema generation is enabled:

```properties
spring.jpa.hibernate.ddl-auto=create-drop
```

The database schema is recreated on application startup.

Run the application:

```powershell
.\gradlew.bat bootRun
```

Run tests:

```powershell
.\gradlew.bat test
```

Build the project:

```powershell
.\gradlew.bat build
```

Base URL:

```text
http://localhost:8080
```

## Project Structure

```text
pl.kacperzalewski.appointmentbooking
|-- controller
|-- service
|-- repository
|-- entity
|-- dto
|   |-- create
|   |-- update
|   `-- response
|-- mapper
`-- exception
```

Responsibilities:

* Controllers handle HTTP requests and responses.
* Services contain business logic.
* Repositories provide database access through Spring Data JPA.
* DTOs separate the API contract from persistence entities.
* Mappers convert entities to response DTOs.
* Global exception handling provides consistent API error responses.

## API Documentation

Detailed endpoint documentation is available in [docs/api.md](docs/api.md).

## Validation Rules

Input data is validated before business logic is executed.

* Specialist first name, last name, and profession are required.
* Appointment slot specialist id, start time, and end time are required.
* Reservation appointment slot id, client name, and client phone number are required.
* Client phone number must contain 9 to 15 digits and may start with `+`.

## Business Rules

The service layer enforces the main appointment booking rules:

* A specialist must exist before an appointment slot can be created.
* Appointment slots cannot be created in the past.
* Appointment slot end time must be after start time.
* Appointment slots for the same specialist cannot overlap.
* Only slots without reservations are considered available.
* An appointment slot can have only one active reservation.
* Deleting a reservation frees the appointment slot.
* A specialist with existing appointment slots cannot be deleted.

## Error Handling

Errors are returned in a common format:

```json
{
  "code": "RESERVATION_NOT_FOUND",
  "message": "Reservation with id 1 not found"
}
```

Common status codes:

* `400 Bad Request`
* `404 Not Found`
* `409 Conflict`

Example validation error:

```json
{
  "code": "VALIDATION_ERROR",
  "message": "clientNumber: Client phone number must contain 9 to 15 digits and may start with +"
}
```

Example conflict error:

```json
{
  "code": "APPOINTMENT_SLOT_ALREADY_RESERVED",
  "message": "Appointment slot with id 1 is already reserved"
}
```

## Tests

The project contains automated tests covering:

* service layer business logic,
* validation scenarios,
* exception handling,
* controller behavior.

JUnit 5, Mockito, and MockMvc are used for testing.