package com.kenzie.appserver.controller;

import com.kenzie.appserver.controller.model.PatientCreateRequest;
import com.kenzie.appserver.controller.model.PatientResponse;
import com.kenzie.appserver.controller.model.PatientUpdateRequest;
import com.kenzie.appserver.service.PatientService;
import com.kenzie.appserver.service.model.Patient;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/patient")
public class PatientController {

    private final PatientService patientService;

    PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping("/{patientId}")
    public ResponseEntity<PatientResponse> getPatient(@PathVariable String patientId) {
        return patientService.findById(patientId)
                .map(PatientResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/all")
    public ResponseEntity<List<PatientResponse>> getAllPatients() {
        return ResponseEntity.ok(patientService.findAll().stream().map(PatientResponse::from).toList());
    }

    @PostMapping
    public ResponseEntity<PatientResponse> addNewPatient(@Valid @RequestBody PatientCreateRequest request) {
        Patient patient = patientService.addNewPatient(request.name(), request.dob(), request.insurance());
        return ResponseEntity.created(URI.create("/patient/" + patient.patientId()))
                .body(PatientResponse.from(patient));
    }

    @PutMapping
    public ResponseEntity<PatientResponse> updatePatient(@Valid @RequestBody PatientUpdateRequest request) {
        Patient patient = patientService.updatePatient(
                request.patientId(), request.name(), request.dob(), request.insurance());
        return ResponseEntity.ok(PatientResponse.from(patient));
    }
}
