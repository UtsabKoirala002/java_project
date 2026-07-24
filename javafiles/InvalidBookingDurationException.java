package com.campus.booking.exception;

/**
 * Thrown when a booking duration is invalid (e.g. end before start, or exceeds limit).
 * Owned by Dev2 — Business Logic & Resource Management.
 */
public class InvalidBookingDurationException extends Exception {
    public InvalidBookingDurationException(String message) {
        super(message);
    }
}
