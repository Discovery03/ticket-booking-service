package com.booking.service;

import com.booking.domain.Seat;
import com.booking.domain.SeatStatus;

import java.io.Serializable;

// What the API shows for a seat (no bookedBy: we don't tell everyone who booked what).
// Serializable because the seat list is cached in Redis, which stores bytes.
public record SeatInfo(String seat, long price, SeatStatus status) implements Serializable {

    public static SeatInfo from(Seat s) {
        return new SeatInfo(s.label(), s.getPrice(), s.getStatus());
    }
}
