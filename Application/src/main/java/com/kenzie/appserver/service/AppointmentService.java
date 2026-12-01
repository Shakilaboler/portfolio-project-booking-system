package com.kenzie.appserver.service;

import com.kenzie.appserver.exception.ConflictException;
import com.kenzie.appserver.exception.InvalidInputException;
import com.kenzie.appserver.exception.NotFoundException;
import com.kenzie.appserver.repositories.AppointmentRepository;
import com.kenzie.appserver.repositories.model.AppointmentRecord;
import com.kenzie.appserver.service.model.Appointment;
import com.kenzie.appserver.service.model.Doctor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

@Service
public class AppointmentService {

    private static final Comparator<Appointment> BY_DATE =
            Comparator.comparing(Appointment::date, Comparator.nullsLast(Comparator.naturalOrder()));

    private final AppointmentRepository appointmentRepository;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final Clock clock;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              PatientService patientService,
                              DoctorService doctorService,
                              Clock clock) {
        this.appointmentRepository = appointmentRepository;
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.clock = clock;
    }

    public Optional<Appointment> findByPatientId(String patientId) {
        if (patientId == null || patientId.isBlank()) {
            return Optional.empty();
        }
        return appointmentRepository.findById(patientId).map(AppointmentService::toAppointment);
    }

    /** All appointments for one doctor, soonest first. */
    public List<Appointment> findByDoctorId(String doctorId) {
        if (doctorId == null || doctorId.isBlank()) {
            return List.of();
        }
        return appointmentRepository.findByDoctorId(doctorId).stream()
                .map(AppointmentService::toAppointment)
                .sorted(BY_DATE)
                .toList();
    }

    /** All appointments, soonest first. */
    public List<Appointment> findAll() {
        return StreamSupport.stream(appointmentRepository.findAll().spliterator(), false)
                .map(AppointmentService::toAppointment)
                .sorted(BY_DATE)
                .toList();
    }

    /**
     * Books an appointment.
     * The patient and doctor must exist. The doctor must be active.
     * The date cannot be in the past. The patient cannot already have an appointment.
     */
    public Appointment addNewAppointment(String patientId, String doctorId, String date, String description) {
        String cleanPatientId = Validation.requireText("patientId", patientId);
        String cleanDoctorId = Validation.requireText("doctorId", doctorId);

        if (patientService.findById(cleanPatientId).isEmpty()) {
            throw new NotFoundException("Patient " + cleanPatientId + " was not found.");
        }
        Doctor doctor = doctorService.findById(cleanDoctorId)
                .orElseThrow(() -> new NotFoundException("Doctor " + cleanDoctorId + " was not found."));
        if (!doctor.active()) {
            throw new ConflictException("Doctor " + cleanDoctorId + " is not active and cannot take appointments.");
        }

        LocalDate appointmentDate = DateParser.parse("date", date);
        if (appointmentDate.isBefore(LocalDate.now(clock))) {
            throw new InvalidInputException("date cannot be in the past.");
        }

        if (appointmentRepository.existsById(cleanPatientId)) {
            throw new ConflictException("Patient " + cleanPatientId
                    + " already has an appointment. Cancel it before booking a new one.");
        }

        Appointment appointment = new Appointment(
                cleanPatientId, cleanDoctorId, appointmentDate, Validation.trimToNull(description));
        appointmentRepository.save(toRecord(appointment));
        return appointment;
    }

    /** Cancels the patient's appointment. Throws NotFoundException when there is none. */
    public void cancelAppointment(String patientId) {
        if (patientId == null || !appointmentRepository.existsById(patientId)) {
            throw new NotFoundException("No appointment found for patient " + patientId + ".");
        }
        appointmentRepository.deleteById(patientId);
    }

    private static Appointment toAppointment(AppointmentRecord record) {
        return new Appointment(
                record.getPatientId(),
                record.getDoctorId(),
                DateParser.tryParse(record.getDate()).orElse(null),
                record.getAppointmentDescription());
    }

    private static AppointmentRecord toRecord(Appointment appointment) {
        AppointmentRecord record = new AppointmentRecord();
        record.setPatientId(appointment.patientId());
        record.setDoctorId(appointment.doctorId());
        record.setDate(DateParser.format(appointment.date()));
        record.setAppointmentDescription(appointment.description());
        return record;
    }
}
