package com.booking;

import com.booking.domain.SeatUnavailableException;
import com.booking.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

// 20 users try to book the same seat at the same moment. Exactly one must succeed.
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class ConcurrentBookingTest {

    @Autowired BookingService bookingService;

    @Test
    void onlyOneUserGetsTheSeat() throws Exception {
        int users = 20;
        ExecutorService pool = Executors.newFixedThreadPool(users);
        CountDownLatch start = new CountDownLatch(1);   // holds every thread until we say go
        AtomicInteger booked = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();

        for (int i = 0; i < users; i++) {
            String userId = "user" + i;
            pool.submit(() -> {
                start.await();
                try {
                    bookingService.book(1, "A", 1, userId);
                    booked.incrementAndGet();
                } catch (SeatUnavailableException e) {
                    rejected.incrementAndGet();
                }
                return null;
            });
        }
        start.countDown();                               // go!
        pool.shutdown();
        assertThat(pool.awaitTermination(30, TimeUnit.SECONDS)).isTrue();

        assertThat(booked.get()).isEqualTo(1);
        assertThat(rejected.get()).isEqualTo(users - 1);
    }
}
