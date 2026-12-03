package com.booking.web;

import com.booking.domain.Event;
import com.booking.service.BookingService;
import com.booking.service.SeatInfo;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Turns HTTP requests into calls to BookingService, and the results into JSON.
@RestController
@RequestMapping("/events")
public class EventController {

    private final BookingService bookingService;

    public EventController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // GET /events
    @GetMapping
    public List<Event> listEvents() {
        return bookingService.listEvents();
    }

    // GET /events/1
    @GetMapping("/{id}")
    public Event getEvent(@PathVariable long id) {
        return bookingService.getEvent(id);
    }

    // GET /events/1/seats
    @GetMapping("/{id}/seats")
    public List<SeatInfo> listSeats(@PathVariable long id) {
        return bookingService.listSeats(id);
    }

    // POST /events/1/holds    {"row":"A","number":1,"userId":"alice"}   -> 201
    @PostMapping("/{id}/holds")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingRequest hold(@PathVariable long id, @Valid @RequestBody BookingRequest req) {
        bookingService.hold(id, req.row(), req.number(), req.userId());
        return req;
    }

    // POST /events/1/bookings {"row":"A","number":1,"userId":"alice"}   -> 201
    @PostMapping("/{id}/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingRequest book(@PathVariable long id, @Valid @RequestBody BookingRequest req) {
        bookingService.book(id, req.row(), req.number(), req.userId());
        return req;
    }
}
