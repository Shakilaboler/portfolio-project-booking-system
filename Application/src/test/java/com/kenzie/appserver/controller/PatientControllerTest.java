package com.kenzie.appserver.controller;

import com.kenzie.appserver.exception.NotFoundException;
import com.kenzie.appserver.service.PatientService;
import com.kenzie.appserver.service.model.Patient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PatientController.class)
class PatientControllerTest {

    private static final Patient PATIENT = new Patient("p1", "Sam", LocalDate.of(2001, 7, 4), "Aetna");

    @Autowired
    private MockMvc mvc;

    @MockBean
    private PatientService patientService;

    @Test
    void getPatient_returnsJson() throws Exception {
        when(patientService.findById("p1")).thenReturn(Optional.of(PATIENT));

        mvc.perform(get("/patient/p1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patientId").value("p1"))
                .andExpect(jsonPath("$.dob").value("2001-07-04"))
                .andExpect(jsonPath("$.insurance").value("Aetna"));
    }

    @Test
    void getPatient_returns404WhenMissing() throws Exception {
        when(patientService.findById("x")).thenReturn(Optional.empty());

        mvc.perform(get("/patient/x")).andExpect(status().isNotFound());
    }

    @Test
    void getAllPatients_returnsList() throws Exception {
        when(patientService.findAll()).thenReturn(List.of(PATIENT));

        mvc.perform(get("/patient/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Sam"));
    }

    @Test
    void addNewPatient_returns201() throws Exception {
        when(patientService.addNewPatient("Sam", "2001-07-04", "Aetna")).thenReturn(PATIENT);

        mvc.perform(post("/patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Sam\",\"dob\":\"2001-07-04\",\"insurance\":\"Aetna\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/patient/p1"));
    }

    @Test
    void addNewPatient_requiresInsurance() throws Exception {
        mvc.perform(post("/patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Sam\",\"dob\":\"2001-07-04\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("insurance is required."));
    }

    @Test
    void updatePatient_returns404ForUnknownPatient() throws Exception {
        when(patientService.updatePatient("x", "Sam", "2001-07-04", null))
                .thenThrow(new NotFoundException("Patient x was not found."));

        mvc.perform(put("/patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"patientId\":\"x\",\"name\":\"Sam\",\"dob\":\"2001-07-04\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Patient x was not found."));
    }
}
