package com.application.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.application.dto.RateItemDTO;
import com.application.dto.RateResponseDTO;
import com.application.dto.RateSectionDTO;
import com.application.service.UserAppSoldService;

@ExtendWith(MockitoExtension.class)
public class UserAppSoldControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserAppSoldService userAppSoldService;

    @InjectMocks
    private UserAppSoldController userAppSoldController;

    private RateResponseDTO sampleRateResponse;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userAppSoldController).build();

        List<RateItemDTO> items = Arrays.asList(new RateItemDTO("Zone A", 85.0));
        sampleRateResponse = new RateResponseDTO(
            "zone",
            "DISTRIBUTE_ZONE",
            new RateSectionDTO("Drop Rated", items),
            new RateSectionDTO("Top Rated", items)
        );
    }

    // ─── GET /api/performance/top_drop_rate ───────────────────────────────────

    @Test
    void testGetAllRateData_WithCategoryAndEmpId() throws Exception {
        when(userAppSoldService.getAllRateData(eq("college"), eq(1)))
            .thenReturn(Arrays.asList(sampleRateResponse));

        mockMvc.perform(get("/api/performance/top_drop_rate")
                .param("campusCategory", "college")
                .param("empId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].type").value("zone"));
    }

    @Test
    void testGetAllRateData_NoParams() throws Exception {
        when(userAppSoldService.getAllRateData(isNull(), isNull()))
            .thenReturn(Arrays.asList(sampleRateResponse, sampleRateResponse));

        mockMvc.perform(get("/api/performance/top_drop_rate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2));
    }

    @Test
    void testGetAllRateData_CategoryOnly() throws Exception {
        when(userAppSoldService.getAllRateData(eq("school"), isNull()))
            .thenReturn(Arrays.asList(sampleRateResponse));

        mockMvc.perform(get("/api/performance/top_drop_rate")
                .param("campusCategory", "school"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAllRateData_EmpIdOnly() throws Exception {
        when(userAppSoldService.getAllRateData(isNull(), eq(5)))
            .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/performance/top_drop_rate")
                .param("empId", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

    @Test
    void testGetAllRateData_EmptyResult() throws Exception {
        when(userAppSoldService.getAllRateData(any(), any()))
            .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/performance/top_drop_rate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

    // ─── GET /api/performance/performance/{empId} ─────────────────────────────

    @Test
    void testGetPerformanceByRole_Admin() throws Exception {
        when(userAppSoldService.getRoleBasedPerformance(1)).thenReturn(sampleRateResponse);

        mockMvc.perform(get("/api/performance/performance/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("zone"));
    }

    @Test
    void testGetPerformanceByRole_DGM() throws Exception {
        RateResponseDTO dgmResponse = new RateResponseDTO("campus", "DGM_CAMPUS",
            new RateSectionDTO("Drop", Collections.emptyList()),
            new RateSectionDTO("Top", Collections.emptyList()));
        when(userAppSoldService.getRoleBasedPerformance(2)).thenReturn(dgmResponse);

        mockMvc.perform(get("/api/performance/performance/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("campus"));
    }

    @Test
    void testGetPerformanceByRole_ZonalAccountant() throws Exception {
        RateResponseDTO zonalResponse = new RateResponseDTO("dgm", "ZONE_DGM",
            new RateSectionDTO("Drop", Collections.emptyList()),
            new RateSectionDTO("Top", Collections.emptyList()));
        when(userAppSoldService.getRoleBasedPerformance(3)).thenReturn(zonalResponse);

        mockMvc.perform(get("/api/performance/performance/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.permissionKey").value("ZONE_DGM"));
    }

    @Test
    void testGetPerformanceByRole_UnknownRole() throws Exception {
        RateResponseDTO noPermResponse = new RateResponseDTO("UNKNOWN", "NO_PERMISSION", null, null);
        when(userAppSoldService.getRoleBasedPerformance(99)).thenReturn(noPermResponse);

        mockMvc.perform(get("/api/performance/performance/99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.permissionKey").value("NO_PERMISSION"));
    }
}
