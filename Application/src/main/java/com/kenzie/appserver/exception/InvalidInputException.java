package com.kenzie.appserver.exception;

/** Thrown by the service layer. The API returns HTTP 400 for it. */
public class InvalidInputException extends RuntimeException {
    public InvalidInputException(String message) {
        super(message);
    }
}
