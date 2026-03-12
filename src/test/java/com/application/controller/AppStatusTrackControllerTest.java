package com.application.controller;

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

import com.application.dto.*;
import com.application.service.AppStatusTrackService;

@ExtendWith(MockitoExtension.class)
public class AppStatusTrackControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AppStatusTrackService appStatusTrackService;

    @InjectMocks
    private AppStatusTrackController appStatusTrackController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(appStatusTrackController).build();
    }

    @Test
    void testGetMetrics() throws Exception {
        MetricCardDTO m1 = new MetricCardDTO("Total Applications", 100, 10, "total_applications");
        MetricCardDTO m2 = new MetricCardDTO("Sold", 50, 5, "sold");
        when(appStatusTrackService.getMetricCards()).thenReturn(Arrays.asList(m1, m2));

        mockMvc.perform(get("/api/dashboard/CO/cards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].title").value("Total Applications"))
                .andExpect(jsonPath("$[1].title").value("Sold"));
    }

    @Test
    void testGetAllDgmEmployees() throws Exception {
        GenericDropdownDTO_Dgm dgm = new GenericDropdownDTO_Dgm();
        dgm.setId(1);
        dgm.setName("John Doe");
        dgm.setCmpsId(Arrays.asList(101, 102));
        
        when(appStatusTrackService.getAllDgmEmployees()).thenReturn(Arrays.asList(dgm));

        mockMvc.perform(get("/api/dashboard/CO/dgm-employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("John Doe"))
                .andExpect(jsonPath("$[0].cmpsId.size()").value(2));
    }

    @Test
    void testGetDashboardOverview() throws Exception {
        DashboardResponseDTO responseDTO = new DashboardResponseDTO();
        MetricCardDTO m1 = new MetricCardDTO("Total Applications", 100, 10, "total_applications");
        responseDTO.setMetricCards(Arrays.asList(m1));
        
        GraphResponseDTO graphData = new GraphResponseDTO();
        responseDTO.setGraphData(graphData);

        when(appStatusTrackService.getDashboardData()).thenReturn(responseDTO);

        mockMvc.perform(get("/api/dashboard/CO/admin_cards_graph"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.metricCards.size()").value(1))
                .andExpect(jsonPath("$.metricCards[0].title").value("Total Applications"));
    }
}
