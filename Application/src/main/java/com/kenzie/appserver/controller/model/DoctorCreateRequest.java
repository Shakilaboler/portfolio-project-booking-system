package com.kenzie.appserver.controller.model;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/** Body for POST /doctor. The server creates the id. */
public record DoctorCreateRequest(
        @NotBlank(message = "name is required.")
        @Size(max = 100, message = "name must be 100 characters or fewer.")
        String name,

        @NotBlank(message = "dob is required.")
        String dob) {
}
