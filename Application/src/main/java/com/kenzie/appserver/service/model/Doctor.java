package com.kenzie.appserver.service.model;

import java.time.LocalDate;

/** A doctor. New doctors start active. */
public record Doctor(String doctorId, String name, LocalDate dob, boolean active) {
}
