# Appointment Booking API

REST API for managing specialists, appointment slots, and reservations.

Small Spring Boot backend application for booking appointments with specialists.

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
* Bean Validation

## Running the Application

The application uses PostgreSQL with the following local configuration:

```properties
spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5431}/${DB_NAME:appointmentbooking}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

The defaults are meant for local development only. For a different database setup, provide these environment variables:

```properties
DB_HOST=localhost
DB_PORT=5431
DB_NAME=appointmentbooking
DB_USERNAME=YOUR_USERNAME
DB_PASSWORD=YOUR_PASSWORD
```

An example file is available in `.env.example`. A local `.env` file should not be committed.

Hibernate schema generation is enabled for local development:

```properties
spring.jpa.hibernate.ddl-auto=create-drop
```

The schema is recreated on each application start, so all local data is removed between runs. In a production application this would typically be replaced with Flyway or Liquibase migrations.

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

JUnit 5 and Mockito are used for unit testing.
