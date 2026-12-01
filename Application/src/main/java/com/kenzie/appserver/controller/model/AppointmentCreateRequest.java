package com.kenzie.appserver.controller.model;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/** Body for POST /appointment. */
public record AppointmentCreateRequest(
        @NotBlank(message = "patientId is required.")
        String patientId,

        @NotBlank(message = "doctorId is required.")
        String doctorId,

        @NotBlank(message = "date is required.")
        String date,

        @Size(max = 500, message = "appointmentDescription must be 500 characters or fewer.")
        String appointmentDescription) {
}
