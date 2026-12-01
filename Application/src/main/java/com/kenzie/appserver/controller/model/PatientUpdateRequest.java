package com.kenzie.appserver.controller.model;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/** Body for PUT /patient. Leave insurance out to keep the current value. */
public record PatientUpdateRequest(
        @NotBlank(message = "patientId is required.")
        String patientId,

        @NotBlank(message = "name is required.")
        @Size(max = 100, message = "name must be 100 characters or fewer.")
        String name,

        @NotBlank(message = "dob is required.")
        String dob,

        @Size(max = 100, message = "insurance must be 100 characters or fewer.")
        String insurance) {
}
