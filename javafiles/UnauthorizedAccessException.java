package com.campus.booking.exception;

/**
 * Thrown when a user attempts to execute an action without sufficient permissions.
 * Owned by Dev2 — Business Logic & Resource Management.
 */
public class UnauthorizedAccessException extends Exception {
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
