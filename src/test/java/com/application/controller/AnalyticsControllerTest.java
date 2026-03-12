package com.application.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.application.dto.*;
import com.application.service.AdminDashboardService;
import com.application.service.ApplicationAnalyticsService;

@WebMvcTest(AnalyticsController.class)
public class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApplicationAnalyticsService analyticsService;

    @MockBean
    private AdminDashboardService adminDashboardService;

    // =====================================================================
    // GET /api/analytics/zone/{id}
    // =====================================================================
    @Test
    void testGetZoneAnalytics_Success() throws Exception {
        CombinedAnalyticsDTO dto = new CombinedAnalyticsDTO();
        dto.setRole("Zonal Accountant");
        dto.setEntityName("Zone East");
        when(analyticsService.getZoneAnalytics(anyLong())).thenReturn(dto);

        mockMvc.perform(get("/api/analytics/zone/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("Zonal Accountant"))
                .andExpect(jsonPath("$.entityName").value("Zone East"));
    }

    @Test
    void testGetZoneAnalytics_Exception() throws Exception {
        when(analyticsService.getZoneAnalytics(anyLong()))
                .thenThrow(new RuntimeException("DB error"));

        mockMvc.perform(get("/api/analytics/zone/99"))
                .andExpect(status().isInternalServerError());
    }

    // =====================================================================
    // GET /api/analytics/campus/{id}
    // =====================================================================
    @Test
    void testGetCampusAnalytics_Success() throws Exception {
        CombinedAnalyticsDTO dto = new CombinedAnalyticsDTO();
        dto.setEntityName("Test Campus");
        dto.setRole("PRO");
        when(analyticsService.getCampusAnalytics(anyLong())).thenReturn(dto);

        mockMvc.perform(get("/api/analytics/campus/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entityName").value("Test Campus"))
                .andExpect(jsonPath("$.role").value("PRO"));
    }

    @Test
    void testGetCampusAnalytics_Exception() throws Exception {
        when(analyticsService.getCampusAnalytics(anyLong()))
                .thenThrow(new RuntimeException("Service error"));

        mockMvc.perform(get("/api/analytics/campus/999"))
                .andExpect(status().isInternalServerError());
    }

    // =====================================================================
    // GET /api/analytics/{empId}
    // =====================================================================
    @Test
    void testGetRollupAnalytics_Success_WithGraphData() throws Exception {
        CombinedAnalyticsDTO dto = new CombinedAnalyticsDTO();
        dto.setRole("PRO");
        dto.setGraphData(new GraphDTO()); // non-null => 200 OK
        when(analyticsService.getRollupAnalytics(123)).thenReturn(dto);

        mockMvc.perform(get("/api/analytics/123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("PRO"));
    }

    @Test
    void testGetRollupAnalytics_Success_WithMetricsData() throws Exception {
        CombinedAnalyticsDTO dto = new CombinedAnalyticsDTO();
        dto.setRole("DGM");
        dto.setMetricsData(new MetricsDataDTO()); // non-null => 200 OK
        when(analyticsService.getRollupAnalytics(200)).thenReturn(dto);

        mockMvc.perform(get("/api/analytics/200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("DGM"));
    }

    @Test
    void testGetRollupAnalytics_BadRequest_NullBoth() throws Exception {
        CombinedAnalyticsDTO dto = new CombinedAnalyticsDTO();
        dto.setRole("Invalid Employee");
        // Both graphData and metricsData are null => 400 Bad Request
        when(analyticsService.getRollupAnalytics(999)).thenReturn(dto);

        mockMvc.perform(get("/api/analytics/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.role").value("Invalid Employee"));
    }

    @Test
    void testGetRollupAnalytics_BadRequest_NullRole() throws Exception {
        CombinedAnalyticsDTO dto = new CombinedAnalyticsDTO();
        dto.setRole("Null Role");
        when(analyticsService.getRollupAnalytics(555)).thenReturn(dto);

        mockMvc.perform(get("/api/analytics/555"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetRollupAnalytics_Exception() throws Exception {
        when(analyticsService.getRollupAnalytics(anyInt()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/analytics/777"))
                .andExpect(status().isInternalServerError());
    }

    // =====================================================================
    // GET /api/analytics/zone/graph-by-amount
    // =====================================================================
    @Test
    void testGetZoneGraphByAmount_Success() throws Exception {
        GraphDTO graph = new GraphDTO();
        graph.setTitle("Zone Graph");
        when(analyticsService.getGraphDataByZoneIdAndAmount(anyInt(), anyFloat())).thenReturn(graph);

        mockMvc.perform(get("/api/analytics/zone/graph-by-amount")
                .param("zoneId", "5")
                .param("amount", "500.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Zone Graph"));
    }

    // =====================================================================
    // GET /api/analytics/campus/graph-by-amount
    // =====================================================================
    @Test
    void testGetCampusGraphByAmount_Success() throws Exception {
        GraphDTO graph = new GraphDTO();
        graph.setTitle("Campus Graph");
        when(analyticsService.getGraphDataByCampusIdAndAmount(anyInt(), anyFloat())).thenReturn(graph);

        mockMvc.perform(get("/api/analytics/campus/graph-by-amount")
                .param("campusId", "101")
                .param("amount", "300.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Campus Graph"));
    }

    // =====================================================================
    // GET /api/analytics/cards_graph
    // =====================================================================
    @Test
    void testGetAdminDashboardData() throws Exception {
        DashboardResponseDTO resp = new DashboardResponseDTO();
        when(adminDashboardService.getDashboardData(anyInt())).thenReturn(resp);

        mockMvc.perform(get("/api/analytics/cards_graph")
                .param("employeeId", "1"))
                .andExpect(status().isOk());
    }

    // =====================================================================
    // GET /api/analytics/flexible-graph
    // =====================================================================
    @Test
    void testGetFlexibleGraphData_ZoneOnly() throws Exception {
        when(analyticsService.getFlexibleGraphData(eq(1), isNull(), isNull(), isNull(), isNull()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/analytics/flexible-graph")
                .param("zoneId", "1"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetFlexibleGraphData_CampusId() throws Exception {
        GraphBarDTO bar = new GraphBarDTO();
        bar.setYear("2025-26");
        when(analyticsService.getFlexibleGraphData(isNull(), isNull(), eq(101), isNull(), isNull()))
                .thenReturn(Collections.singletonList(bar));

        mockMvc.perform(get("/api/analytics/flexible-graph")
                .param("campusId", "101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].year").value("2025-26"));
    }

    @Test
    void testGetFlexibleGraphData_CampusIds() throws Exception {
        GraphBarDTO bar = new GraphBarDTO();
        bar.setIssuedCount(100);
        when(analyticsService.getFlexibleGraphData(isNull(), anyList(), isNull(), isNull(), isNull()))
                .thenReturn(Collections.singletonList(bar));

        mockMvc.perform(get("/api/analytics/flexible-graph")
                .param("campusIds", "101", "102"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].issuedCount").value(100));
    }

    @Test
    void testGetFlexibleGraphData_AmountAndEmpId() throws Exception {
        when(analyticsService.getFlexibleGraphData(isNull(), isNull(), isNull(), eq(500.0f), eq(1)))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/analytics/flexible-graph")
                .param("amount", "500.0")
                .param("empId", "1"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetFlexibleGraphData_ZoneAndCampusIds_WithAmount() throws Exception {
        GraphBarDTO bar = new GraphBarDTO();
        bar.setSoldCount(50);
        when(analyticsService.getFlexibleGraphData(eq(2), anyList(), isNull(), eq(300.0f), isNull()))
                .thenReturn(Collections.singletonList(bar));

        mockMvc.perform(get("/api/analytics/flexible-graph")
                .param("zoneId", "2")
                .param("campusIds", "201", "202")
                .param("amount", "300.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].soldCount").value(50));
    }

    @Test
    void testGetFlexibleGraphData_AllNull() throws Exception {
        when(analyticsService.getFlexibleGraphData(isNull(), isNull(), isNull(), isNull(), isNull()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/analytics/flexible-graph"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetFlexibleGraphData_Exception() throws Exception {
        when(analyticsService.getFlexibleGraphData(any(), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Graph error"));

        mockMvc.perform(get("/api/analytics/flexible-graph")
                .param("zoneId", "1"))
                .andExpect(status().isInternalServerError());
    }

    // =====================================================================
    // GET /api/analytics/dgm_employee/{id}
    // =====================================================================
    @Test
    void testGetEmployeeAnalytics_Success() throws Exception {
        CombinedAnalyticsDTO dto = new CombinedAnalyticsDTO();
        dto.setRole("DGM");
        dto.setEntityId(101);
        when(analyticsService.getEmployeeAnalytics(anyLong())).thenReturn(dto);

        mockMvc.perform(get("/api/analytics/dgm_employee/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("DGM"));
    }

    @Test
    void testGetEmployeeAnalytics_Exception() throws Exception {
        when(analyticsService.getEmployeeAnalytics(anyLong()))
                .thenThrow(new RuntimeException("No DGM records"));

        mockMvc.perform(get("/api/analytics/dgm_employee/999"))
                .andExpect(status().isInternalServerError());
    }

    // =====================================================================
    // GET /api/analytics/campuses
    // =====================================================================
    @Test
    void testGetAllCampuses_NoCategory() throws Exception {
        GenericDropdownDTO c1 = new GenericDropdownDTO(1, "Campus A");
        when(analyticsService.getAllCampuses(isNull()))
                .thenReturn(Collections.singletonList(c1));

        mockMvc.perform(get("/api/analytics/campuses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Campus A"));
    }

    @Test
    void testGetAllCampuses_WithCategory() throws Exception {
        GenericDropdownDTO c1 = new GenericDropdownDTO(2, "Junior College");
        when(analyticsService.getAllCampuses(eq("college")))
                .thenReturn(Collections.singletonList(c1));

        mockMvc.perform(get("/api/analytics/campuses")
                .param("category", "college"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Junior College"));
    }

    @Test
    void testGetAllCampuses_Exception() throws Exception {
        when(analyticsService.getAllCampuses(any()))
                .thenThrow(new RuntimeException("DB error"));

        mockMvc.perform(get("/api/analytics/campuses"))
                .andExpect(status().isInternalServerError());
    }

    // =====================================================================
    // GET /api/analytics/zones
    // =====================================================================
    @Test
    void testGetAllZones_NoCategory() throws Exception {
        GenericDropdownDTO z1 = new GenericDropdownDTO(1, "Zone North");
        when(analyticsService.getAllZones(isNull()))
                .thenReturn(Collections.singletonList(z1));

        mockMvc.perform(get("/api/analytics/zones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Zone North"));
    }

    @Test
    void testGetAllZones_WithCategory() throws Exception {
        GenericDropdownDTO z1 = new GenericDropdownDTO(2, "Zone South");
        when(analyticsService.getAllZones(eq("school")))
                .thenReturn(Collections.singletonList(z1));

        mockMvc.perform(get("/api/analytics/zones")
                .param("category", "school"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Zone South"));
    }

    @Test
    void testGetAllZones_Exception() throws Exception {
        when(analyticsService.getAllZones(any()))
                .thenThrow(new RuntimeException("Zone error"));

        mockMvc.perform(get("/api/analytics/zones"))
                .andExpect(status().isInternalServerError());
    }

    // =====================================================================
    // GET /api/analytics/dgm-employees
    // =====================================================================
    @Test
    void testGetAllDgmEmployees_NoCategory() throws Exception {
        GenericDropdownDTO_Dgm d1 = new GenericDropdownDTO_Dgm();
        d1.setId(1);
        d1.setName("DGM One");
        when(analyticsService.getAllDgmEmployees(isNull()))
                .thenReturn(Collections.singletonList(d1));

        mockMvc.perform(get("/api/analytics/dgm-employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("DGM One"));
    }

    @Test
    void testGetAllDgmEmployees_WithCategory() throws Exception {
        GenericDropdownDTO_Dgm d1 = new GenericDropdownDTO_Dgm();
        d1.setId(2);
        d1.setName("DGM Two");
        when(analyticsService.getAllDgmEmployees(eq("school")))
                .thenReturn(Collections.singletonList(d1));

        mockMvc.perform(get("/api/analytics/dgm-employees")
                .param("category", "school"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("DGM Two"));
    }

    @Test
    void testGetAllDgmEmployees_Exception() throws Exception {
        when(analyticsService.getAllDgmEmployees(any()))
                .thenThrow(new RuntimeException("DGM error"));

        mockMvc.perform(get("/api/analytics/dgm-employees"))
                .andExpect(status().isInternalServerError());
    }

    // =====================================================================
    // GET /api/analytics/academic-year-info
    // =====================================================================
    @Test
    void testGetAcademicYearInfo_Success() throws Exception {
        AcademicYearInfoDTO info = new AcademicYearInfoDTO();
        when(analyticsService.getAcademicYearInfo()).thenReturn(info);

        mockMvc.perform(get("/api/analytics/academic-year-info"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAcademicYearInfo_Exception() throws Exception {
        when(analyticsService.getAcademicYearInfo())
                .thenThrow(new RuntimeException("Year info error"));

        mockMvc.perform(get("/api/analytics/academic-year-info"))
                .andExpect(status().isInternalServerError());
    }

    // =====================================================================
    // GET /api/analytics/admin-app-amounts
    // =====================================================================
    @Test
    void testGetDistinctAppAmounts_Success() throws Exception {
        when(analyticsService.getDistinctAppAmounts())
                .thenReturn(Arrays.asList(300.0, 500.0, 700.0));

        mockMvc.perform(get("/api/analytics/admin-app-amounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value(300.0))
                .andExpect(jsonPath("$[1]").value(500.0))
                .andExpect(jsonPath("$[2]").value(700.0));
    }

    @Test
    void testGetDistinctAppAmounts_EmptyList() throws Exception {
        when(analyticsService.getDistinctAppAmounts())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/analytics/admin-app-amounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void testGetDistinctAppAmounts_Exception() throws Exception {
        when(analyticsService.getDistinctAppAmounts())
                .thenThrow(new RuntimeException("Amounts error"));

        mockMvc.perform(get("/api/analytics/admin-app-amounts"))
                .andExpect(status().isInternalServerError());
    }
}
