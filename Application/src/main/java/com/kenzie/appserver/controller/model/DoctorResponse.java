package com.kenzie.appserver.controller.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kenzie.appserver.service.model.Doctor;

import java.time.LocalDate;

/** JSON shape of a doctor. Keeps the original "isActive" field name used by the web pages. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DoctorResponse(
        String doctorId,
        String name,
        LocalDate dob,
        @JsonProperty("isActive") boolean isActive) {

    public static DoctorResponse from(Doctor doctor) {
        return new DoctorResponse(doctor.doctorId(), doctor.name(), doctor.dob(), doctor.active());
    }
}
