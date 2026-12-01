package com.kenzie.appserver.controller;

import com.kenzie.appserver.controller.model.DoctorCreateRequest;
import com.kenzie.appserver.controller.model.DoctorResponse;
import com.kenzie.appserver.controller.model.DoctorUpdateRequest;
import com.kenzie.appserver.service.DoctorService;
import com.kenzie.appserver.service.model.Doctor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/doctor")
public class DoctorController {

    private final DoctorService doctorService;

    DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping("/{doctorId}")
    public ResponseEntity<DoctorResponse> getDoctor(@PathVariable String doctorId) {
        return doctorService.findById(doctorId)
                .map(DoctorResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/all")
    public ResponseEntity<List<DoctorResponse>> getAllDoctors() {
        return ResponseEntity.ok(doctorService.findAll().stream().map(DoctorResponse::from).toList());
    }

    @PostMapping
    public ResponseEntity<DoctorResponse> addNewDoctor(@Valid @RequestBody DoctorCreateRequest request) {
        Doctor doctor = doctorService.addNewDoctor(request.name(), request.dob());
        return ResponseEntity.created(URI.create("/doctor/" + doctor.doctorId()))
                .body(DoctorResponse.from(doctor));
    }

    @PutMapping
    public ResponseEntity<DoctorResponse> updateDoctor(@Valid @RequestBody DoctorUpdateRequest request) {
        Doctor doctor = doctorService.updateDoctor(
                request.doctorId(), request.name(), request.dob(), request.isActive());
        return ResponseEntity.ok(DoctorResponse.from(doctor));
    }

    @DeleteMapping("/{doctorId}")
    public ResponseEntity<Void> removeDoctor(@PathVariable String doctorId) {
        doctorService.removeDoctor(doctorId);
        return ResponseEntity.noContent().build();
    }
}
