package com.kenzie.appserver.controller.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kenzie.appserver.service.model.Appointment;

import java.time.LocalDate;

/** JSON shape of an appointment. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AppointmentResponse(String patientId, String doctorId, LocalDate date, String appointmentDescription) {

    public static AppointmentResponse from(Appointment appointment) {
        return new AppointmentResponse(
                appointment.patientId(), appointment.doctorId(), appointment.date(), appointment.description());
    }
}
