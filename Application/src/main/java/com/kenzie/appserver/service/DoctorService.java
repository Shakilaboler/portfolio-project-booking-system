package com.kenzie.appserver.service;

import com.kenzie.appserver.exception.NotFoundException;
import com.kenzie.appserver.repositories.DoctorRepository;
import com.kenzie.appserver.repositories.model.DoctorRecord;
import com.kenzie.appserver.service.model.Doctor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.StreamSupport;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final Clock clock;

    public DoctorService(DoctorRepository doctorRepository, Clock clock) {
        this.doctorRepository = doctorRepository;
        this.clock = clock;
    }

    public Optional<Doctor> findById(String doctorId) {
        if (doctorId == null || doctorId.isBlank()) {
            return Optional.empty();
        }
        return doctorRepository.findById(doctorId).map(DoctorService::toDoctor);
    }

    /** All doctors, sorted by name. */
    public List<Doctor> findAll() {
        return StreamSupport.stream(doctorRepository.findAll().spliterator(), false)
                .map(DoctorService::toDoctor)
                .sorted(Comparator.comparing(Doctor::name, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    /** Creates a doctor with a new id. New doctors are active. */
    public Doctor addNewDoctor(String name, String dob) {
        Doctor doctor = new Doctor(
                UUID.randomUUID().toString(),
                Validation.requireText("name", name),
                Validation.birthDate(dob, clock),
                true);
        doctorRepository.save(toRecord(doctor));
        return doctor;
    }

    /**
     * Updates name and date of birth. The active flag changes only when one is given.
     * Throws NotFoundException when the doctor does not exist.
     */
    public Doctor updateDoctor(String doctorId, String name, String dob, Boolean active) {
        Doctor existing = findById(doctorId)
                .orElseThrow(() -> new NotFoundException("Doctor " + doctorId + " was not found."));
        Doctor updated = new Doctor(
                existing.doctorId(),
                Validation.requireText("name", name),
                Validation.birthDate(dob, clock),
                active == null ? existing.active() : active);
        doctorRepository.save(toRecord(updated));
        return updated;
    }

    /** Deletes a doctor. Throws NotFoundException when the doctor does not exist. */
    public void removeDoctor(String doctorId) {
        if (doctorId == null || !doctorRepository.existsById(doctorId)) {
            throw new NotFoundException("Doctor " + doctorId + " was not found.");
        }
        doctorRepository.deleteById(doctorId);
    }

    private static Doctor toDoctor(DoctorRecord record) {
        return new Doctor(
                record.getDoctorId(),
                record.getName(),
                DateParser.tryParse(record.getDob()).orElse(null),
                record.isActive());
    }

    private static DoctorRecord toRecord(Doctor doctor) {
        DoctorRecord record = new DoctorRecord();
        record.setDoctorId(doctor.doctorId());
        record.setName(doctor.name());
        record.setDob(DateParser.format(doctor.dob()));
        record.setActive(doctor.active());
        return record;
    }
}
