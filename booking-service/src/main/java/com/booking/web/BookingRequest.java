package com.booking.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

// JSON body of the hold and booking requests:  {"row":"A","number":1,"userId":"alice"}
// With @Valid in the controller, a bad body is rejected with 400 before our code runs.
public record BookingRequest(
        @NotBlank String row,
        @Min(1)   int number,
        @NotBlank String userId) {
}
