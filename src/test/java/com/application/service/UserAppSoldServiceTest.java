package com.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.application.dto.*;
import com.application.entity.*;
import com.application.repository.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class UserAppSoldServiceTest {

    @Mock private UserAppSoldRepository userAppSoldRepository;
    @Mock private AcademicYearRepository academicYearRepository;
    @Mock private DgmRepository dgmRepository;
    @Mock private ZonalAccountantRepository zonalAccountantRepository;
    @Mock private SCEmployeeRepository scEmployeeRepository;
    @Mock private CampusRepository campusRepository;

    @InjectMocks
    private UserAppSoldService userAppSoldService;

    private AcademicYear academicYear;
    private SCEmployeeEntity adminEmployee;

    @BeforeEach
    void setUp() {
        academicYear = new AcademicYear();
        academicYear.setAcdcYearId(1);
        academicYear.setYear(2024);
        academicYear.setAcademicYear("2024-25");

        adminEmployee = new SCEmployeeEntity();
        adminEmployee.setEmpId(1);
        adminEmployee.setEmpStudApplicationRole("ADMIN");
        adminEmployee.setCategory("college");
    }

    // ─── Helper to mock year lookup (always returns academicYear) ────────────
    private void mockYearFound() {
        when(academicYearRepository.findByYearAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(academicYear));
    }

    private void mockYearNotFound_WithFallback() {
        when(academicYearRepository.findByYearAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());
        when(academicYearRepository.findAllActiveOrderedByYearDesc()).thenReturn(Collections.singletonList(academicYear));
    }

    // ─── getAllRateData – No empId (empId=0 or null) ──────────────────────────

    @Test
    void testGetAllRateData_NoEmpId_NoCategory() {
        mockYearFound();
        when(userAppSoldRepository.findZonePerformanceNativeByYear(anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findDgmPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 0);
        assertNotNull(result);
        assertEquals(3, result.size()); // zone + dgm + campus
    }

    @Test
    void testGetAllRateData_NoEmpId_WithCategory() {
        mockYearFound();
        when(userAppSoldRepository.findZonePerformanceNativeByCategoryAndYear(eq("school"), anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findDgmPerformanceNativeByCategoryAndYear(eq("school"), anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByCategoryAndYear(eq("school"), anyInt())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData("school", 0);
        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    void testGetAllRateData_FallbackYear_NoYearsAtAll() {
        when(academicYearRepository.findByYearAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());
        when(academicYearRepository.findAllActiveOrderedByYearDesc()).thenReturn(Collections.emptyList());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData("college", 0);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllRateData_FallbackYear_UsesFallback() {
        mockYearNotFound_WithFallback();
        when(userAppSoldRepository.findZonePerformanceNativeByCategoryAndYear(anyString(), anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findDgmPerformanceNativeByCategoryAndYear(anyString(), anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByCategoryAndYear(anyString(), anyInt())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData("college", 0);
        assertNotNull(result);
        verify(academicYearRepository).findAllActiveOrderedByYearDesc();
    }

    // ─── getAllRateData – ADMIN role branches ─────────────────────────────────

    @Test
    void testGetAllRateData_Admin_CollegeCategory() {
        mockYearFound();
        adminEmployee.setEmpStudApplicationRole("ADMIN");
        adminEmployee.setCategory("college");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));
        when(userAppSoldRepository.findZonePerformanceNativeByCategoryAndYear(eq("college"), anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findDgmPerformanceNativeByCategoryAndYear(eq("college"), anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByCategoryAndYear(eq("college"), anyInt())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData("college", 1);
        assertNotNull(result);
    }

    @Test
    void testGetAllRateData_Admin_SchoolCategory() {
        mockYearFound();
        adminEmployee.setCategory("school");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));
        when(userAppSoldRepository.findZonePerformanceNativeByCategoryAndYear(eq("school"), anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findDgmPerformanceNativeByCategoryAndYear(eq("school"), anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByCategoryAndYear(eq("school"), anyInt())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
    }

    @Test
    void testGetAllRateData_Admin_NoCategory() {
        mockYearFound();
        adminEmployee.setCategory(null);
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));
        when(userAppSoldRepository.findZonePerformanceNativeByYear(anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findDgmPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
    }

    @Test
    void testGetAllRateData_Admin_EmptyCategory() {
        mockYearFound();
        adminEmployee.setCategory("   ");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));
        when(userAppSoldRepository.findZonePerformanceNativeByYear(anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findDgmPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
    }

    @Test
    void testGetAllRateData_Admin_CategoryOther() {
        mockYearFound();
        adminEmployee.setCategory("other");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));
        when(userAppSoldRepository.findZonePerformanceNativeByYear(anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findDgmPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
    }

    @Test
    void testGetAllRateData_CollegeAdmin_Role() {
        mockYearFound();
        adminEmployee.setEmpStudApplicationRole("COLLEGE ADMIN");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));
        when(userAppSoldRepository.findZonePerformanceNativeByCategoryAndYear(eq("college"), anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findDgmPerformanceNativeByCategoryAndYear(eq("college"), anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByCategoryAndYear(eq("college"), anyInt())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
    }

    @Test
    void testGetAllRateData_SchoolAdmin_Role() {
        mockYearFound();
        adminEmployee.setEmpStudApplicationRole("SCHOOL ADMIN");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));
        when(userAppSoldRepository.findZonePerformanceNativeByCategoryAndYear(eq("school"), anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findDgmPerformanceNativeByCategoryAndYear(eq("school"), anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByCategoryAndYear(eq("school"), anyInt())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
    }

    // ─── getAllRateData – ZONAL ACCOUNTANT branches ───────────────────────────

    @Test
    void testGetAllRateData_ZonalAccountant_WithZone() {
        mockYearFound();
        adminEmployee.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));

        ZonalAccountant za = new ZonalAccountant();
        Zone z = new Zone();
        z.setZoneId(10);
        za.setZone(z);
        when(zonalAccountantRepository.findActiveByEmployee(1)).thenReturn(Collections.singletonList(za));

        Dgm dgm = new Dgm();
        Employee emp = new Employee();
        emp.setEmp_id(2);
        dgm.setEmployee(emp);
        when(dgmRepository.findByZoneZoneIdAndIsActive(10, 1)).thenReturn(Collections.singletonList(dgm));

        Campus campus = new Campus();
        campus.setCampusId(101);
        when(campusRepository.findByZoneZoneId(10)).thenReturn(Collections.singletonList(campus));

        // dgmIds are populated → calls findDgmPerformanceForZoneAndYear
        // campusIds are populated → calls findCampusPerformanceForDgmAndYear
        when(userAppSoldRepository.findDgmPerformanceForZoneAndYear(anyList(), anyInt(), any())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceForDgmAndYear(anyList(), anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
        assertEquals(2, result.size()); // zone hidden, dgm+campus shown
    }

    @Test
    void testGetAllRateData_ZonalAccountant_NoZone() {
        mockYearFound();
        adminEmployee.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));
        when(zonalAccountantRepository.findActiveByEmployee(1)).thenReturn(Collections.emptyList());

        when(userAppSoldRepository.findDgmPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
    }

    @Test
    void testGetAllRateData_ZonalAccountant_ZoneIsNull() {
        mockYearFound();
        adminEmployee.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));

        ZonalAccountant za = new ZonalAccountant();
        za.setZone(null); // zone is null
        when(zonalAccountantRepository.findActiveByEmployee(1)).thenReturn(Collections.singletonList(za));

        when(userAppSoldRepository.findDgmPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
    }

    @Test
    void testGetAllRateData_Zone_Role() {
        mockYearFound();
        adminEmployee.setEmpStudApplicationRole("ZONE");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));
        when(zonalAccountantRepository.findActiveByEmployee(1)).thenReturn(Collections.emptyList());

        when(userAppSoldRepository.findDgmPerformanceForZoneAndYear(anyList(), anyInt(), any())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceForDgmAndYear(anyList(), anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
    }

    // ─── getAllRateData – DGM branches ────────────────────────────────────────

    @Test
    void testGetAllRateData_DGM_WithActiveCampuses() {
        mockYearFound();
        adminEmployee.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));

        Dgm activeDgm = new Dgm();
        activeDgm.setIsActive(1);
        Campus campus = new Campus();
        campus.setCampusId(101);
        activeDgm.setCampus(campus);

        when(dgmRepository.findByEmpId(1)).thenReturn(Collections.singletonList(activeDgm));
        when(userAppSoldRepository.findCampusPerformanceForDgmAndYear(anyList(), anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
        assertEquals(1, result.size()); // only campus
    }

    @Test
    void testGetAllRateData_DGM_InactiveDgm() {
        mockYearFound();
        adminEmployee.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));

        Dgm inactiveDgm = new Dgm();
        inactiveDgm.setIsActive(0); // inactive
        Campus campus = new Campus();
        campus.setCampusId(101);
        inactiveDgm.setCampus(campus);

        when(dgmRepository.findByEmpId(1)).thenReturn(Collections.singletonList(inactiveDgm));
        when(userAppSoldRepository.findCampusPerformanceForDgmAndYear(anyList(), anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
    }

    @Test
    void testGetAllRateData_DGM_NullCampus() {
        mockYearFound();
        adminEmployee.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));

        Dgm dgmNullCampus = new Dgm();
        dgmNullCampus.setIsActive(1);
        dgmNullCampus.setCampus(null); // null campus filtered out

        when(dgmRepository.findByEmpId(1)).thenReturn(Collections.singletonList(dgmNullCampus));
        when(userAppSoldRepository.findCampusPerformanceForDgmAndYear(anyList(), anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
    }

    @Test
    void testGetAllRateData_DGM_EmptyList() {
        mockYearFound();
        adminEmployee.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));
        when(dgmRepository.findByEmpId(1)).thenReturn(Collections.emptyList());
        when(userAppSoldRepository.findCampusPerformanceForDgmAndYear(anyList(), anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
    }

    @Test
    void testGetAllRateData_DivisionalOfficer_Role() {
        mockYearFound();
        adminEmployee.setEmpStudApplicationRole("DIVISIONAL_OFFICER");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));

        Dgm dgm = new Dgm();
        dgm.setIsActive(1);
        Campus campus = new Campus();
        campus.setCampusId(101);
        dgm.setCampus(campus);
        when(dgmRepository.findByEmpId(1)).thenReturn(Collections.singletonList(dgm));
        when(userAppSoldRepository.findCampusPerformanceForDgmAndYear(anyList(), anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
    }

    @Test
    void testGetAllRateData_EmployeeNotFound() {
        mockYearFound();
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.emptyList());
        when(userAppSoldRepository.findZonePerformanceNativeByYear(anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findDgmPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 1);
        assertNotNull(result);
    }

    // ─── generateYearWiseIssuedSoldPercentage ─────────────────────────────────

    @Test
    void testGenerateYearWiseIssuedSoldPercentage_Normal() {
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{1, 100L, 50L});
        when(userAppSoldRepository.getYearWiseIssuedAndSold()).thenReturn(rows);
        when(academicYearRepository.findAll()).thenReturn(Collections.singletonList(academicYear));

        GraphResponseDTO result = userAppSoldService.generateYearWiseIssuedSoldPercentage();
        assertNotNull(result);
        assertEquals(1, result.getGraphBarData().size());
        assertEquals(50, result.getGraphBarData().get(0).getSoldPercent());
        assertEquals(100, result.getGraphBarData().get(0).getIssuedPercent());
    }

    @Test
    void testGenerateYearWiseIssuedSoldPercentage_ZeroIssued() {
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{1, 0L, 0L}); // zero issued → soldPercent stays 0
        when(userAppSoldRepository.getYearWiseIssuedAndSold()).thenReturn(rows);
        when(academicYearRepository.findAll()).thenReturn(Collections.singletonList(academicYear));

        GraphResponseDTO result = userAppSoldService.generateYearWiseIssuedSoldPercentage();
        assertEquals(0, result.getGraphBarData().get(0).getSoldPercent());
    }

    @Test
    void testGenerateYearWiseIssuedSoldPercentage_NullValues() {
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{1, null, null}); // null issued and sold
        when(userAppSoldRepository.getYearWiseIssuedAndSold()).thenReturn(rows);
        when(academicYearRepository.findAll()).thenReturn(Collections.singletonList(academicYear));

        GraphResponseDTO result = userAppSoldService.generateYearWiseIssuedSoldPercentage();
        assertNotNull(result);
        assertEquals(0, result.getGraphBarData().get(0).getSoldPercent());
    }

    @Test
    void testGenerateYearWiseIssuedSoldPercentage_UnknownYear() {
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{999, 100L, 50L}); // year ID not in map
        when(userAppSoldRepository.getYearWiseIssuedAndSold()).thenReturn(rows);
        when(academicYearRepository.findAll()).thenReturn(Collections.singletonList(academicYear));

        GraphResponseDTO result = userAppSoldService.generateYearWiseIssuedSoldPercentage();
        assertEquals("Unknown Year", result.getGraphBarData().get(0).getYear());
    }

    // ─── getRoleBasedPerformance ──────────────────────────────────────────────

    @Test
    void testGetRoleBasedPerformance_ZonalAccountant() {
        adminEmployee.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));

        ZonalAccountant za = new ZonalAccountant();
        Zone z = new Zone();
        z.setZoneId(5);
        za.setZone(z);
        when(zonalAccountantRepository.findActiveByEmployee(1)).thenReturn(Collections.singletonList(za));

        Dgm dgm = new Dgm();
        Employee e = new Employee();
        e.setEmp_id(2);
        dgm.setEmployee(e);
        when(dgmRepository.findByZoneZoneIdAndIsActive(5, 1)).thenReturn(Collections.singletonList(dgm));
        when(userAppSoldRepository.findDgmPerformanceForZone(anyList())).thenReturn(new ArrayList<>());

        RateResponseDTO result = userAppSoldService.getRoleBasedPerformance(1);
        assertNotNull(result);
        assertEquals("dgm", result.getType());
        assertEquals("ZONE_DGM", result.getPermissionKey());
    }

    @Test
    void testGetRoleBasedPerformance_ZonalAccountant_EmptyDgms() {
        adminEmployee.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));

        ZonalAccountant za = new ZonalAccountant();
        Zone z = new Zone();
        z.setZoneId(5);
        za.setZone(z);
        when(zonalAccountantRepository.findActiveByEmployee(1)).thenReturn(Collections.singletonList(za));
        when(dgmRepository.findByZoneZoneIdAndIsActive(5, 1)).thenReturn(Collections.emptyList());

        RateResponseDTO result = userAppSoldService.getRoleBasedPerformance(1);
        assertNotNull(result);
        // Empty dgmEmpIds → returns empty RateResponseDTO
        assertTrue(result.getTopRated().getData().isEmpty());
    }

    @Test
    void testGetRoleBasedPerformance_ZonalAccountant_NotFound() {
        adminEmployee.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));
        when(zonalAccountantRepository.findActiveByEmployee(1)).thenReturn(Collections.emptyList());

        assertThrows(RuntimeException.class, () -> userAppSoldService.getRoleBasedPerformance(1));
    }

    @Test
    void testGetRoleBasedPerformance_DGM() {
        adminEmployee.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));

        Dgm dgm = new Dgm();
        Campus c = new Campus();
        c.setCampusId(101);
        dgm.setCampus(c);
        when(dgmRepository.findActiveByEmpId(1)).thenReturn(Optional.of(dgm));
        when(userAppSoldRepository.findCampusPerformanceForDgm(anyList())).thenReturn(new ArrayList<>());

        RateResponseDTO result = userAppSoldService.getRoleBasedPerformance(1);
        assertNotNull(result);
        assertEquals("campus", result.getType());
    }

    @Test
    void testGetRoleBasedPerformance_DGM_NotFound() {
        adminEmployee.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));
        when(dgmRepository.findActiveByEmpId(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> userAppSoldService.getRoleBasedPerformance(1));
    }

    @Test
    void testGetRoleBasedPerformance_Unsupported_Role() {
        adminEmployee.setEmpStudApplicationRole("CAMPUS");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));

        RateResponseDTO result = userAppSoldService.getRoleBasedPerformance(1);
        assertEquals("NO_PERMISSION", result.getPermissionKey());
    }

    @Test
    void testGetRoleBasedPerformance_NullEmployee() {
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.emptyList());
        assertThrows(RuntimeException.class, () -> userAppSoldService.getRoleBasedPerformance(1));
    }

    @Test
    void testGetRoleBasedPerformance_NullRole() {
        adminEmployee.setEmpStudApplicationRole(null);
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(adminEmployee));

        assertThrows(RuntimeException.class, () -> userAppSoldService.getRoleBasedPerformance(1));
    }

    // ─── processAnalytics – all-zero data (alphabetic sorting) ───────────────

    @Test
    void testProcessAnalytics_AllZero_AlphabeticSort() {
        mockYearFound();

        List<Object[]> raw = new ArrayList<>();
        raw.add(new Object[]{"E Zone", 0.0});
        raw.add(new Object[]{"A Zone", 0.0});
        raw.add(new Object[]{"C Zone", 0.0});
        raw.add(new Object[]{"B Zone", 0.0});
        raw.add(new Object[]{"D Zone", 0.0});

        when(userAppSoldRepository.findZonePerformanceNativeByYear(anyInt())).thenReturn(raw);
        when(userAppSoldRepository.findDgmPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 0);
        RateResponseDTO zoneRate = result.get(0);

        // Top 4 alphabetically: A,B,C,D
        assertEquals("A Zone", zoneRate.getTopRated().getData().get(0).getName());
        assertEquals("D Zone", zoneRate.getTopRated().getData().get(3).getName());
        // Drop 4: last 4 alphabetically: B,C,D,E
        assertEquals("B Zone", zoneRate.getDropRated().getData().get(0).getName());
    }

    @Test
    void testProcessAnalytics_MixedPercentages() {
        mockYearFound();

        List<Object[]> raw = new ArrayList<>();
        raw.add(new Object[]{"Zone A", 90.0});
        raw.add(new Object[]{"Zone B", 10.0});
        raw.add(new Object[]{"Zone C", 50.0});

        when(userAppSoldRepository.findZonePerformanceNativeByYear(anyInt())).thenReturn(raw);
        when(userAppSoldRepository.findDgmPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 0);
        RateResponseDTO zoneRate = result.get(0);
        // Top 4: highest first = Zone A (90), Zone C (50), Zone B (10)
        assertEquals("Zone A", zoneRate.getTopRated().getData().get(0).getName());
        // Drop 4: lowest first = Zone B (10)
        assertEquals("Zone B", zoneRate.getDropRated().getData().get(0).getName());
    }

    @Test
    void testProcessAnalytics_EmptyData() {
        mockYearFound();
        when(userAppSoldRepository.findZonePerformanceNativeByYear(anyInt())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findDgmPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());
        when(userAppSoldRepository.findCampusPerformanceNativeByYear(anyInt(), any())).thenReturn(new ArrayList<>());

        List<RateResponseDTO> result = userAppSoldService.getAllRateData(null, 0);
        RateResponseDTO zoneRate = result.get(0);
        assertTrue(zoneRate.getTopRated().getData().isEmpty());
        assertTrue(zoneRate.getDropRated().getData().isEmpty());
    }

    // ─── getRole() ────────────────────────────────────────────────────────────

    @Test
    void testGetRole_NullEmployee() {
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.emptyList());
        // Called indirectly through getRoleBasedPerformance
        assertThrows(RuntimeException.class, () -> userAppSoldService.getRoleBasedPerformance(1));
    }
}
