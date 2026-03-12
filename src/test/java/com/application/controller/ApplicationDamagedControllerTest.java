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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.application.dto.*;
import com.application.entity.AppStatusTrackView;
import com.application.entity.ApplicationStatus;
import com.application.entity.Campus;
import com.application.service.ApplicationDamagedService;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
public class ApplicationDamagedControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ApplicationDamagedService damagedService;

    @InjectMocks
    private ApplicationDamagedController damagedController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(damagedController).build();
    }

    @Test
    void testGetEmployeeNamesByCampusId() throws Exception {
        List<EmployeeDto> employees = Arrays.asList(new EmployeeDto());
        when(damagedService.getEmployeeNamesByCampusId(101)).thenReturn(employees);

        mockMvc.perform(get("/api/applications/pro-employees/101"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void testGetEmployeeNamesByCampusId_Empty() throws Exception {
        when(damagedService.getEmployeeNamesByCampusId(101)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/applications/pro-employees/101"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetCampusesByDgmId() throws Exception {
        List<Campus> campuses = Arrays.asList(new Campus());
        when(damagedService.getCampusesByDgmId(301)).thenReturn(campuses);

        mockMvc.perform(get("/api/applications/campuses-by-dgm-id").param("dgmId", "301"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetCampusesByDgmId_Empty() throws Exception {
        when(damagedService.getCampusesByDgmId(999)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/applications/campuses-by-dgm-id").param("dgmId", "999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetAllZones() throws Exception {
        when(damagedService.getAllZones()).thenReturn(Arrays.asList(new GenericDropdownDTO()));

        mockMvc.perform(get("/api/applications/zones"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetDgmNamesByZoneId() throws Exception {
        List<EmployeeDto> dgmEmployees = Arrays.asList(new EmployeeDto());
        when(damagedService.getDgmNamesByZoneId(1)).thenReturn(dgmEmployees);

        mockMvc.perform(get("/api/applications/by-dgm/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetDgmNamesByZoneId_Empty() throws Exception {
        when(damagedService.getDgmNamesByZoneId(999)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/applications/by-dgm/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetActiveCampusesForDropdown() throws Exception {
        when(damagedService.getActiveCampusesDropdown()).thenReturn(Arrays.asList(new GenericDropdownDTO()));

        mockMvc.perform(get("/api/applications/campuses"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetDgmCampusesForDropdown() throws Exception {
        when(damagedService.getDgmCampusesDropdown()).thenReturn(Arrays.asList(new GenericDropdownDTO()));

        mockMvc.perform(get("/api/applications/dgmcampuses"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetDgmCampusesForDropdown_Empty() throws Exception {
        when(damagedService.getDgmCampusesDropdown()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/applications/dgmcampuses"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testCreateApplicationStatus() throws Exception {
        ApplicationDamagedDto dto = new ApplicationDamagedDto();
        dto.setApplicationNo(1001);
        when(damagedService.saveOrUpdateApplicationStatus(any(ApplicationDamagedDto.class))).thenReturn(new AppStatusResponseDTO());

        mockMvc.perform(post("/api/applications/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }

    @Test
    void testCreateApplicationStatus_BadRequest() throws Exception {
        when(damagedService.saveOrUpdateApplicationStatus(any())).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(post("/api/applications/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ApplicationDamagedDto())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetAllStatuses() throws Exception {
        when(damagedService.getAllStatus()).thenReturn(Arrays.asList(new ApplicationStatus()));

        mockMvc.perform(get("/api/applications/statuses"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetApplicationDetails() throws Exception {
        Appstatusdtodamaged dto = new Appstatusdtodamaged();
        when(damagedService.getDetailsByApplicationNo(1001)).thenReturn(dto);

        mockMvc.perform(get("/api/applications/1001"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetApplicationDetails_NotFound() throws Exception {
        when(damagedService.getDetailsByApplicationNo(9999)).thenReturn(null);

        mockMvc.perform(get("/api/applications/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetAppDetails() throws Exception {
        when(damagedService.getAppStatusDetails(1001)).thenReturn(Optional.of(new AppStatusDetailsDTO()));

        mockMvc.perform(get("/api/applications/details/1001"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAppDetails_NotFound() throws Exception {
        when(damagedService.getAppStatusDetails(9999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/applications/details/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetCampusesByZone() throws Exception {
        when(damagedService.getCampusDtosByZoneId(1)).thenReturn(Arrays.asList(new CampusDto()));

        mockMvc.perform(get("/api/applications/by-zone/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAppStatusByCampusAndNumber() throws Exception {
        AppStatusTrackView view = new AppStatusTrackView();
        when(damagedService.getAppStatusByCampusAndNumber(1001, "Campus")).thenReturn(view);

        mockMvc.perform(get("/api/applications/by_campus/damaged_details")
                .param("appNo", "1001").param("campusName", "Campus"))
                .andExpect(status().isOk());
    }
}
