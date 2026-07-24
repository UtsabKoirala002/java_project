package com.campus.booking.exception;

/**
 * Thrown when a resource is offline or already booked for a requested slot.
 * Owned by Dev2 — Business Logic & Resource Management.
 */
public class ResourceUnavailableException extends Exception {
    public ResourceUnavailableException(String message) {
        super(message);
    }
}
