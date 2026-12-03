package com.booking.domain;

import jakarta.persistence.*;

// One row of the `seats` table. Each field maps to the column with the same name in
// snake_case: seatRow -> seat_row, bookedBy -> booked_by, eventId -> event_id.
@Entity
@Table(name = "seats")
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long eventId;
    private String seatRow;
    private int seatNumber;
    private long price;

    @Enumerated(EnumType.STRING)      // stored as the text 'AVAILABLE' / 'BOOKED'
    private SeatStatus status;

    private String bookedBy;

    protected Seat() {}

    public Long getId() { return id; }
    public long getEventId() { return eventId; }
    public String getSeatRow() { return seatRow; }
    public int getSeatNumber() { return seatNumber; }
    public long getPrice() { return price; }
    public SeatStatus getStatus() { return status; }
    public String getBookedBy() { return bookedBy; }

    // "A" + 1 -> "A1"
    public String label() { return seatRow + seatNumber; }
}
