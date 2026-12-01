package com.kenzie.appserver.service;

import com.kenzie.appserver.exception.InvalidInputException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Optional;

/**
 * Parses the dates the web pages send.
 * Accepts ISO dates (2024-03-15) and US dates (03/15/2024).
 * Impossible dates such as 2023-02-30 are rejected.
 */
public final class DateParser {

    private static final DateTimeFormatter US_FORMAT =
            DateTimeFormatter.ofPattern("MM/dd/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private DateParser() {
    }

    /** Parses user input. Throws InvalidInputException with a clear message when it is not a date. */
    public static LocalDate parse(String fieldName, String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(fieldName + " is required.");
        }
        return tryParse(value).orElseThrow(() -> new InvalidInputException(
                fieldName + " must be a valid date in YYYY-MM-DD or MM/DD/YYYY format. Got: \""
                        + value.trim() + "\"."));
    }

    /** Parses a stored value. Returns empty for blank or unreadable data instead of failing. */
    public static Optional<LocalDate> tryParse(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        String trimmed = value.trim();
        try {
            return Optional.of(LocalDate.parse(trimmed));
        } catch (DateTimeParseException ignored) {
            // Not ISO. Try the US format next.
        }
        try {
            return Optional.of(LocalDate.parse(trimmed, US_FORMAT));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    /** Formats a date for storage as an ISO-8601 string, or null. */
    public static String format(LocalDate date) {
        return date == null ? null : date.toString();
    }
}
