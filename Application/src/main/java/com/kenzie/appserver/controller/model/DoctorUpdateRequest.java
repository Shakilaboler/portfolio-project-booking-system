package com.kenzie.appserver.controller.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/** Body for PUT /doctor. Leave isActive out to keep the current value. */
public record DoctorUpdateRequest(
        @NotBlank(message = "doctorId is required.")
        String doctorId,

        @NotBlank(message = "name is required.")
        @Size(max = 100, message = "name must be 100 characters or fewer.")
        String name,

        @NotBlank(message = "dob is required.")
        String dob,

        @JsonProperty("isActive")
        Boolean isActive) {
}
