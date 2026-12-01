package com.kenzie.appserver.service.model;

import java.time.LocalDate;

/** An appointment between one patient and one doctor on a given day. */
public record Appointment(String patientId, String doctorId, LocalDate date, String description) {
}
