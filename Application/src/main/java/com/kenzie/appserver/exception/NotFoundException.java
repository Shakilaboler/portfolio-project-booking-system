package com.kenzie.appserver.exception;

/** Thrown by the service layer. The API returns HTTP 404 for it. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
