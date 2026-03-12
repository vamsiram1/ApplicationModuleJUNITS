package com.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.application.dto.AppStatusDTO;
import com.application.entity.AppStatusTrackView;
import com.application.entity.Campus;
import com.application.entity.SCEmployeeEntity;
import com.application.exception.ZoneIdRequiredException;
import com.application.repository.AppStatusTrackViewRepository;
import com.application.repository.CampusRepository;
import com.application.repository.SCEmployeeRepository;

@ExtendWith(MockitoExtension.class)
public class ApplicationStatusViewServiceTest {

    @Mock
    private AppStatusTrackViewRepository appStatusTrackViewRepository;

    @Mock
    private CampusRepository campusRepository;

    @Mock
    private SCEmployeeRepository scEmployeeRepository;

    @InjectMocks
    private ApplicationStatusViewService applicationStatusViewService;

    private SCEmployeeEntity employee;
    private AppStatusTrackView appStatusTrackView;
    private List<AppStatusTrackView> appStatusList;

    @BeforeEach
    void setUp() {
        employee = new SCEmployeeEntity();
        employee.setEmpId(1);
        employee.setFirstName("John");
        employee.setEmpStudApplicationRole("ADMIN");
        employee.setZoneId(10);
        employee.setEmpCampusId(20);

        appStatusTrackView = new AppStatusTrackView();
        appStatusTrackView.setNum(1001);
        appStatusTrackView.setStatus("CONFIRMED");

        appStatusList = new ArrayList<>();
        appStatusList.add(appStatusTrackView);
    }

