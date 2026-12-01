package com.kenzie.appserver.controller.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kenzie.appserver.service.model.Patient;

import java.time.LocalDate;

/** JSON shape of a patient. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PatientResponse(String patientId, String name, LocalDate dob, String insurance) {

    public static PatientResponse from(Patient patient) {
        return new PatientResponse(patient.patientId(), patient.name(), patient.dob(), patient.insurance());
    }
}
