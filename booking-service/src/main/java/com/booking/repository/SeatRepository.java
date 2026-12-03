package com.booking.repository;

import com.booking.domain.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    // Spring writes the SQL from the method name:
    //   SELECT * FROM seats WHERE event_id = ? ORDER BY seat_row, seat_number
    List<Seat> findByEventIdOrderBySeatRowAscSeatNumberAsc(long eventId);

    //   SELECT * FROM seats WHERE event_id = ? AND seat_row = ? AND seat_number = ?
    Optional<Seat> findByEventIdAndSeatRowAndSeatNumber(long eventId, String seatRow, int seatNumber);

    // Book the seat ONLY IF it is still available, in one SQL statement.
    // Returns how many rows changed: 1 = you got the seat, 0 = someone else already has it.
    // Postgres runs each UPDATE on a row one at a time, so when two users try at the same
    // moment, the second one sees status = 'BOOKED' and changes 0 rows. No double booking.
    @Transactional
    @Modifying
    @Query(value = """
            UPDATE seats
               SET status = 'BOOKED', booked_by = :userId
             WHERE event_id = :eventId AND seat_row = :row AND seat_number = :number
               AND status = 'AVAILABLE'
            """, nativeQuery = true)
    int bookIfAvailable(long eventId, String row, int number, String userId);
}
