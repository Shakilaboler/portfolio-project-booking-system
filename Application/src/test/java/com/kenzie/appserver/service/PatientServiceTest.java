package com.kenzie.appserver.service;

import com.kenzie.appserver.exception.InvalidInputException;
import com.kenzie.appserver.exception.NotFoundException;
import com.kenzie.appserver.repositories.PatientRepository;
import com.kenzie.appserver.repositories.model.PatientRecord;
import com.kenzie.appserver.service.model.Patient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PatientServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2024-06-15T12:00:00Z"), ZoneOffset.UTC);

    private PatientRepository repository;
    private PatientService service;

    @BeforeEach
    void setUp() {
        repository = mock(PatientRepository.class);
        service = new PatientService(repository, CLOCK);
    }

    @Test
    void findById_returnsPatientWhenFound() {
        when(repository.findById("p1")).thenReturn(Optional.of(record("p1", "Sam", "2001-07-04", "Aetna")));

        assertThat(service.findById("p1"))
                .contains(new Patient("p1", "Sam", LocalDate.of(2001, 7, 4), "Aetna"));
    }

    @Test
    void findById_returnsEmptyWhenMissing() {
        when(repository.findById("p1")).thenReturn(Optional.empty());

        assertThat(service.findById("p1")).isEmpty();
    }

    @Test
    void findById_badStoredDateBecomesNullInsteadOfCrashing() {
        when(repository.findById("p1")).thenReturn(Optional.of(record("p1", "Sam", "garbage", "Aetna")));

        assertThat(service.findById("p1").orElseThrow().dob()).isNull();
    }

    @Test
    void addNewPatient_savesTrimmedValuesAndIsoDate() {
        Patient patient = service.addNewPatient(" Sam ", "07/04/2001", " Aetna ");

        ArgumentCaptor<PatientRecord> saved = ArgumentCaptor.forClass(PatientRecord.class);
        verify(repository).save(saved.capture());
        assertThat(patient.patientId()).isNotBlank();
        assertThat(saved.getValue().getName()).isEqualTo("Sam");
        assertThat(saved.getValue().getDob()).isEqualTo("2001-07-04");
        assertThat(saved.getValue().getInsurance()).isEqualTo("Aetna");
    }

    @Test
    void addNewPatient_givesEachPatientADifferentId() {
        Patient first = service.addNewPatient("Sam", "2001-07-04", "Aetna");
        Patient second = service.addNewPatient("Sam", "2001-07-04", "Aetna");

        assertThat(first.patientId()).isNotEqualTo(second.patientId());
    }

    @Test
    void addNewPatient_rejectsBadDate() {
        assertThatThrownBy(() -> service.addNewPatient("Sam", "2001-02-30", "Aetna"))
                .isInstanceOf(InvalidInputException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void addNewPatient_acceptsBirthDateOfToday() {
        assertThat(service.addNewPatient("Baby", "2024-06-15", "Aetna").dob()).isEqualTo(LocalDate.of(2024, 6, 15));
    }

    @Test
    void updatePatient_returnsNotFoundForUnknownPatient() {
        when(repository.findById("p1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updatePatient("p1", "Sam", "2001-07-04", "Aetna"))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Patient p1 was not found.");
        verify(repository, never()).save(any());
    }

    @Test
    void updatePatient_keepsInsuranceWhenNotGiven() {
        when(repository.findById("p1")).thenReturn(Optional.of(record("p1", "Sam", "2001-07-04", "Aetna")));

        Patient updated = service.updatePatient("p1", "Samuel", "2001-07-04", null);

        assertThat(updated.insurance()).isEqualTo("Aetna");
        assertThat(updated.name()).isEqualTo("Samuel");
    }

    private static PatientRecord record(String id, String name, String dob, String insurance) {
        PatientRecord record = new PatientRecord();
        record.setPatientId(id);
        record.setName(name);
        record.setDob(dob);
        record.setInsurance(insurance);
        return record;
    }
}
