package com.kenzie.appserver.exception;

/** Thrown by the service layer. The API returns HTTP 409 for it. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
