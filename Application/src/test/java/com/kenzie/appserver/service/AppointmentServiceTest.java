package com.kenzie.appserver.service;

import com.kenzie.appserver.exception.ConflictException;
import com.kenzie.appserver.exception.InvalidInputException;
import com.kenzie.appserver.exception.NotFoundException;
import com.kenzie.appserver.repositories.AppointmentRepository;
import com.kenzie.appserver.repositories.model.AppointmentRecord;
import com.kenzie.appserver.service.model.Appointment;
import com.kenzie.appserver.service.model.Doctor;
import com.kenzie.appserver.service.model.Patient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AppointmentServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2024-06-15T12:00:00Z"), ZoneOffset.UTC);
    private static final Patient PATIENT = new Patient("p1", "Sam", LocalDate.of(2001, 7, 4), "Aetna");
    private static final Doctor ACTIVE_DOCTOR = new Doctor("d1", "Ann", LocalDate.of(1980, 1, 2), true);
    private static final Doctor INACTIVE_DOCTOR = new Doctor("d2", "Bob", LocalDate.of(1975, 5, 5), false);

    private AppointmentRepository repository;
    private PatientService patientService;
    private DoctorService doctorService;
    private AppointmentService service;

    @BeforeEach
    void setUp() {
        repository = mock(AppointmentRepository.class);
        patientService = mock(PatientService.class);
        doctorService = mock(DoctorService.class);
        service = new AppointmentService(repository, patientService, doctorService, CLOCK);

        when(patientService.findById("p1")).thenReturn(Optional.of(PATIENT));
        when(doctorService.findById("d1")).thenReturn(Optional.of(ACTIVE_DOCTOR));
        when(doctorService.findById("d2")).thenReturn(Optional.of(INACTIVE_DOCTOR));
    }

    @Test
    void addNewAppointment_savesValidBooking() {
        Appointment appointment = service.addNewAppointment("p1", "d1", "2024-07-01", "  Checkup ");

        ArgumentCaptor<AppointmentRecord> saved = ArgumentCaptor.forClass(AppointmentRecord.class);
        verify(repository).save(saved.capture());
        assertThat(appointment).isEqualTo(new Appointment("p1", "d1", LocalDate.of(2024, 7, 1), "Checkup"));
        assertThat(saved.getValue().getPatientId()).isEqualTo("p1");
        assertThat(saved.getValue().getDoctorId()).isEqualTo("d1");
        assertThat(saved.getValue().getDate()).isEqualTo("2024-07-01");
        assertThat(saved.getValue().getAppointmentDescription()).isEqualTo("Checkup");
    }

    @Test
    void addNewAppointment_allowsToday() {
        assertThat(service.addNewAppointment("p1", "d1", "06/15/2024", null).date())
                .isEqualTo(LocalDate.of(2024, 6, 15));
    }

    @Test
    void addNewAppointment_rejectsUnknownPatient() {
        when(patientService.findById("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addNewAppointment("ghost", "d1", "2024-07-01", null))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Patient ghost was not found.");
        verify(repository, never()).save(any());
    }

    @Test
    void addNewAppointment_rejectsUnknownDoctor() {
        when(doctorService.findById("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addNewAppointment("p1", "ghost", "2024-07-01", null))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Doctor ghost was not found.");
    }

    @Test
    void addNewAppointment_rejectsInactiveDoctor() {
        assertThatThrownBy(() -> service.addNewAppointment("p1", "d2", "2024-07-01", null))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("not active");
    }

    @Test
    void addNewAppointment_rejectsPastDate() {
        assertThatThrownBy(() -> service.addNewAppointment("p1", "d1", "2024-06-14", null))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("date cannot be in the past.");
    }

    @Test
    void addNewAppointment_rejectsBadDate() {
        assertThatThrownBy(() -> service.addNewAppointment("p1", "d1", "next tuesday", null))
                .isInstanceOf(InvalidInputException.class)
                .hasMessageContaining("date must be a valid date");
    }

    @Test
    void addNewAppointment_doesNotSilentlyOverwriteExistingBooking() {
        when(repository.existsById("p1")).thenReturn(true);

        assertThatThrownBy(() -> service.addNewAppointment("p1", "d1", "2024-07-01", null))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already has an appointment");
        verify(repository, never()).save(any());
    }

    @Test
    void addNewAppointment_requiresIds() {
        assertThatThrownBy(() -> service.addNewAppointment(" ", "d1", "2024-07-01", null))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("patientId is required.");
    }

    @Test
    void findByDoctorId_queriesByDoctorNotByPatientKey() {
        when(repository.findByDoctorId("d1")).thenReturn(List.of(
                record("p2", "d1", "2024-08-01"),
                record("p1", "d1", "2024-07-01")));

        List<Appointment> appointments = service.findByDoctorId("d1");

        assertThat(appointments).extracting(Appointment::patientId).containsExactly("p1", "p2");
        verify(repository, never()).findById(any());
    }

    @Test
    void findAll_sortsSoonestFirst() {
        when(repository.findAll()).thenReturn(List.of(
                record("p1", "d1", "2024-09-01"),
                record("p2", "d1", "2024-07-01")));

        assertThat(service.findAll()).extracting(Appointment::patientId).containsExactly("p2", "p1");
    }

    @Test
    void findByPatientId_mapsRecord() {
        when(repository.findById("p1")).thenReturn(Optional.of(record("p1", "d1", "2024-07-01")));

        assertThat(service.findByPatientId("p1"))
                .contains(new Appointment("p1", "d1", LocalDate.of(2024, 7, 1), null));
    }

    @Test
    void cancelAppointment_deletesExisting() {
        when(repository.existsById("p1")).thenReturn(true);

        service.cancelAppointment("p1");

        verify(repository).deleteById("p1");
    }

    @Test
    void cancelAppointment_throwsWhenNone() {
        when(repository.existsById("p1")).thenReturn(false);

        assertThatThrownBy(() -> service.cancelAppointment("p1")).isInstanceOf(NotFoundException.class);
    }

    private static AppointmentRecord record(String patientId, String doctorId, String date) {
        AppointmentRecord record = new AppointmentRecord();
        record.setPatientId(patientId);
        record.setDoctorId(doctorId);
        record.setDate(date);
        return record;
    }
}
