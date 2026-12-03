package com.booking.service;

import com.booking.domain.Event;
import com.booking.domain.Seat;
import com.booking.domain.SeatStatus;
import com.booking.domain.SeatUnavailableException;
import com.booking.repository.EventRepository;
import com.booking.repository.SeatRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

// The business logic. The controller calls this; this calls Postgres (repositories) and Redis.
@Service
public class BookingService {

    private final EventRepository events;
    private final SeatRepository seats;
    private final SeatHoldService holds;

    public BookingService(EventRepository events, SeatRepository seats, SeatHoldService holds) {
        this.events = events;
        this.seats = seats;
        this.holds = holds;
    }

    public List<Event> listEvents() {
        return events.findAll(Sort.by("id"));
    }

    public Event getEvent(long eventId) {
        return events.findById(eventId)
                .orElseThrow(() -> new NoSuchElementException("no event " + eventId));
    }

    // Cached in Redis: the first call for an event runs the SELECT and stores the result under
    // the key "seats::<eventId>". Later calls get the stored copy without touching Postgres.
    @Cacheable(cacheNames = "seats", key = "#eventId")
    public List<SeatInfo> listSeats(long eventId) {
        getEvent(eventId);   // 404 if the event doesn't exist
        return seats.findByEventIdOrderBySeatRowAscSeatNumberAsc(eventId).stream()
                .map(SeatInfo::from)
                .toList();
    }

    // Reserve a seat for this user for a few minutes, so nobody else can book it while they pay.
    public void hold(long eventId, String row, int number, String userId) {
        Seat seat = findSeat(eventId, row, number);
        if (seat.getStatus() == SeatStatus.BOOKED) {
            throw new SeatUnavailableException("seat " + seat.label() + " already booked");
        }
        if (!holds.hold(eventId, seat.label(), userId)) {
            throw new SeatUnavailableException("seat " + seat.label() + " is held by another user");
        }
    }

    // @CacheEvict: after a successful booking, delete this event's cached seat list,
    // so the next listSeats() reads the new status from Postgres.
    @CacheEvict(cacheNames = "seats", key = "#eventId")
    public void book(long eventId, String row, int number, String userId) {
        String label = row + number;

        // 1. Someone else is holding this seat -> refuse.
        String holder = holds.holder(eventId, label);
        if (holder != null && !holder.equals(userId)) {
            throw new SeatUnavailableException("seat " + label + " is held by another user");
        }

        // 2. Book it in Postgres, only if it's still available (one atomic UPDATE).
        int changed = seats.bookIfAvailable(eventId, row, number, userId);
        if (changed == 0) {
            findSeat(eventId, row, number);   // 404 if the seat doesn't exist at all
            throw new SeatUnavailableException("seat " + label + " already booked");
        }

        // 3. The hold has done its job.
        holds.release(eventId, label);
    }

    private Seat findSeat(long eventId, String row, int number) {
        return seats.findByEventIdAndSeatRowAndSeatNumber(eventId, row, number)
                .orElseThrow(() -> new NoSuchElementException("no seat " + row + number + " in event " + eventId));
    }
}
