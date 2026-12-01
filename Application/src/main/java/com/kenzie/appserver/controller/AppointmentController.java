package com.kenzie.appserver.controller;

import com.kenzie.appserver.controller.model.AppointmentCreateRequest;
import com.kenzie.appserver.controller.model.AppointmentResponse;
import com.kenzie.appserver.service.AppointmentService;
import com.kenzie.appserver.service.model.Appointment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    private final AppointmentService appointmentService;

    AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping("/{patientId}")
    public ResponseEntity<AppointmentResponse> getAppointment(@PathVariable String patientId) {
        return appointmentService.findByPatientId(patientId)
                .map(AppointmentResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/all")
    public ResponseEntity<List<AppointmentResponse>> getAllAppointments() {
        return ResponseEntity.ok(toResponses(appointmentService.findAll()));
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentResponse>> getAppointmentsForDoctor(@PathVariable String doctorId) {
        return ResponseEntity.ok(toResponses(appointmentService.findByDoctorId(doctorId)));
    }

    @PostMapping
    public ResponseEntity<AppointmentResponse> addNewAppointment(@Valid @RequestBody AppointmentCreateRequest request) {
        Appointment appointment = appointmentService.addNewAppointment(
                request.patientId(), request.doctorId(), request.date(), request.appointmentDescription());
        return ResponseEntity.created(URI.create("/appointment/" + appointment.patientId()))
                .body(AppointmentResponse.from(appointment));
    }

    @DeleteMapping("/{patientId}")
    public ResponseEntity<Void> cancelAppointment(@PathVariable String patientId) {
        appointmentService.cancelAppointment(patientId);
        return ResponseEntity.noContent().build();
    }

    private static List<AppointmentResponse> toResponses(List<Appointment> appointments) {
        return appointments.stream().map(AppointmentResponse::from).toList();
    }
}
