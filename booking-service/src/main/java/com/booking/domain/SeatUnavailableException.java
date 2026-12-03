package com.booking.domain;

// The seat is already booked, or held by someone else. The API turns this into HTTP 409.
public class SeatUnavailableException extends RuntimeException {
    public SeatUnavailableException(String message) { super(message); }
}
