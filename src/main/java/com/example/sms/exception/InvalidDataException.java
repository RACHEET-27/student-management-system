package com.example.sms.exception;

/**
 * Thrown when supplied data fails validation rules.
 */
public class InvalidDataException extends RuntimeException {

    public InvalidDataException(String message) {
        super(message);
    }
}
