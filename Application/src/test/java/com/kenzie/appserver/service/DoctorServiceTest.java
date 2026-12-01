package com.kenzie.appserver.service;

import com.kenzie.appserver.exception.InvalidInputException;
import com.kenzie.appserver.exception.NotFoundException;
import com.kenzie.appserver.repositories.DoctorRepository;
import com.kenzie.appserver.repositories.model.DoctorRecord;
import com.kenzie.appserver.service.model.Doctor;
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

class DoctorServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2024-06-15T12:00:00Z"), ZoneOffset.UTC);

    private DoctorRepository repository;
    private DoctorService service;

    @BeforeEach
    void setUp() {
        repository = mock(DoctorRepository.class);
        service = new DoctorService(repository, CLOCK);
    }

    @Test
    void findById_returnsDoctorWhenFound() {
        when(repository.findById("d1")).thenReturn(Optional.of(record("d1", "Ann Lee", "1980-01-02", true)));

        Optional<Doctor> doctor = service.findById("d1");

        assertThat(doctor).contains(new Doctor("d1", "Ann Lee", LocalDate.of(1980, 1, 2), true));
    }

    @Test
    void findById_returnsEmptyWhenMissing() {
        when(repository.findById("nope")).thenReturn(Optional.empty());

        assertThat(service.findById("nope")).isEmpty();
    }

    @Test
    void findById_blankIdDoesNotHitDatabase() {
        assertThat(service.findById(" ")).isEmpty();
        verify(repository, never()).findById(any());
    }

    @Test
    void findById_readsOldUsFormatDates() {
        when(repository.findById("d1")).thenReturn(Optional.of(record("d1", "Ann Lee", "01/02/1980", true)));

        assertThat(service.findById("d1").orElseThrow().dob()).isEqualTo(LocalDate.of(1980, 1, 2));
    }

    @Test
    void findAll_sortsByName() {
        when(repository.findAll()).thenReturn(List.of(
                record("d2", "zed", "1980-01-01", true),
                record("d1", "Amy", "1980-01-01", true)));

        assertThat(service.findAll()).extracting(Doctor::name).containsExactly("Amy", "zed");
    }

    @Test
    void addNewDoctor_createsActiveDoctorWithIsoDate() {
        Doctor doctor = service.addNewDoctor("  Ann Lee ", "01/02/1980");

        ArgumentCaptor<DoctorRecord> saved = ArgumentCaptor.forClass(DoctorRecord.class);
        verify(repository).save(saved.capture());
        assertThat(doctor.doctorId()).isNotBlank();
        assertThat(doctor.active()).isTrue();
        assertThat(saved.getValue().getName()).isEqualTo("Ann Lee");
        assertThat(saved.getValue().getDob()).isEqualTo("1980-01-02");
        assertThat(saved.getValue().getDoctorId()).isEqualTo(doctor.doctorId());
    }

    @Test
    void addNewDoctor_rejectsFutureBirthDate() {
        assertThatThrownBy(() -> service.addNewDoctor("Ann", "2024-06-16"))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("dob cannot be in the future.");
        verify(repository, never()).save(any());
    }

    @Test
    void addNewDoctor_rejectsBlankName() {
        assertThatThrownBy(() -> service.addNewDoctor(" ", "1980-01-01"))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("name is required.");
    }

    @Test
    void updateDoctor_throwsNotFoundInsteadOfNullPointer() {
        when(repository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateDoctor("missing", "Ann", "1980-01-01", true))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Doctor missing was not found.");
    }

    @Test
    void updateDoctor_keepsActiveFlagWhenNotGiven() {
        when(repository.findById("d1")).thenReturn(Optional.of(record("d1", "Ann", "1980-01-01", false)));

        Doctor updated = service.updateDoctor("d1", "Ann B", "1980-01-01", null);

        assertThat(updated.active()).isFalse();
        assertThat(updated.name()).isEqualTo("Ann B");
    }

    @Test
    void updateDoctor_changesActiveFlagWhenGiven() {
        when(repository.findById("d1")).thenReturn(Optional.of(record("d1", "Ann", "1980-01-01", true)));

        Doctor updated = service.updateDoctor("d1", "Ann", "1980-01-01", false);

        assertThat(updated.active()).isFalse();
        verify(repository).save(any(DoctorRecord.class));
    }

    @Test
    void removeDoctor_deletesWhenPresent() {
        when(repository.existsById("d1")).thenReturn(true);

        service.removeDoctor("d1");

        verify(repository).deleteById("d1");
    }

    @Test
    void removeDoctor_throwsNotFoundWhenMissing() {
        when(repository.existsById("d1")).thenReturn(false);

        assertThatThrownBy(() -> service.removeDoctor("d1")).isInstanceOf(NotFoundException.class);
        verify(repository, never()).deleteById(any());
    }

    private static DoctorRecord record(String id, String name, String dob, boolean active) {
        DoctorRecord record = new DoctorRecord();
        record.setDoctorId(id);
        record.setName(name);
        record.setDob(dob);
        record.setActive(active);
        return record;
    }
}
