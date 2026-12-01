package com.kenzie.appserver.service;

import com.kenzie.appserver.exception.NotFoundException;
import com.kenzie.appserver.repositories.PatientRepository;
import com.kenzie.appserver.repositories.model.PatientRecord;
import com.kenzie.appserver.service.model.Patient;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.StreamSupport;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final Clock clock;

    public PatientService(PatientRepository patientRepository, Clock clock) {
        this.patientRepository = patientRepository;
        this.clock = clock;
    }

    public Optional<Patient> findById(String patientId) {
        if (patientId == null || patientId.isBlank()) {
            return Optional.empty();
        }
        return patientRepository.findById(patientId).map(PatientService::toPatient);
    }

    /** All patients, sorted by name. */
    public List<Patient> findAll() {
        return StreamSupport.stream(patientRepository.findAll().spliterator(), false)
                .map(PatientService::toPatient)
                .sorted(Comparator.comparing(Patient::name, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    /** Creates a patient with a new id. */
    public Patient addNewPatient(String name, String dob, String insurance) {
        Patient patient = new Patient(
                UUID.randomUUID().toString(),
                Validation.requireText("name", name),
                Validation.birthDate(dob, clock),
                Validation.requireText("insurance", insurance));
        patientRepository.save(toRecord(patient));
        return patient;
    }

    /**
     * Updates a patient. Insurance is kept when it is not given.
     * Throws NotFoundException when the patient does not exist.
     */
    public Patient updatePatient(String patientId, String name, String dob, String insurance) {
        Patient existing = findById(patientId)
                .orElseThrow(() -> new NotFoundException("Patient " + patientId + " was not found."));
        String newInsurance = Validation.trimToNull(insurance);
        Patient updated = new Patient(
                existing.patientId(),
                Validation.requireText("name", name),
                Validation.birthDate(dob, clock),
                newInsurance == null ? existing.insurance() : newInsurance);
        patientRepository.save(toRecord(updated));
        return updated;
    }

    private static Patient toPatient(PatientRecord record) {
        return new Patient(
                record.getPatientId(),
                record.getName(),
                DateParser.tryParse(record.getDob()).orElse(null),
                record.getInsurance());
    }

    private static PatientRecord toRecord(Patient patient) {
        PatientRecord record = new PatientRecord();
        record.setPatientId(patient.patientId());
        record.setName(patient.name());
        record.setDob(DateParser.format(patient.dob()));
        record.setInsurance(patient.insurance());
        return record;
    }
}
