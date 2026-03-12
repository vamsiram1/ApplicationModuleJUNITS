package com.application.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.application.dto.AppStatusDTO;
import com.application.entity.AppStatusTrackView;
import com.application.service.ApplicationStatusViewService;

@WebMvcTest(ApplicationStatusViewController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ApplicationStatusViewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApplicationStatusViewService applicationStatusViewService;

    private AppStatusTrackView appStatusTrackView;

    @BeforeEach
    void setUp() {
        appStatusTrackView = new AppStatusTrackView();
        appStatusTrackView.setNum(1001);
        appStatusTrackView.setStatus("CONFIRMED");
    }

    @Test
    void testGetStatusByCampusId_Success() throws Exception {
        when(applicationStatusViewService.getApplicationStatusByCampus(anyInt())).thenReturn(List.of(appStatusTrackView));
        mockMvc.perform(get("/api/application-status/getview/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetStatusByCampusId_NotFound() throws Exception {
        when(applicationStatusViewService.getApplicationStatusByCampus(anyInt())).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/application-status/getview/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetStatusByEmployeeCampusId_Success() throws Exception {
        when(applicationStatusViewService.getApplicationStatusByEmployeeCampus(anyInt())).thenReturn(List.of(appStatusTrackView));
        mockMvc.perform(get("/api/application-status/getview/employee-campus/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetStatusByEmployeeCampusId_Error() throws Exception {
        when(applicationStatusViewService.getApplicationStatusByEmployeeCampus(anyInt())).thenThrow(new RuntimeException("Error"));
        mockMvc.perform(get("/api/application-status/getview/employee-campus/1"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetStatusByRole() throws Exception {
        when(applicationStatusViewService.getApplicationStatusByRole(anyInt(), anyString(), any())).thenReturn(List.of(appStatusTrackView));
        mockMvc.perform(get("/api/application-status/status-by-role")
                .param("empId", "1")
                .param("category", "school")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAllStatus() throws Exception {
        when(applicationStatusViewService.getStatusByCategory(any())).thenReturn(List.of(new AppStatusDTO()));
        mockMvc.perform(get("/api/application-status/all_status_list")
                .param("category", "school"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetApplicationStatus() throws Exception {
        when(applicationStatusViewService.fetchApplicationStatus(anyString(), any())).thenReturn(List.of(new AppStatusDTO()));
        mockMvc.perform(get("/api/application-status/basedOnCategory/application-status_list")
                .param("category", "school")
                .param("zoneId", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAllLatestStatus() throws Exception {
        when(applicationStatusViewService.getAllLatestStatus()).thenReturn(List.of(appStatusTrackView));
        mockMvc.perform(get("/api/application-status/latest"))
                .andExpect(status().isOk());
    }
}
