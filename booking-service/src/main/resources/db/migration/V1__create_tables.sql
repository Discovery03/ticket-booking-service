-- Flyway runs each migration file once, in order (V1, V2, ...), and remembers which ones ran.

CREATE TABLE events (
    id    BIGSERIAL PRIMARY KEY,
    name  TEXT NOT NULL
);

CREATE TABLE seats (
    id           BIGSERIAL PRIMARY KEY,
    event_id     BIGINT NOT NULL REFERENCES events(id),
    seat_row     TEXT   NOT NULL,
    seat_number  INT    NOT NULL CHECK (seat_number >= 1),
    price        BIGINT NOT NULL CHECK (price >= 0),
    status       TEXT   NOT NULL DEFAULT 'AVAILABLE' CHECK (status IN ('AVAILABLE', 'BOOKED')),
    booked_by    TEXT,
    UNIQUE (event_id, seat_row, seat_number)
);
