package com.application.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.application.dto.DgmToCampusFormDTO;
import com.application.dto.DistributionRequestDTO;
import com.application.dto.FormSubmissionDTO;
import com.application.service.CampusService;
import com.application.service.DgmService;
import com.application.service.ZoneService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(DistributionPosts.class)
@AutoConfigureMockMvc(addFilters = false)
public class DistributionPostsTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ZoneService distributionService;

    @MockBean
    private DgmService applicationService;

    @MockBean
    private CampusService dgmService;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
    }

    @Test
    void testSaveDistribution_Success() throws Exception {
        DistributionRequestDTO request = new DistributionRequestDTO();
        doNothing().when(distributionService).saveDistribution(any(DistributionRequestDTO.class));

        mockMvc.perform(post("/distribution/posts/zone-save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Distribution saved successfully!"));
    }

    @Test
    void testSaveDistribution_Error() throws Exception {
        DistributionRequestDTO request = new DistributionRequestDTO();
        doThrow(new RuntimeException("Database error")).when(distributionService).saveDistribution(any(DistributionRequestDTO.class));

        mockMvc.perform(post("/distribution/posts/zone-save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Failed to save distribution: Database error"));
    }

    @Test
    void testSubmitForm_DgmSave_Success() throws Exception {
        FormSubmissionDTO formDto = new FormSubmissionDTO();
        doNothing().when(applicationService).submitForm(any(FormSubmissionDTO.class));

        mockMvc.perform(post("/distribution/posts/dgm-save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(formDto)))
                .andExpect(status().isOk())
                .andExpect(content().string("Form submitted successfully!"));
    }

    @Test
    void testSubmitForm_DgmSave_Error() throws Exception {
        FormSubmissionDTO formDto = new FormSubmissionDTO();
        doThrow(new RuntimeException("Submission failed")).when(applicationService).submitForm(any(FormSubmissionDTO.class));

        mockMvc.perform(post("/distribution/posts/dgm-save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(formDto)))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Submission failed"));
    }

    @Test
    void testSubmitForm_CampusSave_Success() throws Exception {
        DgmToCampusFormDTO formDto = new DgmToCampusFormDTO();
        doNothing().when(dgmService).submitDgmToCampusForm(any(DgmToCampusFormDTO.class));

        mockMvc.perform(post("/distribution/posts/campus-save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(formDto)))
                .andExpect(status().isOk())
                .andExpect(content().string("DGM distribution saved successfully!"));
    }

    @Test
    void testSubmitForm_CampusSave_Error() throws Exception {
        DgmToCampusFormDTO formDto = new DgmToCampusFormDTO();
        doThrow(new RuntimeException("Campus save failed")).when(dgmService).submitDgmToCampusForm(any(DgmToCampusFormDTO.class));

        mockMvc.perform(post("/distribution/posts/campus-save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(formDto)))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Campus save failed"));
    }
}
