package com.kenzie.appserver.service.model;

import java.time.LocalDate;

/** A patient. Insurance is free text, for example a provider name or plan number. */
public record Patient(String patientId, String name, LocalDate dob, String insurance) {
}
