package com.kenzie.appserver.service;

import com.kenzie.appserver.exception.InvalidInputException;

import java.time.Clock;
import java.time.LocalDate;

/** Small input checks shared by the services. */
final class Validation {

    private Validation() {
    }

    static String requireText(String fieldName, String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(fieldName + " is required.");
        }
        return value.trim();
    }

    static String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /** Parses a date of birth and rejects dates in the future. */
    static LocalDate birthDate(String dob, Clock clock) {
        LocalDate date = DateParser.parse("dob", dob);
        if (date.isAfter(LocalDate.now(clock))) {
            throw new InvalidInputException("dob cannot be in the future.");
        }
        return date;
    }
}
