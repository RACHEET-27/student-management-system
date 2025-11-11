package com.example.sms.exception;

/**
 * Thrown when a unique constraint is violated or a conflicting state is detected.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
