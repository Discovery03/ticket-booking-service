# Ticket Booking Service

A backend for booking event seats: list events, see the seats, hold a seat while paying, and book it. Two users can never book the same seat.

**Stack:** Java 21 · Spring Boot · PostgreSQL · Redis · Docker Compose

## What each part does

| part | used for |
|---|---|
| **Spring Boot** | the REST API: controllers, validation, error responses |
| **PostgreSQL** (JPA / Hibernate, Flyway) | stores events, seats and who booked what |
| **Redis** | seat holds that expire after 5 minutes, and a cache of seat lists |
| **Docker Compose** | starts the app, PostgreSQL and Redis with one command |

```
  HTTP ──► EventController ──► BookingService ──► SeatRepository ──► PostgreSQL
                                     │
                                     └──► SeatHoldService / cache ──► Redis
```

## How double booking is prevented

Booking is one SQL statement:

```sql
UPDATE seats SET status = 'BOOKED', booked_by = :userId
 WHERE event_id = :eventId AND seat_row = :row AND seat_number = :number
   AND status = 'AVAILABLE';
```

If two users send it at the same moment, PostgreSQL runs them one after the other on that row. The first changes 1 row and gets the seat. The second finds `status = 'BOOKED'`, changes 0 rows, and gets `409 Conflict`. `ConcurrentBookingTest` checks this with 20 users booking the same seat at once.

## API

| method | path | body | success |
|---|---|---|---|
| GET | `/events` | | 200 |
| GET | `/events/{id}` | | 200 |
| GET | `/events/{id}/seats` | | 200 |
| POST | `/events/{id}/holds` | `{"row":"A","number":1,"userId":"alice"}` | 201 |
| POST | `/events/{id}/bookings` | `{"row":"A","number":1,"userId":"alice"}` | 201 |

Errors look like `{"error": "seat A1 already booked"}`: **400** for invalid input, **404** for an unknown event or seat, **409** when the seat is already booked or held by someone else.

## Running

With Docker only:

```bash
cd booking-service
docker compose up --build        # app on http://localhost:8080
```

For development (Java 21 + Docker):

```bash
docker run -d --name booking-pg -e POSTGRES_USER=booking -e POSTGRES_PASSWORD=booking \
  -e POSTGRES_DB=booking -p 5432:5432 postgres:17
docker run -d --name booking-redis -p 6379:6379 redis:7.4
cd booking-service
./mvnw spring-boot:run
```

Try it:

```bash
curl localhost:8080/events/1/seats
curl -X POST localhost:8080/events/1/bookings -H 'Content-Type: application/json' \
     -d '{"row":"A","number":1,"userId":"alice"}'
```

## Tests

```bash
cd booking-service
./mvnw test      # needs Docker: Testcontainers starts a throwaway PostgreSQL and Redis
```
