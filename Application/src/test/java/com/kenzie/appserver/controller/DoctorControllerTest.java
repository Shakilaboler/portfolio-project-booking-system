package com.kenzie.appserver.controller;

import com.kenzie.appserver.exception.InvalidInputException;
import com.kenzie.appserver.exception.NotFoundException;
import com.kenzie.appserver.service.DoctorService;
import com.kenzie.appserver.service.model.Doctor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DoctorController.class)
class DoctorControllerTest {

    private static final Doctor DOCTOR = new Doctor("d1", "Ann Lee", LocalDate.of(1980, 1, 2), true);

    @Autowired
    private MockMvc mvc;

    @MockBean
    private DoctorService doctorService;

    @Test
    void getDoctor_returnsOriginalJsonShape() throws Exception {
        when(doctorService.findById("d1")).thenReturn(Optional.of(DOCTOR));

        mvc.perform(get("/doctor/d1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.doctorId").value("d1"))
                .andExpect(jsonPath("$.name").value("Ann Lee"))
                .andExpect(jsonPath("$.dob").value("1980-01-02"))
                .andExpect(jsonPath("$.isActive").value(true))
                .andExpect(jsonPath("$.active").doesNotExist());
    }

    @Test
    void getDoctor_returns404WhenMissing() throws Exception {
        when(doctorService.findById("x")).thenReturn(Optional.empty());

        mvc.perform(get("/doctor/x")).andExpect(status().isNotFound());
    }

    @Test
    void getAllDoctors_returns200Not201() throws Exception {
        when(doctorService.findAll()).thenReturn(List.of(DOCTOR));

        mvc.perform(get("/doctor/all"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("Location"))
                .andExpect(jsonPath("$[0].doctorId").value("d1"));
    }

    @Test
    void addNewDoctor_returns201WithLocation() throws Exception {
        when(doctorService.addNewDoctor("Ann Lee", "01/02/1980")).thenReturn(DOCTOR);

        mvc.perform(post("/doctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ann Lee\",\"dob\":\"01/02/1980\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/doctor/d1"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    void addNewDoctor_validatesBody() throws Exception {
        mvc.perform(post("/doctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("dob is required. name is required."));
        verify(doctorService, never()).addNewDoctor(any(), any());
    }

    @Test
    void addNewDoctor_reportsBadDateAs400() throws Exception {
        when(doctorService.addNewDoctor("Ann", "soon"))
                .thenThrow(new InvalidInputException("dob must be a valid date."));

        mvc.perform(post("/doctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ann\",\"dob\":\"soon\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("dob must be a valid date."));
    }

    @Test
    void addNewDoctor_rejectsMalformedJson() throws Exception {
        mvc.perform(post("/doctor").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body is missing or is not valid JSON."));
    }

    @Test
    void updateDoctor_passesIsActive() throws Exception {
        Doctor inactive = new Doctor("d1", "Ann Lee", LocalDate.of(1980, 1, 2), false);
        when(doctorService.updateDoctor("d1", "Ann Lee", "1980-01-02", false)).thenReturn(inactive);

        mvc.perform(put("/doctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"doctorId\":\"d1\",\"name\":\"Ann Lee\",\"dob\":\"1980-01-02\",\"isActive\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive").value(false));
    }

    @Test
    void updateDoctor_returns404ForUnknownDoctor() throws Exception {
        when(doctorService.updateDoctor("x", "Ann", "1980-01-02", null))
                .thenThrow(new NotFoundException("Doctor x was not found."));

        mvc.perform(put("/doctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"doctorId\":\"x\",\"name\":\"Ann\",\"dob\":\"1980-01-02\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Doctor x was not found."));
    }

    @Test
    void removeDoctor_returns204() throws Exception {
        mvc.perform(delete("/doctor/d1")).andExpect(status().isNoContent());
        verify(doctorService).removeDoctor("d1");
    }

    @Test
    void removeDoctor_returns404WhenMissing() throws Exception {
        doThrow(new NotFoundException("Doctor x was not found.")).when(doctorService).removeDoctor("x");

        mvc.perform(delete("/doctor/x")).andExpect(status().isNotFound());
    }
}
