package com.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Sends HTTP requests to the controller (MockMvc: no real network, same code path)
// and checks the status codes and JSON. All tests share one database, so each test uses
// different seats.
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class BookingApiTest {

    @Autowired MockMvc mvc;

    // POST {"row": ..., "number": ..., "userId": ...} to the given path
    private ResultActions send(String path, String row, int number, String userId) throws Exception {
        String json = "{\"row\":\"%s\",\"number\":%d,\"userId\":\"%s\"}".formatted(row, number, userId);
        return mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void listsEventsAndSeats() throws Exception {
        mvc.perform(get("/events/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Coldplay Mumbai"));
        mvc.perform(get("/events/1/seats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].seat").value("A1"));
    }

    @Test
    void secondBookingOfSameSeatIsRejected() throws Exception {
        send("/events/1/bookings", "B", 2, "alice").andExpect(status().isCreated());
        send("/events/1/bookings", "B", 2, "bob")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("seat B2 already booked"));
        // the cached seat list was refreshed after the booking
        mvc.perform(get("/events/1/seats"))
                .andExpect(jsonPath("$[?(@.seat == 'B2')].status").value("BOOKED"));
    }

    @Test
    void heldSeatCanOnlyBeBookedByTheHolder() throws Exception {
        send("/events/2/holds", "A", 1, "carol").andExpect(status().isCreated());
        send("/events/2/holds", "A", 1, "dave").andExpect(status().isConflict());
        send("/events/2/bookings", "A", 1, "dave")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("seat A1 is held by another user"));
        send("/events/2/bookings", "A", 1, "carol").andExpect(status().isCreated());
    }

    @Test
    void notFoundAndBadInput() throws Exception {
        mvc.perform(get("/events/99")).andExpect(status().isNotFound());
        send("/events/1/bookings", "Z", 9, "erin").andExpect(status().isNotFound());
        send("/events/1/bookings", "A", 0, "erin").andExpect(status().isBadRequest());
    }
}
