package com.application.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

@WebMvcTest(DistributionUpdates.class)
@AutoConfigureMockMvc(addFilters = false)
public class DistributionUpdatesTest {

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
    void testUpdateDistribution_Zone_Success() throws Exception {
        DistributionRequestDTO request = new DistributionRequestDTO();
        doNothing().when(distributionService).updateDistribution(anyInt(), any(DistributionRequestDTO.class));

        mockMvc.perform(put("/distribution/updates/update-zone/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Distribution updated successfully"));
    }

    @Test
    void testUpdateDistribution_Zone_Error() throws Exception {
        DistributionRequestDTO request = new DistributionRequestDTO();
        doThrow(new RuntimeException("Update failed")).when(distributionService).updateDistribution(anyInt(), any(DistributionRequestDTO.class));

        mockMvc.perform(put("/distribution/updates/update-zone/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Update failed"));
    }

    @Test
    void testUpdateDistribution_Dgm_Success() throws Exception {
        FormSubmissionDTO formDto = new FormSubmissionDTO();
        doNothing().when(applicationService).updateForm(anyInt(), any(FormSubmissionDTO.class));

        mockMvc.perform(put("/distribution/updates/update-dgm/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(formDto)))
                .andExpect(status().isOk())
                .andExpect(content().string("Distribution record updated successfully."));
    }

    @Test
    void testUpdateDistribution_Dgm_Error() throws Exception {
        FormSubmissionDTO formDto = new FormSubmissionDTO();
        doThrow(new RuntimeException("Internal Error")).when(applicationService).updateForm(anyInt(), any(FormSubmissionDTO.class));

        mockMvc.perform(put("/distribution/updates/update-dgm/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(formDto)))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Failed to update distribution: Internal Error"));
    }

    @Test
    void testUpdateDgmToCampusForm_Success() throws Exception {
        DgmToCampusFormDTO formDto = new DgmToCampusFormDTO();
        doNothing().when(dgmService).updateDgmToCampusForm(anyInt(), any(DgmToCampusFormDTO.class));

        mockMvc.perform(put("/distribution/updates/update-campus/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(formDto)))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateDgmToCampusForm_Error() throws Exception {
        DgmToCampusFormDTO formDto = new DgmToCampusFormDTO();
        doThrow(new RuntimeException("Bad Request")).when(dgmService).updateDgmToCampusForm(anyInt(), any(DgmToCampusFormDTO.class));

        mockMvc.perform(put("/distribution/updates/update-campus/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(formDto)))
                .andExpect(status().isBadRequest());
    }
}
