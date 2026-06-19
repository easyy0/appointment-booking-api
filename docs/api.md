## API Endpoints

### Specialists

| Method | Endpoint                | Description               |
| ------ | ----------------------- | ------------------------- |
| POST   | `/api/specialists`      | Create specialist         |
| GET    | `/api/specialists`      | Get paginated specialists |
| GET    | `/api/specialists/{id}` | Get specialist by id      |
| PATCH  | `/api/specialists/{id}` | Partial update            |
| DELETE | `/api/specialists/{id}` | Delete specialist         |

Example request:

```http
POST /api/specialists
Content-Type: application/json
```

```json
{
  "firstName": "Jan",
  "lastName": "Kowalski",
  "profession": "Cardiologist"
}
```

### Appointment Slots

| Method | Endpoint                                          | Description                        |
| ------ | ------------------------------------------------- | ---------------------------------- |
| POST   | `/api/appointment-slots`                          | Create appointment slot            |
| GET    | `/api/appointment-slots/available`                | Get available slots                |
| GET    | `/api/appointment-slots/available?specialistId=1` | Get available slots for specialist |

Example request:

```json
{
  "specialistId": 1,
  "startTime": "2026-06-21T10:00:00",
  "endTime": "2026-06-21T11:00:00"
}
```

### Reservations

| Method | Endpoint                 | Description        |
| ------ | ------------------------ | ------------------ |
| POST   | `/api/reservations`      | Create reservation |
| GET    | `/api/reservations/{id}` | Get reservation    |
| DELETE | `/api/reservations/{id}` | Delete reservation |

Example request:

```json
{
  "appointmentSlotId": 1,
  "clientName": "Jan Kowalski",
  "clientNumber": "000000000"
}
```

Deleting a reservation makes the appointment slot available again.