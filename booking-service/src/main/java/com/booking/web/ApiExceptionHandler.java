package com.booking.web;

import com.booking.domain.SeatUnavailableException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

// When a controller throws an exception, Spring looks here for a method that handles that
// exception type, and sends its return value as the response:  {"error": "..."}
@RestControllerAdvice
public class ApiExceptionHandler {

    public record ApiError(String error) {}

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)                 // 404: no such event / seat
    public ApiError notFound(NoSuchElementException e) {
        return new ApiError(e.getMessage());
    }

    @ExceptionHandler(SeatUnavailableException.class)
    @ResponseStatus(HttpStatus.CONFLICT)                  // 409: already booked, or held by someone else
    public ApiError conflict(SeatUnavailableException e) {
        return new ApiError(e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)               // 400: invalid JSON body
    public ApiError invalid(MethodArgumentNotValidException e) {
        var field = e.getBindingResult().getFieldErrors().get(0);
        return new ApiError(field.getField() + ": " + field.getDefaultMessage());
    }
}
