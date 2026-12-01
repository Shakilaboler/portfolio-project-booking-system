package com.kenzie.appserver.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kenzie.appserver.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** End-to-end flow: create a doctor and a patient, book, reject a double booking, cancel. */
@IntegrationTest
class BookingFlowIntegrationTest {

    @Autowired
    private MockMvc mvc;

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void bookAndCancelAppointment() throws Exception {
        String doctorId = idFrom(postJson("/doctor", "{\"name\":\"Ann Lee\",\"dob\":\"01/02/1980\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dob").value("1980-01-02"))
                .andExpect(jsonPath("$.isActive").value(true)), "doctorId");

        String patientId = idFrom(postJson("/patient", "{\"name\":\"Sam\",\"dob\":\"2001-07-04\",\"insurance\":\"Aetna\"}")
                .andExpect(status().isCreated()), "patientId");

        String tomorrow = LocalDate.now().plusDays(1).toString();
        String booking = "{\"patientId\":\"" + patientId + "\",\"doctorId\":\"" + doctorId
                + "\",\"date\":\"" + tomorrow + "\",\"appointmentDescription\":\"Checkup\"}";

        postJson("/appointment", booking).andExpect(status().isCreated());
        postJson("/appointment", booking).andExpect(status().isConflict());

        mvc.perform(get("/appointment/{id}", patientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.doctorId").value(doctorId))
                .andExpect(jsonPath("$.date").value(tomorrow));

        mvc.perform(get("/appointment/doctor/{id}", doctorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].patientId").value(patientId));

        mvc.perform(delete("/appointment/{id}", patientId)).andExpect(status().isNoContent());
        mvc.perform(get("/appointment/{id}", patientId)).andExpect(status().isNotFound());
    }

    @Test
    void deactivatedDoctorCannotTakeAppointments() throws Exception {
        String doctorId = idFrom(postJson("/doctor", "{\"name\":\"Bob\",\"dob\":\"1975-05-05\"}"), "doctorId");
        String patientId = idFrom(postJson("/patient", "{\"name\":\"Kim\",\"dob\":\"1999-09-09\",\"insurance\":\"None\"}"),
                "patientId");

        mvc.perform(put("/doctor").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"doctorId\":\"" + doctorId + "\",\"name\":\"Bob\",\"dob\":\"1975-05-05\",\"isActive\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive").value(false));

        postJson("/appointment", "{\"patientId\":\"" + patientId + "\",\"doctorId\":\"" + doctorId
                + "\",\"date\":\"" + LocalDate.now().plusDays(3) + "\"}")
                .andExpect(status().isConflict());
    }

    @Test
    void unknownIdsReturn404() throws Exception {
        mvc.perform(get("/doctor/does-not-exist")).andExpect(status().isNotFound());
        mvc.perform(delete("/doctor/does-not-exist")).andExpect(status().isNotFound());
        mvc.perform(put("/patient").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"patientId\":\"does-not-exist\",\"name\":\"X\",\"dob\":\"2000-01-01\"}"))
                .andExpect(status().isNotFound());
    }

    private ResultActions postJson(String path, String body) throws Exception {
        return mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String idFrom(ResultActions result, String field) throws Exception {
        JsonNode json = mapper.readTree(result.andReturn().getResponse().getContentAsString());
        return json.get(field).asText();
    }
}