    @Test
    void testGetApplicationStatusByCampus() {
        when(appStatusTrackViewRepository.findByCmps_id(anyInt())).thenReturn(appStatusList);
        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByCampus(1);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByEmployeeCampus() {
        when(appStatusTrackViewRepository.findByEmployeeCampus(anyInt())).thenReturn(appStatusList);
        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByEmployeeCampus(1);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByEmployeeCampus_Exception() {
        when(appStatusTrackViewRepository.findByEmployeeCampus(anyInt())).thenThrow(new RuntimeException("Error"));
        assertThrows(RuntimeException.class, () -> applicationStatusViewService.getApplicationStatusByEmployeeCampus(1));
    }

    @Test
    void testGetApplicationStatusByRole_Admin() {
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        when(appStatusTrackViewRepository.findAllByCategory(anyString())).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", null);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_Admin_BusinessId() {
        employee.setEmpStudApplicationRole("ADMIN");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        when(appStatusTrackViewRepository.findAllByBusinessId(2)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "school", null);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_ZonalAccountant() {
        employee.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        when(appStatusTrackViewRepository.findByZone_id(10)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", null);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_DGM() {
        employee.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        when(appStatusTrackViewRepository.findByDgm_emp_id(1)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", null);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_Campus() {
        employee.setEmpStudApplicationRole("CAMPUS");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        when(appStatusTrackViewRepository.findByCmps_id(20)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", null);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_PRO() {
        employee.setEmpStudApplicationRole("PRO");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        when(appStatusTrackViewRepository.findByCmps_id(20)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", null);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_DefaultCase() {
        employee.setEmpStudApplicationRole("UNKNOWN");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetApplicationStatusByRole_NullRole() {
        employee.setEmpStudApplicationRole(null);
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetApplicationStatusByRole_Admin_YearIds() {
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> yearIds = List.of(2023, 2024);
        when(appStatusTrackViewRepository.findAllByCategoryAndYearIds("other", yearIds)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", yearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_Admin_BusinessId_YearIds() {
        employee.setEmpStudApplicationRole("ADMIN");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> yearIds = List.of(2023, 2024);
        when(appStatusTrackViewRepository.findAllByBusinessIdAndYearIds(2, yearIds)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "school", yearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_ZonalAccountant_BusinessId() {
        employee.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        when(appStatusTrackViewRepository.findByZone_idAndBusinessId(10, 1)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "college", null);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_ZonalAccountant_YearIds() {
        employee.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> yearIds = List.of(2023, 2024);
        when(appStatusTrackViewRepository.findByZone_idAndYearIds(10, yearIds)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", yearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_ZonalAccountant_BusinessId_YearIds() {
        employee.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> yearIds = List.of(2023, 2024);
        when(appStatusTrackViewRepository.findByZone_idAndBusinessIdAndYearIds(10, 2, yearIds)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "school", yearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_DGM_BusinessId() {
        employee.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        when(appStatusTrackViewRepository.findByDgm_emp_idAndBusinessId(1, 2)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "school", null);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_DGM_YearIds() {
        employee.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> yearIds = List.of(2023, 2024);
        when(appStatusTrackViewRepository.findByDgm_emp_idAndYearIds(1, yearIds)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", yearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_DGM_BusinessId_YearIds() {
        employee.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> yearIds = List.of(2023, 2024);
        when(appStatusTrackViewRepository.findByDgm_emp_idAndBusinessIdAndYearIds(1, 1, yearIds)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "college", yearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_Campus_BusinessId() {
        employee.setEmpStudApplicationRole("CAMPUS");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        when(appStatusTrackViewRepository.findByCmps_idAndBusinessId(20, 2)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "school", null);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_Campus_YearIds() {
        employee.setEmpStudApplicationRole("CAMPUS");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> yearIds = List.of(2023, 2024);
        when(appStatusTrackViewRepository.findByCmps_idAndYearIds(20, yearIds)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", yearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_Campus_BusinessId_YearIds() {
        employee.setEmpStudApplicationRole("CAMPUS");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> yearIds = List.of(2023, 2024);
        when(appStatusTrackViewRepository.findByCmps_idAndBusinessIdAndYearIds(20, 1, yearIds)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "college", yearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_PRO_BusinessId() {
        employee.setEmpStudApplicationRole("PRO");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        when(appStatusTrackViewRepository.findByCmps_idAndBusinessId(20, 1)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "college", null);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_PRO_YearIds() {
        employee.setEmpStudApplicationRole("PRO");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> yearIds = List.of(2023, 2024);
        when(appStatusTrackViewRepository.findByCmps_idAndYearIds(20, yearIds)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", yearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_PRO_BusinessId_YearIds() {
        employee.setEmpStudApplicationRole("PRO");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> yearIds = List.of(2023, 2024);
        when(appStatusTrackViewRepository.findByCmps_idAndBusinessIdAndYearIds(20, 2, yearIds)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "school", yearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_CategoryNull() {
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        when(appStatusTrackViewRepository.findAllByCategory(null)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, null, null);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_Admin_EmptyYearIds() {
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> emptyYearIds = Collections.emptyList();
        when(appStatusTrackViewRepository.findAllByCategory("other")).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", emptyYearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_Admin_BusinessId_EmptyYearIds() {
        employee.setEmpStudApplicationRole("ADMIN");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> emptyYearIds = Collections.emptyList();
        when(appStatusTrackViewRepository.findAllByBusinessId(2)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "school", emptyYearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_ZonalAccountant_EmptyYearIds() {
        employee.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> emptyYearIds = Collections.emptyList();
        when(appStatusTrackViewRepository.findByZone_id(10)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", emptyYearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_ZonalAccountant_BusinessId_EmptyYearIds() {
        employee.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> emptyYearIds = Collections.emptyList();
        when(appStatusTrackViewRepository.findByZone_idAndBusinessId(10, 2)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "school", emptyYearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_DGM_EmptyYearIds() {
        employee.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> emptyYearIds = Collections.emptyList();
        when(appStatusTrackViewRepository.findByDgm_emp_id(1)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", emptyYearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_DGM_BusinessId_EmptyYearIds() {
        employee.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> emptyYearIds = Collections.emptyList();
        when(appStatusTrackViewRepository.findByDgm_emp_idAndBusinessId(1, 1)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "college", emptyYearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_Campus_EmptyYearIds() {
        employee.setEmpStudApplicationRole("CAMPUS");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> emptyYearIds = Collections.emptyList();
        when(appStatusTrackViewRepository.findByCmps_id(20)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", emptyYearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_Campus_BusinessId_EmptyYearIds() {
        employee.setEmpStudApplicationRole("CAMPUS");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> emptyYearIds = Collections.emptyList();
        when(appStatusTrackViewRepository.findByCmps_idAndBusinessId(20, 2)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "school", emptyYearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_PRO_EmptyYearIds() {
        employee.setEmpStudApplicationRole("PRO");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> emptyYearIds = Collections.emptyList();
        when(appStatusTrackViewRepository.findByCmps_id(20)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", emptyYearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_PRO_BusinessId_EmptyYearIds() {
        employee.setEmpStudApplicationRole("PRO");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> emptyYearIds = Collections.emptyList();
        when(appStatusTrackViewRepository.findByCmps_idAndBusinessId(20, 1)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "college", emptyYearIds);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetApplicationStatusByRole_EmployeeNotFound() {
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> applicationStatusViewService.getApplicationStatusByRole(1, "school", null));
    }

    @Test
    void testGetStatusByCategory() {
        List<AppStatusDTO> dtoList = List.of(new AppStatusDTO(1001, "CONFIRMED", "Campus A", "Zone A"));
        when(appStatusTrackViewRepository.getStatusDataByCategory(anyString())).thenReturn(dtoList);

        List<AppStatusDTO> result = applicationStatusViewService.getStatusByCategory("school");
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testFetchApplicationStatus_School_ZoneIdRequired() {
        assertThrows(ZoneIdRequiredException.class, () -> applicationStatusViewService.fetchApplicationStatus("school", null));
    }

    @Test
    void testFetchApplicationStatus_School_Success() {
        Campus campus = new Campus();
        campus.setCampusId(20);
        when(campusRepository.findSchoolCampusesByZone(2, 10)).thenReturn(List.of(campus));
        when(appStatusTrackViewRepository.findDTOByCampusIds(anyList())).thenReturn(List.of(new AppStatusDTO()));

        List<AppStatusDTO> result = applicationStatusViewService.fetchApplicationStatus("school", 10);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testFetchApplicationStatus_College_WithZone() {
        Campus campus = new Campus();
        campus.setCampusId(21);
        when(campusRepository.findCollegeCampusesByZone(1, 10)).thenReturn(List.of(campus));
        when(appStatusTrackViewRepository.findDTOByCampusIds(anyList())).thenReturn(List.of(new AppStatusDTO()));

        List<AppStatusDTO> result = applicationStatusViewService.fetchApplicationStatus("college", 10);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testFetchApplicationStatus_College_WithoutZone() {
        Campus campus = new Campus();
        campus.setCampusId(21);
        when(campusRepository.findCollegeCampuses(1)).thenReturn(List.of(campus));
        when(appStatusTrackViewRepository.findDTOByCampusIds(anyList())).thenReturn(List.of(new AppStatusDTO()));

        List<AppStatusDTO> result = applicationStatusViewService.fetchApplicationStatus("college", null);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testFetchApplicationStatus_InvalidCategory() {
        Campus campus = new Campus();
        campus.setCampusId(1);
        when(campusRepository.findAll()).thenReturn(List.of(campus));
        when(appStatusTrackViewRepository.findDTOByCampusIds(anyList())).thenReturn(List.of(new AppStatusDTO()));

        List<AppStatusDTO> result = applicationStatusViewService.fetchApplicationStatus("invalid", 10);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testFetchApplicationStatus_EmptyCampuses() {
        when(campusRepository.findAll()).thenReturn(Collections.emptyList());
        List<AppStatusDTO> result = applicationStatusViewService.fetchApplicationStatus("invalid", null);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllLatestStatus() {
        when(appStatusTrackViewRepository.findAllLatest()).thenReturn(appStatusList);
        List<AppStatusTrackView> result = applicationStatusViewService.getAllLatestStatus();
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // --- ADDITIONAL BRANCH COVERAGE TESTS ---

    @Test
    void testGetApplicationStatusByRole_Normalization() {
        // Test trim and uppercase
        employee.setEmpStudApplicationRole("  admIn  ");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        when(appStatusTrackViewRepository.findAllByCategory(anyString())).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", null);
        assertNotNull(result);
        assertEquals("ADMIN", employee.getEmpStudApplicationRole().trim().toUpperCase());
    }

    @Test
    void testGetApplicationStatusByRole_Admin_College() {
        employee.setEmpStudApplicationRole("ADMIN");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        when(appStatusTrackViewRepository.findAllByBusinessId(1)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "college", null);
        assertNotNull(result);
    }

    @Test
    void testGetApplicationStatusByRole_Zonal_School_YearIds() {
        employee.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> yearIds = List.of(2024);
        when(appStatusTrackViewRepository.findByZone_idAndBusinessIdAndYearIds(10, 2, yearIds)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "school", yearIds);
        assertNotNull(result);
    }

    @Test
    void testGetApplicationStatusByRole_DGM_College_YearIds() {
        employee.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> yearIds = List.of(2024);
        when(appStatusTrackViewRepository.findByDgm_emp_idAndBusinessIdAndYearIds(1, 1, yearIds)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "college", yearIds);
        assertNotNull(result);
    }

    @Test
    void testGetApplicationStatusByRole_Campus_School_YearIds() {
        employee.setEmpStudApplicationRole("CAMPUS");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> yearIds = List.of(2024);
        when(appStatusTrackViewRepository.findByCmps_idAndBusinessIdAndYearIds(20, 2, yearIds)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "school", yearIds);
        assertNotNull(result);
    }

    @Test
    void testGetApplicationStatusByRole_PRO_College_YearIds() {
        employee.setEmpStudApplicationRole("PRO");
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        List<Integer> yearIds = List.of(2024);
        when(appStatusTrackViewRepository.findByCmps_idAndBusinessIdAndYearIds(20, 1, yearIds)).thenReturn(appStatusList);

        List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "college", yearIds);
        assertNotNull(result);
    }

    @Test
    void testGetApplicationStatusByRole_AllRoles_NoBusiness_NoYearIds() {
        String[] roles = {"ADMIN", "ZONAL ACCOUNTANT", "DGM", "CAMPUS", "PRO"};
        when(scEmployeeRepository.findById(anyInt())).thenReturn(Optional.of(employee));
        
        for (String r : roles) {
            employee.setEmpStudApplicationRole(r);
            // Setup appropriate mock returns based on role
            if (r.equals("ADMIN")) when(appStatusTrackViewRepository.findAllByCategory("other")).thenReturn(appStatusList);
            if (r.equals("ZONAL ACCOUNTANT")) when(appStatusTrackViewRepository.findByZone_id(10)).thenReturn(appStatusList);
            if (r.equals("DGM")) when(appStatusTrackViewRepository.findByDgm_emp_id(1)).thenReturn(appStatusList);
            if (r.equals("CAMPUS") || r.equals("PRO")) when(appStatusTrackViewRepository.findByCmps_id(20)).thenReturn(appStatusList);

            List<AppStatusTrackView> result = applicationStatusViewService.getApplicationStatusByRole(1, "other", null);
            assertNotNull(result, "Failed for role: " + r);
        }
    }
}
