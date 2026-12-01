package com.kenzie.appserver.controller;

import com.kenzie.appserver.exception.ConflictException;
import com.kenzie.appserver.exception.NotFoundException;
import com.kenzie.appserver.service.AppointmentService;
import com.kenzie.appserver.service.model.Appointment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AppointmentController.class)
class AppointmentControllerTest {

    private static final Appointment APPOINTMENT =
            new Appointment("p1", "d1", LocalDate.of(2030, 7, 1), "Checkup");
    private static final String BODY =
            "{\"patientId\":\"p1\",\"doctorId\":\"d1\",\"date\":\"2030-07-01\",\"appointmentDescription\":\"Checkup\"}";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private AppointmentService appointmentService;

    @Test
    void getAppointment_returnsJson() throws Exception {
        when(appointmentService.findByPatientId("p1")).thenReturn(Optional.of(APPOINTMENT));

        mvc.perform(get("/appointment/p1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patientId").value("p1"))
                .andExpect(jsonPath("$.doctorId").value("d1"))
                .andExpect(jsonPath("$.date").value("2030-07-01"))
                .andExpect(jsonPath("$.appointmentDescription").value("Checkup"));
    }

    @Test
    void getAppointment_returns404WhenMissing() throws Exception {
        when(appointmentService.findByPatientId("x")).thenReturn(Optional.empty());

        mvc.perform(get("/appointment/x")).andExpect(status().isNotFound());
    }

    @Test
    void getAllAppointments_returnsList() throws Exception {
        when(appointmentService.findAll()).thenReturn(List.of(APPOINTMENT));

        mvc.perform(get("/appointment/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].patientId").value("p1"));
    }

    @Test
    void getAppointmentsForDoctor_returnsList() throws Exception {
        when(appointmentService.findByDoctorId("d1")).thenReturn(List.of(APPOINTMENT));

        mvc.perform(get("/appointment/doctor/d1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void addNewAppointment_returns201() throws Exception {
        when(appointmentService.addNewAppointment("p1", "d1", "2030-07-01", "Checkup")).thenReturn(APPOINTMENT);

        mvc.perform(post("/appointment").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/appointment/p1"));
    }

    @Test
    void addNewAppointment_returns409WhenAlreadyBooked() throws Exception {
        when(appointmentService.addNewAppointment("p1", "d1", "2030-07-01", "Checkup"))
                .thenThrow(new ConflictException("Patient p1 already has an appointment."));

        mvc.perform(post("/appointment").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Patient p1 already has an appointment."));
    }

    @Test
    void addNewAppointment_returns404ForUnknownDoctor() throws Exception {
        when(appointmentService.addNewAppointment("p1", "d1", "2030-07-01", "Checkup"))
                .thenThrow(new NotFoundException("Doctor d1 was not found."));

        mvc.perform(post("/appointment").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    void addNewAppointment_validatesRequiredFields() throws Exception {
        mvc.perform(post("/appointment").contentType(MediaType.APPLICATION_JSON).content("{\"patientId\":\"p1\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("date is required. doctorId is required."));
    }

    @Test
    void cancelAppointment_returns204() throws Exception {
        mvc.perform(delete("/appointment/p1")).andExpect(status().isNoContent());
    }

    @Test
    void cancelAppointment_returns404WhenNone() throws Exception {
        doThrow(new NotFoundException("No appointment found for patient x.")).when(appointmentService)
                .cancelAppointment("x");

        mvc.perform(delete("/appointment/x")).andExpect(status().isNotFound());
    }
}
