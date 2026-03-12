package com.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.*;
import java.time.LocalDate;
import java.lang.reflect.Method;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.application.dto.*;
import com.application.entity.*;
import com.application.repository.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ApplicationAnalyticsServiceTest {

    @InjectMocks
    private ApplicationAnalyticsService analyticsService;

    @Mock private UserAppSoldRepository userAppSoldRepository;
    @Mock private AppStatusTrackRepository appStatusTrackRepository;
    @Mock private AcademicYearRepository academicYearRepository;
    @Mock private SCEmployeeRepository scEmployeeRepository;
    @Mock private ZonalAccountantRepository zonalAccountantRepository;
    @Mock private DgmRepository dgmRepository;
    @Mock private CampusRepository campusRepository;
    @Mock private DistributionRepository distributionRepository;
    @Mock private ZoneRepository zoneRepository;
    @Mock private AppStatusTrackViewRepository appStatusTrackViewRepository;
    @Mock private AdminAppRepository adminAppRepository;

    private AcademicYear defaultYear;

    @BeforeEach
    void setUp() {
        defaultYear = new AcademicYear();
        defaultYear.setAcdcYearId(1);
        defaultYear.setYear(2025);
        defaultYear.setAcademicYear("2025-26");

        doReturn(Optional.of(defaultYear)).when(academicYearRepository).findByYearAndIsActive(anyInt(), anyInt());
        doReturn(Optional.of(defaultYear)).when(academicYearRepository).findById(anyInt());
        doReturn(Collections.singletonList(defaultYear)).when(academicYearRepository).findByAcdcYearIdIn(anyList());
    }

    // --- HELPERS ---
    private void stubZoneAnalytics(int zoneId) {
        when(userAppSoldRepository.getSalesSummaryByZoneId(eq(zoneId), anyInt()))
                .thenReturn(Optional.of(new GraphSoldSummaryDTO(80L, 40L)));
        when(userAppSoldRepository.findDistinctYearIdsByZoneId(zoneId))
                .thenReturn(Collections.singletonList(1));
        when(distributionRepository.sumAdminToDgmDistributionByZoneAndYear(eq(zoneId), anyInt())).thenReturn(Optional.of(0));
        when(distributionRepository.sumAdminToCampusDistributionByZoneAndYear(eq(zoneId), anyInt())).thenReturn(Optional.of(0));
        when(appStatusTrackRepository.findDistinctYearIdsByZoneId(zoneId)).thenReturn(Collections.singletonList(1));
        when(appStatusTrackRepository.getMetricsByZoneIdAndYear(eq(zoneId), anyInt()))
                .thenReturn(Optional.of(new MetricsAggregateDTO(80L, 40L, 30L, 10L, 3L, 1L, 70L)));
        when(appStatusTrackRepository.getProMetricByZoneId_FromStatus(eq(zoneId), anyInt())).thenReturn(Optional.of(40L));
    }

    private void stubCampusAnalytics(int campusId) {
        when(userAppSoldRepository.getSalesSummaryByCampusIdAndYear(eq(campusId), anyInt()))
                .thenReturn(Optional.of(new GraphSoldSummaryDTO(50L, 30L)));
        when(userAppSoldRepository.findDistinctYearIdsByCampusId(campusId))
                .thenReturn(Collections.singletonList(1));
        when(appStatusTrackRepository.findDistinctYearIdsByCampusWithType4((long) campusId))
                .thenReturn(Collections.singletonList(1));
        when(appStatusTrackRepository.getMetricsByCampusAndYearWithType4(eq((long) campusId), anyInt()))
                .thenReturn(Optional.of(new MetricsAggregateDTO(50L, 30L, 20L, 10L, 3L, 1L, 45L)));
        when(appStatusTrackRepository.getProMetricByCampusId_FromStatus(eq(campusId), anyInt())).thenReturn(Optional.of(30L));
    }

    private void stubDgmAnalytics(int empId, List<Integer> campusIds, int zoneId) {
        when(dgmRepository.findCampusIdsByEmployeeId(empId)).thenReturn(campusIds);
        when(dgmRepository.findZoneIdByEmpId(empId)).thenReturn(Optional.of(zoneId));
        List<Object[]> salesData = new ArrayList<>();
        salesData.add(new Object[]{100L, 60L});
        when(userAppSoldRepository.getSalesSummaryByCampusListWithEntity4Raw(anyList(), anyInt())).thenReturn(salesData);
        when(userAppSoldRepository.findDistinctYearIdsByCampusIds(anyList())).thenReturn(Collections.singletonList(1));
        when(distributionRepository.sumAdminToCampusDistributionByCampusIdsAndYear(anyList(), anyInt())).thenReturn(Optional.of(0));
        when(distributionRepository.sumZoneToCampusDistributionByCampusIdsAndYear(anyList(), anyInt())).thenReturn(Optional.of(0));
        when(appStatusTrackRepository.findDistinctYearIdsByCampusIdsForDgm(anyList(), anyInt())).thenReturn(Collections.singletonList(1));
        when(distributionRepository.findDistinctYearIdsForDgmCampuses(anyInt(), anyList())).thenReturn(Collections.singletonList(1));
        when(appStatusTrackRepository.getMetricsByCampusIdsAndYearForDgm(anyList(), anyInt(), anyInt()))
                .thenReturn(Optional.of(new MetricsAggregateDTO(100L, 60L, 40L, 10L, 5L, 2L, 90L)));
        when(appStatusTrackRepository.getSoldConfirmedUnavailableDamagedByCampusIdsAndYearForDgm(anyList(), anyInt(), anyInt()))
                .thenReturn(Optional.of(new MetricsAggregateDTO(0L, 60L, 40L, 0L, 5L, 2L, 0L)));
        when(appStatusTrackRepository.getProMetricByCampusIds_FromStatus(anyList(), anyInt())).thenReturn(Optional.of(50L));
    }

    // --- TESTS ---

    @Test
    void testGetDistinctAppAmounts_Success() {
        when(adminAppRepository.findDistinctAppAmounts()).thenReturn(Arrays.asList(100.0, 200.0));
        List<Double> result = analyticsService.getDistinctAppAmounts();
        assertEquals(2, result.size());
    }

    @Test
    void testGetDistinctAppAmounts_ExceptionHandled() {
        when(adminAppRepository.findDistinctAppAmounts()).thenThrow(new RuntimeException("DB Error"));
        List<Double> result = analyticsService.getDistinctAppAmounts();
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllCampuses_NullCategory() {
        GenericDropdownDTO c1 = new GenericDropdownDTO(1, "Campus A");
        when(campusRepository.findAllActiveCampusesForDropdown()).thenReturn(Collections.singletonList(c1));
        List<GenericDropdownDTO> result = analyticsService.getAllCampuses(null);
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllCampuses_WithCategoryMatch() {
        GenericDropdownDTO c1 = new GenericDropdownDTO(1, "Campus A");
        when(campusRepository.findAllActiveCampusesForDropdown()).thenReturn(Collections.singletonList(c1));
        Campus campusEntity = new Campus();
        campusEntity.setCampusId(1);
        BusinessType bt = new BusinessType();
        bt.setBusinessTypeName("Junior College");
        campusEntity.setBusinessType(bt);
        when(campusRepository.findById(1)).thenReturn(Optional.of(campusEntity));
        List<GenericDropdownDTO> result = analyticsService.getAllCampuses("college");
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllZones_ZoneNotFound() {
        GenericDropdownDTO z1 = new GenericDropdownDTO(99, "Ghost Zone");
        when(zoneRepository.findAllActiveZonesForDropdown()).thenReturn(Collections.singletonList(z1));
        when(zoneRepository.findById(99)).thenReturn(Optional.empty());
        List<GenericDropdownDTO> result = analyticsService.getAllZones("college");
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAcademicYearInfo_CurrentYearFound() {
        AcademicYear cy = new AcademicYear();
        cy.setAcdcYearId(10); cy.setYear(2025); cy.setAcademicYear("2025-26");
        when(academicYearRepository.findByYearAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(cy));
        AcademicYearInfoDTO result = analyticsService.getAcademicYearInfo();
        assertNotNull(result.getCurrentYear());
        assertEquals(10, result.getCurrentYear().getAcdcYearId());
    }

    @Test
    void testGetAcademicYearInfo_NotFound() {
        when(academicYearRepository.findByYearAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());
        AcademicYearInfoDTO result = analyticsService.getAcademicYearInfo();
        assertNull(result.getCurrentYear().getAcdcYearId());
    }

    @Test
    void testGetRollupAnalytics_DGM() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(101); emp.setEmpStudApplicationRole("DGM"); emp.setDesignationName("DGM");
        when(scEmployeeRepository.findByEmpId(101)).thenReturn(Collections.singletonList(emp));
        stubDgmAnalytics(101, Arrays.asList(501), 3);
        CombinedAnalyticsDTO result = analyticsService.getRollupAnalytics(101);
        assertEquals("DGM", result.getRole());
    }

    @Test
    void testGetRollupAnalytics_Zonal_NoRecords() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(1); emp.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(emp));
        when(zonalAccountantRepository.findActiveByEmployee(1)).thenReturn(null);
        CombinedAnalyticsDTO result = analyticsService.getRollupAnalytics(1);
        assertEquals("Not mapped to a Zone", result.getEntityName());
    }

    @Test
    void testGetRollupAnalytics_Pro_InvalidCampus() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(1); emp.setEmpStudApplicationRole("PRO"); emp.setEmpCampusId(0);
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(emp));
        CombinedAnalyticsDTO result = analyticsService.getRollupAnalytics(1);
        assertEquals("Employee not mapped to a Campus", result.getEntityName());
    }

    @Test
    void testGetRollupAnalytics_ZonalAccountant_NullZoneName() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(204); emp.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findByEmpId(204)).thenReturn(Collections.singletonList(emp));
        ZonalAccountant za = new ZonalAccountant();
        Zone zone = new Zone(); zone.setZoneId(7); zone.setZoneName(null);
        za.setZone(zone);
        when(zonalAccountantRepository.findActiveByEmployee(204)).thenReturn(Collections.singletonList(za));
        stubZoneAnalytics(7);
        CombinedAnalyticsDTO result = analyticsService.getRollupAnalytics(204);
        assertEquals("Zone 7", result.getEntityName());
    }

    @Test
    void testGetRollupAnalytics_PRO_NullCampusName() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(305); emp.setEmpStudApplicationRole("PRO"); emp.setEmpCampusId(401); emp.setCampusName(null);
        when(scEmployeeRepository.findByEmpId(305)).thenReturn(Collections.singletonList(emp));
        stubCampusAnalytics(401);
        CombinedAnalyticsDTO result = analyticsService.getRollupAnalytics(305);
        assertEquals("Campus 401", result.getEntityName());
    }

    @Test
    void testGetAnalyticsForEmployee_DGM() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(50); emp.setEmpStudApplicationRole("DGM");
        emp.setFirstName("John"); emp.setLastName("Doe");
        when(scEmployeeRepository.findByEmpId(50)).thenReturn(Collections.singletonList(emp));
        when(userAppSoldRepository.getSalesSummaryByDgm(eq(50), anyInt())).thenReturn(Optional.of(new GraphSoldSummaryDTO(100L, 60L)));
        when(userAppSoldRepository.findDistinctYearIdsByDgm(50)).thenReturn(Collections.singletonList(1));
        when(appStatusTrackRepository.getMetricsByEmployeeAndYear(anyLong(), anyInt()))
                .thenReturn(Optional.of(new MetricsAggregateDTO(100L, 60L, 40L, 10L, 5L, 2L, 90L)));
        when(appStatusTrackRepository.findDistinctYearIdsByEmployee(anyLong())).thenReturn(Collections.singletonList(1));
        when(userAppSoldRepository.getProMetricByDgm(eq(50), anyInt())).thenReturn(Optional.of(60L));
        CombinedAnalyticsDTO result = analyticsService.getAnalyticsForEmployee(50);
        assertEquals("DGM", result.getRole());
    }

    @Test
    void testGetFlexibleGraphData_AllNull() {
        List<Object[]> data = new ArrayList<>(); data.add(new Object[]{1, 500L, 300L});
        when(appStatusTrackRepository.getYearWiseMetricsAllTime()).thenReturn(data);
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, null, null);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_ZoneAndAmount() {
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByZoneAndAmountWithDistinct(anyInt(), anyFloat()))
                .thenReturn(Collections.singletonList(new Object[]{1, 100L, 50L}));
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(1, null, null, 500.0f, null);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_CampusIds() {
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByCampusListAndAmountWithEntity4(anyList(), anyFloat()))
                .thenReturn(Collections.singletonList(new Object[]{1, 180L, 90L}));
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, Arrays.asList(101, 102), null, 500.0f, null);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_EmpId_Admin() {
        SCEmployeeEntity emp = new SCEmployeeEntity(); emp.setEmpId(1); emp.setEmpStudApplicationRole("ADMIN");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(emp));
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 500.0f, 1);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_Fallback_LatestYear() {
        when(academicYearRepository.findByYearAndIsActive(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(appStatusTrackRepository.findLatestYearId()).thenReturn(5);
        List<Object[]> data = new ArrayList<>(); data.add(new Object[]{5, 100L, 50L});
        when(appStatusTrackRepository.getYearWiseMetricsAllTime()).thenReturn(data);
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, null, null);
        assertNotNull(result);
    }

    @Test
    void testGetMetricsData_Fallback_YearFetcher() {
        doReturn(Optional.empty()).when(academicYearRepository).findByYearAndIsActive(anyInt(), eq(1));
        doReturn(Arrays.asList(1, 2, 3)).when(appStatusTrackRepository).findDistinctYearIdsByZoneId(anyInt());
        doReturn(Optional.of(defaultYear)).when(academicYearRepository).findById(3);
        CombinedAnalyticsDTO result = analyticsService.getZoneAnalytics(1L);
        assertNotNull(result);
    }

    @Test
    void testGetMetricsData_ExceptionHandled() {
        stubZoneAnalytics(1);
        doThrow(new RuntimeException("Test Exception")).when(appStatusTrackRepository).getMetricsByZoneIdAndYear(anyInt(), anyInt());
        CombinedAnalyticsDTO result = analyticsService.getZoneAnalytics(1L);
        assertTrue(result.getMetricsData().getMetrics().isEmpty());
    }

    @Test
    void testGetEmployeeAnalytics_EmptyUserAppSold() {
        when(dgmRepository.findCampusIdsByEmployeeId(202)).thenReturn(Arrays.asList(601));
        when(dgmRepository.findZoneIdByEmpId(202)).thenReturn(Optional.of(10));
        when(userAppSoldRepository.getSalesSummaryByCampusListWithEntity4Raw(anyList(), anyInt())).thenReturn(Collections.emptyList());
        when(appStatusTrackRepository.getMetricsByCampusIdsAndYearForDgm(anyList(), anyInt(), anyInt())).thenReturn(Optional.of(new MetricsAggregateDTO()));
        CombinedAnalyticsDTO result = analyticsService.getEmployeeAnalytics(202L);
        assertNotNull(result);
    }

    @Test
    void testGetEmployeeAnalytics_NullZoneId() {
        when(dgmRepository.findCampusIdsByEmployeeId(201)).thenReturn(Arrays.asList(501));
        when(dgmRepository.findZoneIdByEmpId(201)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> analyticsService.getEmployeeAnalytics(201L));
    }

    @Test
    void testGetEmployeeAnalytics_CombinedYears() {
        when(dgmRepository.findCampusIdsByEmployeeId(203)).thenReturn(Arrays.asList(701));
        when(dgmRepository.findZoneIdByEmpId(203)).thenReturn(Optional.of(12));
        when(appStatusTrackRepository.findDistinctYearIdsByCampusIdsForDgm(anyList(), anyInt())).thenReturn(Arrays.asList(1));
        when(distributionRepository.findDistinctYearIdsForDgmCampuses(anyInt(), anyList())).thenReturn(Arrays.asList(2));
        stubDgmAnalytics(203, Arrays.asList(701), 12);
        CombinedAnalyticsDTO result = analyticsService.getEmployeeAnalytics(203L);
        assertNotNull(result);
    }

    // --- UTILITY TESTS ---

    @Test
    void testUtility_CalculatePercentageChange() throws Exception {
        java.lang.reflect.Method m = ApplicationAnalyticsService.class.getDeclaredMethod("calculatePercentageChange", double.class, double.class);
        m.setAccessible(true);
        assertEquals(100.0, (double)m.invoke(analyticsService, 5.0, 0.0));
        assertEquals(0.0, (double)m.invoke(analyticsService, 0.0, 0.0));
        assertEquals(-100.0, (double)m.invoke(analyticsService, 0.0, 10.0));
        assertEquals(20.0, (double)m.invoke(analyticsService, 120.0, 100.0));
    }

    @Test
    void testUtility_Clamp() throws Exception {
        java.lang.reflect.Method m = ApplicationAnalyticsService.class.getDeclaredMethod("clamp", double.class);
        m.setAccessible(true);
        assertEquals(100, (int)m.invoke(analyticsService, 150.0));
        assertEquals(-100, (int)m.invoke(analyticsService, -150.0));
        assertEquals(50, (int)m.invoke(analyticsService, 50.0));
    }

    @Test
    void testUtility_GetChangeDirection() throws Exception {
        java.lang.reflect.Method m = ApplicationAnalyticsService.class.getDeclaredMethod("getChangeDirection", double.class);
        m.setAccessible(true);
        assertEquals("up", (String)m.invoke(analyticsService, 10.0));
        assertEquals("down", (String)m.invoke(analyticsService, -10.0));
        assertEquals("neutral", (String)m.invoke(analyticsService, 0.0));
    }

    @Test
    void testUtility_GetAcdcYearId() throws Exception {
        when(academicYearRepository.findByYear(2025)).thenReturn(Optional.of(defaultYear));
        java.lang.reflect.Method m = ApplicationAnalyticsService.class.getDeclaredMethod("getAcdcYearId", int.class);
        m.setAccessible(true);
        assertEquals(1, (int)m.invoke(analyticsService, 2025));
        when(academicYearRepository.findByYear(999)).thenReturn(Optional.empty());
        assertEquals(0, (int)m.invoke(analyticsService, 999));
    }

    @Test
    void testGetAllDgmEmployees_CampusNotFound() {
        List<Object[]> rows = new ArrayList<>(); rows.add(new Object[]{1, "DGM 1", 999});
        when(dgmRepository.findAllDgmEmployeesWithCampusId()).thenReturn(rows);
        when(campusRepository.findById(999)).thenReturn(Optional.empty());
        List<GenericDropdownDTO_Dgm> result = analyticsService.getAllDgmEmployees("school");
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllCampuses_BusinessTypeIsNull() {
        GenericDropdownDTO c1 = new GenericDropdownDTO(1, "Campus A");
        when(campusRepository.findAllActiveCampusesForDropdown()).thenReturn(Collections.singletonList(c1));
        Campus campusEntity = new Campus();
        campusEntity.setCampusId(1);
        campusEntity.setBusinessType(null); // BusinessType is null branch
        when(campusRepository.findById(1)).thenReturn(Optional.of(campusEntity));
        List<GenericDropdownDTO> result = analyticsService.getAllCampuses("college");
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAcademicYearInfo_NextYearNotFound() {
        AcademicYear cy = new AcademicYear();
        cy.setAcdcYearId(10); cy.setYear(2025); cy.setAcademicYear("2025-26");
        when(academicYearRepository.findByYearAndIsActive(eq(2025), eq(1))).thenReturn(Optional.of(cy));
        when(academicYearRepository.findByYearAndIsActive(eq(2026), eq(1))).thenReturn(Optional.empty()); // next year not found
        AcademicYearInfoDTO result = analyticsService.getAcademicYearInfo();
        assertNull(result.getNextYear().getAcdcYearId());
    }

    @Test
    void testGetRollupAnalytics_UnknownRole_MappedToCampus() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(400); emp.setEmpStudApplicationRole("TEACHER"); emp.setEmpCampusId(201); emp.setCampusName("School");
        when(scEmployeeRepository.findByEmpId(400)).thenReturn(Collections.singletonList(emp));
        stubCampusAnalytics(201);
        CombinedAnalyticsDTO result = analyticsService.getRollupAnalytics(400);
        assertEquals("TEACHER", result.getRole());
    }

    // --- NEW TESTS FOR getFlexibleGraphData ---

    @Test
    void testGetFlexibleGraphData_ZoneAndSingleCampusAndAmount() {
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByZoneCampusAndAmount(anyInt(), anyInt(), anyFloat()))
                .thenReturn(Collections.singletonList(new Object[]{1, 100L, 50L}));
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(1, null, 10, 500.0f, null);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_ZoneAndCampusListAndAmount() {
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByZoneCampusListAndAmountWithEntity4(anyInt(), anyList(), anyFloat()))
                .thenReturn(Collections.singletonList(new Object[]{1, 100L, 50L}));
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(1, Arrays.asList(10, 20), null, 500.0f, null);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_SingleCampusAndAmount() {
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByCampusAndAmount(anyInt(), anyFloat()))
                .thenReturn(Collections.singletonList(new Object[]{1, 100L, 50L}));
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, 10, 500.0f, null);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_ZoneAndSingleCampus() {
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByZoneCampus(anyInt(), anyInt()))
                .thenReturn(Collections.singletonList(new Object[]{1, 100L, 50L}));
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(1, null, 10, null, null);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_ZoneAndCampuses() {
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByZoneCampusListWithEntity4(anyInt(), anyList()))
                .thenReturn(Collections.singletonList(new Object[]{1, 100L, 50L}));
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(1, Arrays.asList(10, 20), null, null, null);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_SingleCampusOnly() {
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByCampus(anyInt()))
                .thenReturn(Collections.singletonList(new Object[]{1, 100L, 50L}));
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, 10, null, null);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_CampusesOnly() {
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByCampusListWithEntity4(anyList()))
                .thenReturn(Collections.singletonList(new Object[]{1, 100L, 50L}));
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, Arrays.asList(10, 20), null, null, null);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_ZoneOnly() {
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByZone(anyInt()))
                .thenReturn(Collections.singletonList(new Object[]{1, 100L, 50L}));
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(1, null, null, null, null);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_EmpId_ZonalAccountant() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(2); emp.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findByEmpId(2)).thenReturn(Collections.singletonList(emp));
        
        ZonalAccountant za = new ZonalAccountant();
        Zone z = new Zone(); z.setZoneId(1);
        za.setZone(z);
        when(zonalAccountantRepository.findActiveByEmployee(2)).thenReturn(Collections.singletonList(za));
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 500.0f, 2);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_EmpId_ZonalAccountant_NotFound() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(2); emp.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findByEmpId(2)).thenReturn(Collections.singletonList(emp));
        when(zonalAccountantRepository.findActiveByEmployee(2)).thenReturn(null);
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 500.0f, 2);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_EmpId_DGM() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(3); emp.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findByEmpId(3)).thenReturn(Collections.singletonList(emp));
        when(dgmRepository.findCampusIdsByEmployeeId(3)).thenReturn(Arrays.asList(10));
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 500.0f, 3);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_EmpId_DGM_NotFound() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(3); emp.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findByEmpId(3)).thenReturn(Collections.singletonList(emp));
        when(dgmRepository.findCampusIdsByEmployeeId(3)).thenReturn(null);
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 500.0f, 3);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_EmpId_PRO() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(4); emp.setEmpStudApplicationRole("PRO"); emp.setEmpCampusId(10);
        when(scEmployeeRepository.findByEmpId(4)).thenReturn(Collections.singletonList(emp));
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 500.0f, 4);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_EmpId_Unknown() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(5); emp.setEmpStudApplicationRole("TEACHER");
        when(scEmployeeRepository.findByEmpId(5)).thenReturn(Collections.singletonList(emp));
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 500.0f, 5);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_EmpNotFound() {
        when(scEmployeeRepository.findByEmpId(999)).thenReturn(Collections.emptyList());
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 500.0f, 999);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_EmpNullRole() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(100); emp.setEmpStudApplicationRole(null);
        when(scEmployeeRepository.findByEmpId(100)).thenReturn(Collections.singletonList(emp));
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 500.0f, 100);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_AmountOnly() {
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByAmount(anyFloat()))
                .thenReturn(Collections.singletonList(new Object[]{1, 100L, 50L}));
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 250.0f, null);
        assertNotNull(result);
    }

    @Test
    void testGetRollupAnalytics_InvalidEmployee() {
        when(scEmployeeRepository.findByEmpId(777)).thenReturn(Collections.emptyList());
        CombinedAnalyticsDTO result = analyticsService.getRollupAnalytics(777);
        assertEquals("Invalid Employee", result.getRole());
    }

    @Test
    void testGetGraphDataByZoneIdAndAmount() {
        when(userAppSoldRepository.getSalesSummaryByZoneAndAmount(anyInt(), anyInt(), anyFloat()))
                .thenReturn(Optional.of(new GraphSoldSummaryDTO(100L, 50L)));
        when(userAppSoldRepository.findDistinctYearIdsByZoneAndAmount(anyInt(), anyFloat()))
                .thenReturn(Arrays.asList(1));
        GraphDTO result = analyticsService.getGraphDataByZoneIdAndAmount(1, 500.0f);
        assertNotNull(result);
    }

    @Test
    void testGetGraphDataByZoneIdAndAmount_Nulls() {
        GraphDTO result = analyticsService.getGraphDataByZoneIdAndAmount(null, 500.0f);
        assertEquals("Error: Zone ID and Amount must be provided.", result.getTitle());
    }

    @Test
    void testGetGraphDataByCampusIdAndAmount() {
        when(userAppSoldRepository.getSalesSummaryByCampusAndAmount(anyInt(), anyInt(), anyFloat()))
                .thenReturn(Optional.of(new GraphSoldSummaryDTO(100L, 50L)));
        when(userAppSoldRepository.findDistinctYearIdsByCampusAndAmount(anyInt(), anyFloat()))
                .thenReturn(Arrays.asList(1));
        GraphDTO result = analyticsService.getGraphDataByCampusIdAndAmount(1, 500.0f);
        assertNotNull(result);
    }

    @Test
    void testGetGraphDataByCampusIdAndAmount_Nulls() {
        GraphDTO result = analyticsService.getGraphDataByCampusIdAndAmount(null, 500.0f);
        assertEquals("Error: Campus ID and Amount must be provided.", result.getTitle());
    }

    @Test
    void testGetAnalyticsForEmployee_Invalid() {
        when(scEmployeeRepository.findByEmpId(999)).thenReturn(Collections.emptyList());
        CombinedAnalyticsDTO result = analyticsService.getAnalyticsForEmployee(999);
        assertEquals("Invalid Employee", result.getRole());
    }

    @Test
    void testGetAnalyticsForEmployee_NullRole() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(999); emp.setEmpStudApplicationRole(null);
        when(scEmployeeRepository.findByEmpId(999)).thenReturn(Collections.singletonList(emp));
        CombinedAnalyticsDTO result = analyticsService.getAnalyticsForEmployee(999);
        assertEquals("Null Role", result.getRole());
    }

    @Test
    void testGetAnalyticsForEmployee_ZonalAccountant() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(10); emp.setEmpStudApplicationRole("ZONAL ACCOUNTANT"); emp.setZoneId(1); emp.setZoneName("North");
        when(scEmployeeRepository.findByEmpId(10)).thenReturn(Collections.singletonList(emp));
        stubZoneAnalytics(1);
        CombinedAnalyticsDTO result = analyticsService.getAnalyticsForEmployee(10);
        assertEquals("Zonal Account", result.getRole()); // Because code uses "Zonal Account" for this
    }

    @Test
    void testGetAnalyticsForEmployee_PRO() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(11); emp.setEmpStudApplicationRole("PRO"); emp.setEmpCampusId(5); emp.setCampusName("Main");
        when(scEmployeeRepository.findByEmpId(11)).thenReturn(Collections.singletonList(emp));
        stubCampusAnalytics(5);
        CombinedAnalyticsDTO result = analyticsService.getAnalyticsForEmployee(11);
        assertEquals("PRO", result.getRole());
    }

    @Test
    void testGetAnalyticsForEmployee_UnknownRole() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(12); emp.setEmpStudApplicationRole("UNKNOWN");
        when(scEmployeeRepository.findByEmpId(12)).thenReturn(Collections.singletonList(emp));
        CombinedAnalyticsDTO result = analyticsService.getAnalyticsForEmployee(12);
        assertEquals("UNKNOWN", result.getRole());
    }

    @Test
    void testGetEmployeeAnalytics_NoCampuses() {
        when(dgmRepository.findCampusIdsByEmployeeId(13)).thenReturn(Collections.emptyList());
        assertThrows(RuntimeException.class, () -> analyticsService.getEmployeeAnalytics(13L));
    }

    @Test
    void testGetEmployeeAnalytics_NoZone() {
        when(dgmRepository.findCampusIdsByEmployeeId(14)).thenReturn(Arrays.asList(1, 2));
        when(dgmRepository.findZoneIdByEmpId(14)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> analyticsService.getEmployeeAnalytics(14L));
    }

    @Test
    void testGetCampusAnalytics_DirectEndpoint() {
        stubCampusAnalytics(20);
        CombinedAnalyticsDTO result = analyticsService.getCampusAnalytics((long) 20); // calls with null proEmpId
        assertNotNull(result);
    }

    @Test
    void testGetCampusAnalytics_PROHasDistributed() {
        stubCampusAnalytics(21);
        when(distributionRepository.sumProDistributionByEmpIdAndYear(eq(50), anyInt())).thenReturn(Optional.of(10));
        CombinedAnalyticsDTO result = analyticsService.getCampusAnalytics((long) 21, 50);
        assertNotNull(result);
    }

    @Test
    void testGetCampusAnalytics_PRONotDistributed() {
        stubCampusAnalytics(22);
        when(distributionRepository.sumProDistributionByEmpIdAndYear(eq(51), anyInt())).thenReturn(Optional.of(0));
        CombinedAnalyticsDTO result = analyticsService.getCampusAnalytics((long) 22, 51);
        assertNotNull(result);
    }

    // --- TESTS FOR PRIVATE METHODS VIA REFLECTION ---

    @Test
    void testGetDgmDirectAnalytics() throws Exception {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(300); emp.setDesignationName("DGM");
        
        Dgm dgm = new Dgm();
        Campus c = new Campus(); c.setCampusId(10);
        dgm.setCampus(c);
        
        when(dgmRepository.findAllByEmployeeId(300)).thenReturn(Collections.singletonList(dgm));
        when(appStatusTrackRepository.findDistinctYearIdsByCampusIds(anyList())).thenReturn(Collections.singletonList(1));
        when(appStatusTrackRepository.getMetricsByCampusIdsAndYear(anyList(), anyInt()))
                .thenReturn(Optional.of(new MetricsAggregateDTO(10L, 5L, 3L, 2L, 0L, 0L, 8L)));
        when(appStatusTrackRepository.getProMetricByCampusIds_FromStatus(anyList(), anyInt())).thenReturn(Optional.of(5L));

        java.lang.reflect.Method m = ApplicationAnalyticsService.class.getDeclaredMethod("getDgmDirectAnalytics", SCEmployeeEntity.class);
        m.setAccessible(true);
        CombinedAnalyticsDTO result = (CombinedAnalyticsDTO) m.invoke(analyticsService, emp);
        assertEquals("DGM", result.getRole());
        assertEquals(300, result.getEntityId());
    }

    @Test
    void testGetDgmDirectAnalytics_Empty() throws Exception {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(301); emp.setDesignationName("DGM");
        
        when(dgmRepository.findAllByEmployeeId(301)).thenReturn(Collections.emptyList());

        java.lang.reflect.Method m = ApplicationAnalyticsService.class.getDeclaredMethod("getDgmDirectAnalytics", SCEmployeeEntity.class);
        m.setAccessible(true);
        CombinedAnalyticsDTO result = (CombinedAnalyticsDTO) m.invoke(analyticsService, emp);
        assertEquals("No Campuses mapped to this DGM", result.getEntityName());
    }

    @Test
    void testGetZonalDirectAnalytics() throws Exception {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(400); emp.setDesignationName("ZONAL ACCOUNTANT");
        
        ZonalAccountant za = new ZonalAccountant();
        Zone z = new Zone(); z.setZoneId(5); z.setZoneName("South Zone");
        za.setZone(z);
        
        when(zonalAccountantRepository.findActiveByEmployee(400)).thenReturn(Collections.singletonList(za));
        when(appStatusTrackRepository.findDistinctYearIdsByZoneId(5)).thenReturn(Collections.singletonList(1));
        when(appStatusTrackRepository.getMetricsByZoneIdAndYear(eq(5), anyInt()))
                .thenReturn(Optional.of(new MetricsAggregateDTO(10L, 5L, 3L, 2L, 0L, 0L, 8L)));
        when(appStatusTrackRepository.getProMetricByZoneId_FromStatus(eq(5), anyInt())).thenReturn(Optional.of(5L));

        java.lang.reflect.Method m = ApplicationAnalyticsService.class.getDeclaredMethod("getZonalDirectAnalytics", SCEmployeeEntity.class);
        m.setAccessible(true);
        CombinedAnalyticsDTO result = (CombinedAnalyticsDTO) m.invoke(analyticsService, emp);
        assertEquals("Zonal Accountant", result.getRole());
        assertEquals("South Zone", result.getEntityName());
    }

    @Test
    void testGetZonalDirectAnalytics_Empty() throws Exception {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(401); emp.setDesignationName("ZONAL ACCOUNTANT");
        
        when(zonalAccountantRepository.findActiveByEmployee(401)).thenReturn(Collections.emptyList());

        java.lang.reflect.Method m = ApplicationAnalyticsService.class.getDeclaredMethod("getZonalDirectAnalytics", SCEmployeeEntity.class);
        m.setAccessible(true);
        CombinedAnalyticsDTO result = (CombinedAnalyticsDTO) m.invoke(analyticsService, emp);
        assertEquals("Not mapped to a Zone", result.getEntityName());
    }

    @Test
    void testGetCampusDirectAnalytics() throws Exception {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(500); emp.setEmpCampusId(6); emp.setCampusName("East Campus"); emp.setEmpStudApplicationRole("PRO");
        
        when(appStatusTrackRepository.findDistinctYearIdsByCampusId(6)).thenReturn(Collections.singletonList(1));
        when(appStatusTrackRepository.getMetricsByCampusIdAndYear(eq(6), anyInt()))
                .thenReturn(Optional.of(new MetricsAggregateDTO(10L, 5L, 3L, 2L, 0L, 0L, 8L)));
        when(appStatusTrackRepository.getProMetricByCampusId_FromStatus(eq(6), anyInt())).thenReturn(Optional.of(5L));

        java.lang.reflect.Method m = ApplicationAnalyticsService.class.getDeclaredMethod("getCampusDirectAnalytics", SCEmployeeEntity.class);
        m.setAccessible(true);
        CombinedAnalyticsDTO result = (CombinedAnalyticsDTO) m.invoke(analyticsService, emp);
        assertEquals("PRO", result.getRole());
        assertEquals(6, result.getEntityId());
        assertEquals("East Campus", result.getEntityName());
    }

    @Test
    void testGetCampusDirectAnalytics_InvalidCampus() throws Exception {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(501); emp.setEmpCampusId(0); emp.setEmpStudApplicationRole("PRO");

        java.lang.reflect.Method m = ApplicationAnalyticsService.class.getDeclaredMethod("getCampusDirectAnalytics", SCEmployeeEntity.class);
        m.setAccessible(true);
        CombinedAnalyticsDTO result = (CombinedAnalyticsDTO) m.invoke(analyticsService, emp);
        assertEquals("Employee not mapped to a Campus", result.getEntityName());
    }

    @Test
    void testGetZoneAnalytics_EmptyData() {
        when(userAppSoldRepository.getSalesSummaryByZoneId(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(userAppSoldRepository.findDistinctYearIdsByZoneId(anyInt())).thenReturn(Collections.singletonList(1));
        CombinedAnalyticsDTO result = analyticsService.getZoneAnalytics(1L);
        assertNotNull(result);
    }

    @Test
    void testGetCampusAnalytics_EmptyData() {
        when(userAppSoldRepository.getSalesSummaryByCampusIdAndYear(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(userAppSoldRepository.findDistinctYearIdsByCampusId(anyInt())).thenReturn(Collections.singletonList(1));
        CombinedAnalyticsDTO result = analyticsService.getCampusAnalytics((long) 1);
        assertNotNull(result);
    }

    @Test
    void testGetEmployeeAnalytics_FullData_WithDateMock_January() {
        // Mock LocalDate to January
        LocalDate janDate = LocalDate.of(2026, 1, 15);
        try (MockedStatic<LocalDate> mockedLocalDate = mockStatic(LocalDate.class)) {
            mockedLocalDate.when(LocalDate::now).thenReturn(janDate);
            
            // Year mock
            AcademicYear cy = new AcademicYear(); cy.setAcdcYearId(1); cy.setYear(2025); cy.setAcademicYear("2025-26");
            AcademicYear py = new AcademicYear(); py.setAcdcYearId(2); py.setYear(2024); py.setAcademicYear("2024-25");
            AcademicYear oy1 = new AcademicYear(); oy1.setAcdcYearId(3); oy1.setYear(2023); oy1.setAcademicYear("2023-24");
            AcademicYear oy2 = new AcademicYear(); oy2.setAcdcYearId(4); oy2.setYear(2026); oy2.setAcademicYear("2026-27");
            
            when(academicYearRepository.findByYearAndIsActive(eq(2025), eq(1))).thenReturn(Optional.of(cy));
            when(academicYearRepository.findByYearAndIsActive(eq(2024), eq(1))).thenReturn(Optional.of(py));
            when(academicYearRepository.findByYearAndIsActive(eq(2023), eq(1))).thenReturn(Optional.of(oy1));
            when(academicYearRepository.findByYearAndIsActive(eq(2026), eq(1))).thenReturn(Optional.of(oy2));
            
            when(academicYearRepository.findById(1)).thenReturn(Optional.of(cy));
            when(academicYearRepository.findById(2)).thenReturn(Optional.of(py));
            when(academicYearRepository.findById(3)).thenReturn(Optional.of(oy1));
            when(academicYearRepository.findById(4)).thenReturn(Optional.of(oy2));
            
            when(academicYearRepository.findByAcdcYearIdIn(anyList())).thenReturn(Arrays.asList(cy, py, oy1, oy2));
            
            when(dgmRepository.findCampusIdsByEmployeeId(202)).thenReturn(Arrays.asList(601));
            when(dgmRepository.findZoneIdByEmpId(202)).thenReturn(Optional.of(10));
            
            List<Object[]> salesData = new ArrayList<>();
            salesData.add(new Object[]{100L, 60L});
            when(userAppSoldRepository.getSalesSummaryByCampusListWithEntity4Raw(anyList(), anyInt())).thenReturn(salesData);
            
            when(appStatusTrackRepository.getMetricsByCampusIdsAndYearForDgm(anyList(), anyInt(), anyInt())).thenReturn(Optional.of(new MetricsAggregateDTO(100L, 60L, 50L, 40L, 5L, 2L, 90L)));
            when(appStatusTrackRepository.getSoldConfirmedUnavailableDamagedByCampusIdsAndYearForDgm(anyList(), anyInt(), anyInt())).thenReturn(Optional.of(new MetricsAggregateDTO(0L, 60L, 50L, 0L, 5L, 2L, 0L)));
            
            CombinedAnalyticsDTO result = analyticsService.getEmployeeAnalytics(202L);
            assertNotNull(result);
        }
    }

    @Test
    void testGetFlexibleGraphData_Fallback_NoCurrentYear_EmptyYearList() {
        when(academicYearRepository.findByYearAndIsActive(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(appStatusTrackRepository.findLatestYearId()).thenReturn(null);
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, null, null);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetFlexibleGraphData_EmpId_Admin_NullsAndSizes() {
        SCEmployeeEntity emp = new SCEmployeeEntity(); emp.setEmpId(1); emp.setEmpStudApplicationRole("ADMIN");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(emp));
        
        List<Object[]> distRows = new ArrayList<>();
        distRows.add(new Object[]{1, null}); // to cover row[1] == null
        distRows.add(new Object[]{2, 10L});
        when(distributionRepository.getYearWiseTotalAppCountByCreatedByAndAmount(1, 100.0f)).thenReturn(distRows);
        
        List<Object[]> statRows = new ArrayList<>();
        statRows.add(new Object[]{1, null, null, null}); // cover nulls
        statRows.add(new Object[]{2, 5L, 2L, 3L});
        when(appStatusTrackViewRepository.getYearWiseSoldFastSaleConfirmedByAdminAndAmount(1, 100.0f)).thenReturn(statRows);
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 100.0f, 1);
        assertNotNull(result);
    }

    @Test
    void testGetMetricsData_PyNullCyNotNull() {
        stubZoneAnalytics(1);
        AcademicYear cy = new AcademicYear(); cy.setAcdcYearId(1); cy.setYear(2025); cy.setAcademicYear("2025-26");
        
        when(academicYearRepository.findById(1)).thenReturn(Optional.of(cy));
        when(academicYearRepository.findById(0)).thenReturn(Optional.empty());
        when(academicYearRepository.findByYear(2024)).thenReturn(Optional.of(new AcademicYear()));
        
        CombinedAnalyticsDTO result = analyticsService.getZoneAnalytics(1L);
        assertNotNull(result);
    }

    @Test
    void testGetEmployeeAnalytics_FilterFutureYears_AddsPastYears() {
        LocalDate janDate = LocalDate.of(2026, 1, 15);
        try (MockedStatic<LocalDate> mockedLocalDate = mockStatic(LocalDate.class)) {
            mockedLocalDate.when(LocalDate::now).thenReturn(janDate);
            
            AcademicYear cy = new AcademicYear(); cy.setAcdcYearId(1); cy.setYear(2025); cy.setAcademicYear("2025-26");
            when(academicYearRepository.findByYearAndIsActive(eq(2025), eq(1))).thenReturn(Optional.of(cy));
            when(academicYearRepository.findByYearAndIsActive(eq(2024), eq(1))).thenReturn(Optional.empty());
            when(academicYearRepository.findById(1)).thenReturn(Optional.of(cy));
            
            when(dgmRepository.findCampusIdsByEmployeeId(202)).thenReturn(Arrays.asList(601));
            when(dgmRepository.findZoneIdByEmpId(202)).thenReturn(Optional.of(10));
            when(userAppSoldRepository.getSalesSummaryByCampusListWithEntity4Raw(anyList(), anyInt())).thenReturn(Collections.emptyList());
            
            CombinedAnalyticsDTO result = analyticsService.getEmployeeAnalytics(202L);
            assertNotNull(result);
        }
    }

    @Test
    void testGetFlexibleGraphData_MultipleCampusesDebug() {
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByCampusAndAmount(anyInt(), anyFloat()))
            .thenReturn(Collections.singletonList(new Object[]{1, 100L, 50L}));
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByCampus(anyInt()))
            .thenReturn(Collections.singletonList(new Object[]{1, 100L, 50L}));
            
        analyticsService.getFlexibleGraphData(null, Arrays.asList(10, 20), null, 50.0f, null);
        analyticsService.getFlexibleGraphData(null, Arrays.asList(10, 20), null, null, null);
    }

    @Test
    void testPercentageChanges_AllCombinations() {
        // Helper to hit percentage change branches with 0s and >0s
        List<Object[]> data = new ArrayList<>();
        data.add(new Object[]{1, 100L, 50L}); // yr1: issued=100, sold=50 (prev)
        data.add(new Object[]{2, 0L, 0L});    // yr2: issued=0, sold=0 (curr=0 to hit current == 0 branch)
        data.add(new Object[]{3, 200L, 100L});// yr3: issued=200, sold=100 (curr>0, prev=0)
        data.add(new Object[]{4, 10L, 5L});   // yr4: issued=10, sold=5 (to hit standard change percentage)
        
        when(appStatusTrackRepository.getYearWiseMetricsAllTime()).thenReturn(data);
        
        AcademicYear y1 = new AcademicYear(); y1.setYear(2023); y1.setAcdcYearId(1);
        AcademicYear y2 = new AcademicYear(); y2.setYear(2024); y2.setAcdcYearId(2);
        AcademicYear y3 = new AcademicYear(); y3.setYear(2025); y3.setAcdcYearId(3);
        AcademicYear y4 = new AcademicYear(); y4.setYear(2026); y4.setAcdcYearId(4);
        
        when(academicYearRepository.findByAcdcYearIdIn(anyList())).thenReturn(Arrays.asList(y1, y2, y3, y4));
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, null, null);
        assertNotNull(result);
    }
    
    @Test
    void testGetFlexibleGraphData_EmpId_PRO_NullRole() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(6); emp.setEmpStudApplicationRole("PRINCIPAL "); // Tests .contains("PRINCIPAL")
        emp.setEmpCampusId(12);
        when(scEmployeeRepository.findByEmpId(6)).thenReturn(Collections.singletonList(emp));
        
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByCampusAndAmount(eq(12), anyFloat()))
                .thenReturn(Collections.singletonList(new Object[]{1, 200L, 100L}));
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 100.0f, 6);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_EmpId_PRO_InvalidCampus() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(6); emp.setEmpStudApplicationRole("VICE PRINCIPAL");
        emp.setEmpCampusId(0);
        when(scEmployeeRepository.findByEmpId(6)).thenReturn(Collections.singletonList(emp));
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 100.0f, 6);
        assertNotNull(result);
    }

    @Test
    void testBuildMetricsList_WithCurrentZero() {
        stubZoneAnalytics(1);
        when(appStatusTrackRepository.getMetricsByZoneIdAndYear(eq(1), eq(1)))
                .thenReturn(Optional.of(new MetricsAggregateDTO(0L, 0L, 0L, 0L, 0L, 0L, 0L))); // Current 0
        when(appStatusTrackRepository.getMetricsByZoneIdAndYear(eq(1), eq(0))) // previous
                .thenReturn(Optional.of(new MetricsAggregateDTO(10L, 5L, 2L, 1L, 1L, 1L, 9L)));
        
        CombinedAnalyticsDTO result = analyticsService.getZoneAnalytics(1L);
        assertNotNull(result);
    }
    
    @Test
    void testGraphPercentageChanges() {
        // Mock data to hit percentage change scenarios in getFlexibleGraphData
        List<Object[]> graphData = new ArrayList<>();
        graphData.add(new Object[]{1, 100L, 50L}); // yr1
        graphData.add(new Object[]{2, 0L, 0L});    // yr2
        graphData.add(new Object[]{3, 200L, 100L});// yr3
        graphData.add(new Object[]{4, 10L, 5L});   // yr4
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByZone(anyInt())).thenReturn(graphData);
        
        AcademicYear y1 = new AcademicYear(); y1.setYear(2023); y1.setAcdcYearId(1);
        AcademicYear y2 = new AcademicYear(); y2.setYear(2024); y2.setAcdcYearId(2);
        AcademicYear y3 = new AcademicYear(); y3.setYear(2025); y3.setAcdcYearId(3);
        AcademicYear y4 = new AcademicYear(); y4.setYear(2026); y4.setAcdcYearId(4);
        when(academicYearRepository.findByAcdcYearIdIn(anyList())).thenReturn(Arrays.asList(y1, y2, y3, y4));
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(1, null, null, null, null);
        assertNotNull(result);
    }
    
    @Test
    void testGetFlexibleGraphData_EmpId_PRO_CampusNull() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(6); emp.setEmpStudApplicationRole("PRO");
        // No campus ID set (defaults to 0 or null)
        when(scEmployeeRepository.findByEmpId(6)).thenReturn(Collections.singletonList(emp));
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, null, 6);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_EmpId_ZonalAccountant_NullZoneId() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(2); emp.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findByEmpId(2)).thenReturn(Collections.singletonList(emp));
        
        ZonalAccountant za = new ZonalAccountant();
        za.setZone(null); // NULL ZONE
        when(zonalAccountantRepository.findActiveByEmployee(2)).thenReturn(Collections.singletonList(za));
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 500.0f, 2);
        assertNotNull(result);
    }

    @Test
    void testBuildMetricsList_EdgeCases() {
        // hit calculatePercentage methods inside buildMetricsList
        stubZoneAnalytics(1);
        // cy > 0, py = 0
        when(appStatusTrackRepository.getMetricsByZoneIdAndYear(eq(1), eq(1)))
                .thenReturn(Optional.of(new MetricsAggregateDTO(10L, 10L, 10L, 10L, 10L, 10L, 10L)));
        when(appStatusTrackRepository.getMetricsByZoneIdAndYear(eq(1), eq(0))) // previous
                .thenReturn(Optional.of(new MetricsAggregateDTO(0L, 0L, 0L, 0L, 0L, 0L, 0L)));
        
        CombinedAnalyticsDTO result = analyticsService.getZoneAnalytics(1L);
        assertNotNull(result);
    }
    
    @Test
    void testGetFlexibleGraphData_AdminFull() {
        SCEmployeeEntity emp = new SCEmployeeEntity(); emp.setEmpId(1); emp.setEmpStudApplicationRole("ADMIN");
        when(scEmployeeRepository.findByEmpId(1)).thenReturn(Collections.singletonList(emp));
        
        List<Object[]> distRows = new ArrayList<>();
        distRows.add(new Object[]{1, 100L});
        distRows.add(new Object[]{2, null}); // tests row[1] == null branch
        when(distributionRepository.getYearWiseTotalAppCountByCreatedByAndAmount(1, 500.0f)).thenReturn(distRows);
        
        List<Object[]> statusRows = new ArrayList<>();
        statusRows.add(new Object[]{1, 50L, 10L, 20L}); // yr1: soldCount=50, fastSale=10, confirmed=20
        statusRows.add(new Object[]{2, null, null, null}); // yr2: nulls
        when(appStatusTrackViewRepository.getYearWiseSoldFastSaleConfirmedByAdminAndAmount(1, 500.0f)).thenReturn(statusRows);
        
        AcademicYear y1 = new AcademicYear(); y1.setYear(2025); y1.setAcdcYearId(1);
        AcademicYear y2 = new AcademicYear(); y2.setYear(2026); y2.setAcdcYearId(2);
        when(academicYearRepository.findByAcdcYearIdIn(anyList())).thenReturn(Arrays.asList(y1, y2));
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 500.0f, 1);
        assertNotNull(result);
        assertTrue(result.size() >= 2);
    }

    @Test
    void testMetricsWithNullProperties() {
        // Return a MetricsAggregateDTO with ALL NULL properties to hit != null branches
        MetricsAggregateDTO nullMetrics = new MetricsAggregateDTO();
        
        // Zone Analytics
        stubZoneAnalytics(1);
        when(appStatusTrackRepository.getMetricsByZoneIdAndYear(anyInt(), anyInt()))
                .thenReturn(Optional.of(nullMetrics));
        when(appStatusTrackRepository.getProMetricByZoneId_FromStatus(anyInt(), anyInt()))
                .thenReturn(Optional.empty()); // Also test Long PRO metric nulls
        
        CombinedAnalyticsDTO resultZone = analyticsService.getZoneAnalytics(1L);
        assertNotNull(resultZone);

        // Campus Analytics
        stubCampusAnalytics(2);
        when(appStatusTrackRepository.getMetricsByCampusAndYearWithType4(anyLong(), anyInt()))
                .thenReturn(Optional.of(nullMetrics));
        when(appStatusTrackRepository.getProMetricByCampusId_FromStatus(anyInt(), anyInt()))
                .thenReturn(Optional.empty());
        
        CombinedAnalyticsDTO resultCampus = analyticsService.getCampusAnalytics((long) 2);
        assertNotNull(resultCampus);

        // Employee Analytics (DGM)
        when(dgmRepository.findCampusIdsByEmployeeId(202)).thenReturn(Arrays.asList(601));
        when(dgmRepository.findZoneIdByEmpId(202)).thenReturn(Optional.of(10));
        when(appStatusTrackRepository.getMetricsByCampusIdsAndYearForDgm(anyList(), anyInt(), anyInt()))
                .thenReturn(Optional.of(nullMetrics));
        when(appStatusTrackRepository.getSoldConfirmedUnavailableDamagedByCampusIdsAndYearForDgm(anyList(), anyInt(), anyInt()))
                .thenReturn(Optional.of(nullMetrics));
        when(appStatusTrackRepository.getProMetricByCampusIds_FromStatus(anyList(), anyInt()))
                .thenReturn(Optional.empty());
        
        CombinedAnalyticsDTO resultEmployee = analyticsService.getEmployeeAnalytics(202L);
        assertNotNull(resultEmployee);
    }

    @Test
    void testGetFlexibleGraphData_ZonalAccountant_Success() {
        SCEmployeeEntity emp = new SCEmployeeEntity(); emp.setEmpId(10); emp.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findByEmpId(10)).thenReturn(Collections.singletonList(emp));
        
        ZonalAccountant za = new ZonalAccountant();
        Zone z = new Zone(); z.setZoneId(5);
        za.setZone(z);
        when(zonalAccountantRepository.findActiveByEmployee(10)).thenReturn(Collections.singletonList(za));
        
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByZoneAndAmountWithDistinct(5, 500.0f))
                .thenReturn(Collections.singletonList(new Object[]{1, 100L, 50L}));
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 500.0f, 10);
        assertNotNull(result);
    }

    @Test
    void testGetAllCampuses_SchoolMatch() {
        GenericDropdownDTO c1 = new GenericDropdownDTO(1, "School A");
        when(campusRepository.findAllActiveCampusesForDropdown()).thenReturn(Collections.singletonList(c1));
        Campus campusEntity = new Campus();
        campusEntity.setCampusId(1);
        BusinessType bt = new BusinessType(); bt.setBusinessTypeName("Primary School");
        campusEntity.setBusinessType(bt);
        when(campusRepository.findById(1)).thenReturn(Optional.of(campusEntity));
        
        List<GenericDropdownDTO> result = analyticsService.getAllCampuses("school");
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllZones_SchoolMatch() {
        GenericDropdownDTO z1 = new GenericDropdownDTO(1, "Zone A");
        when(zoneRepository.findAllActiveZonesForDropdown()).thenReturn(Collections.singletonList(z1));
        Zone zoneEntity = new Zone(); zoneEntity.setZoneId(1);
        when(zoneRepository.findById(1)).thenReturn(Optional.of(zoneEntity));
        
        Campus c1 = new Campus(); c1.setCampusId(1);
        BusinessType bt = new BusinessType(); bt.setBusinessTypeName("High School");
        c1.setBusinessType(bt);
        when(campusRepository.findByZoneZoneId(1)).thenReturn(Collections.singletonList(c1));
        
        List<GenericDropdownDTO> result = analyticsService.getAllZones("school");
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllDgmEmployees_Empty() {
        when(dgmRepository.findAllDgmEmployeesWithCampusId()).thenReturn(null);
        List<GenericDropdownDTO_Dgm> result = analyticsService.getAllDgmEmployees("school");
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllDgmEmployees_CollegeMatch() {
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{1, "DGM 1", 10});
        when(dgmRepository.findAllDgmEmployeesWithCampusId()).thenReturn(rows);
        
        Campus c1 = new Campus(); c1.setCampusId(10);
        BusinessType bt = new BusinessType(); bt.setBusinessTypeName("Degree College");
        c1.setBusinessType(bt);
        when(campusRepository.findById(10)).thenReturn(Optional.of(c1));
        
        List<GenericDropdownDTO_Dgm> result = analyticsService.getAllDgmEmployees("college");
        assertEquals(1, result.size());
    }

    @Test
    void testGetAcademicYearInfo_MarchFirstTransition() {
        LocalDate marchFirst = LocalDate.of(2026, 3, 1);
        try (MockedStatic<LocalDate> mockedLocalDate = mockStatic(LocalDate.class)) {
            mockedLocalDate.when(LocalDate::now).thenReturn(marchFirst);
            
            AcademicYear cy = new AcademicYear(); cy.setYear(2026); cy.setAcdcYearId(1); cy.setAcademicYear("2026-27");
            when(academicYearRepository.findByYearAndIsActive(2026, 1)).thenReturn(Optional.of(cy));
            
            AcademicYearInfoDTO info = analyticsService.getAcademicYearInfo();
            assertNotNull(info.getCurrentYear());
        }
    }

    @Test
    void testGetAcademicYearInfo_BeforeMarchFirst() {
        LocalDate febTwentyEight = LocalDate.of(2026, 2, 28);
        try (MockedStatic<LocalDate> mockedLocalDate = mockStatic(LocalDate.class)) {
            mockedLocalDate.when(LocalDate::now).thenReturn(febTwentyEight);
            
            AcademicYear cy = new AcademicYear(); cy.setYear(2025); cy.setAcdcYearId(1); cy.setAcademicYear("2025-26");
            when(academicYearRepository.findByYearAndIsActive(2025, 1)).thenReturn(Optional.of(cy));
            
            AcademicYearInfoDTO info = analyticsService.getAcademicYearInfo();
            assertNotNull(info.getCurrentYear());
        }
    }

    @Test
    void testGetMetricsData_YearNotFound_FallbackToYearFetcher() {
        stubZoneAnalytics(1);
        int curYear = LocalDate.now().getYear();
        int month = LocalDate.now().getMonthValue();
        int cardsYear = (month >= 3) ? (curYear + 1) : curYear;
        
        when(academicYearRepository.findByYearAndIsActive(cardsYear, 1)).thenReturn(Optional.empty());
        CombinedAnalyticsDTO result = analyticsService.getZoneAnalytics(1L);
        assertNotNull(result);
    }

    @Test
    void testGetMetricsData_NoYearsFound() {
        when(academicYearRepository.findByYearAndIsActive(anyInt(), anyInt())).thenReturn(Optional.empty());
        CombinedAnalyticsDTO result = analyticsService.getZoneAnalytics(1L);
        assertNotNull(result);
    }

    @Test
    void testGetAllCampuses_CollegeMatch() {
        GenericDropdownDTO c1 = new GenericDropdownDTO(1, "College A");
        when(campusRepository.findAllActiveCampusesForDropdown()).thenReturn(Collections.singletonList(c1));
        Campus campusEntity = new Campus();
        campusEntity.setCampusId(1);
        BusinessType bt = new BusinessType(); bt.setBusinessTypeName("Degree College");
        campusEntity.setBusinessType(bt);
        when(campusRepository.findById(1)).thenReturn(Optional.of(campusEntity));
        
        List<GenericDropdownDTO> result = analyticsService.getAllCampuses("college");
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllCampuses_OtherCategory() {
        GenericDropdownDTO c1 = new GenericDropdownDTO(1, "Other A");
        when(campusRepository.findAllActiveCampusesForDropdown()).thenReturn(Collections.singletonList(c1));
        Campus campusEntity = new Campus();
        campusEntity.setCampusId(1);
        BusinessType bt = new BusinessType(); bt.setBusinessTypeName("Other Type");
        campusEntity.setBusinessType(bt);
        when(campusRepository.findById(1)).thenReturn(Optional.of(campusEntity));
        
        List<GenericDropdownDTO> result = analyticsService.getAllCampuses("other");
        assertEquals(1, result.size()); // Returns true for unknown types
    }

    @Test
    void testGetAllZones_CollegeMatch() {
        GenericDropdownDTO z1 = new GenericDropdownDTO(1, "Zone A");
        when(zoneRepository.findAllActiveZonesForDropdown()).thenReturn(Collections.singletonList(z1));
        Zone zoneEntity = new Zone(); zoneEntity.setZoneId(1);
        when(zoneRepository.findById(1)).thenReturn(Optional.of(zoneEntity));
        
        Campus c1 = new Campus(); c1.setCampusId(1);
        BusinessType bt = new BusinessType(); bt.setBusinessTypeName("Degree College");
        c1.setBusinessType(bt);
        when(campusRepository.findByZoneZoneId(1)).thenReturn(Collections.singletonList(c1));
        
        List<GenericDropdownDTO> result = analyticsService.getAllZones("college");
        assertEquals(1, result.size());
    }

    @Test
    void testGetDistinctAppAmounts_Exception() {
        when(adminAppRepository.findDistinctAppAmounts()).thenThrow(new RuntimeException("DB Error"));
        List<Double> result = analyticsService.getDistinctAppAmounts();
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetGraphData_YearEntityMissing() {
        stubZoneAnalytics(1);
        when(academicYearRepository.findByAcdcYearIdIn(anyList())).thenReturn(Collections.emptyList());
        CombinedAnalyticsDTO result = analyticsService.getZoneAnalytics(1L);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_PRO_RoleContainsVice() {
        SCEmployeeEntity emp = new SCEmployeeEntity(); 
        emp.setEmpId(6); emp.setEmpStudApplicationRole("VICE PRINCIPAL");
        emp.setEmpCampusId(12);
        when(scEmployeeRepository.findByEmpId(6)).thenReturn(Collections.singletonList(emp));
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByCampusAndAmount(eq(12), anyFloat()))
                .thenReturn(Collections.singletonList(new Object[]{1, 200L, 100L}));
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 100.0f, 6);
        assertNotNull(result);
    }

    @Test
    void testPercentageChanges_ZeroToZero() {
        List<Object[]> data = new ArrayList<>();
        data.add(new Object[]{1, 0L, 0L}); // yr1
        data.add(new Object[]{2, 0L, 0L}); // yr2
        when(appStatusTrackRepository.getYearWiseMetricsAllTime()).thenReturn(data);
        
        AcademicYear y1 = new AcademicYear(); y1.setYear(2025); y1.setAcdcYearId(1);
        AcademicYear y2 = new AcademicYear(); y2.setYear(2026); y2.setAcdcYearId(2);
        when(academicYearRepository.findByAcdcYearIdIn(anyList())).thenReturn(Arrays.asList(y1, y2));
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, null, null);
        assertNotNull(result);
    }

    @Test
    void testGetAllDgmEmployees_NullCampusId() {
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{1, "DGM 1", null});
        when(dgmRepository.findAllDgmEmployeesWithCampusId()).thenReturn(rows);
        
        List<GenericDropdownDTO_Dgm> result = analyticsService.getAllDgmEmployees(null);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getCmpsId().isEmpty());
    }

    @Test
    void testGetFlexibleGraphData_MultipleCampuses_NoData() {
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByCampusList(anyList()))
                .thenReturn(Collections.emptyList());
        analyticsService.getFlexibleGraphData(null, Arrays.asList(1, 2), null, null, null);
    }
    
    @Test
    void testGetFlexibleGraphData_PRO_InactiveCampus() {
        SCEmployeeEntity emp = new SCEmployeeEntity(); 
        emp.setEmpId(6); emp.setEmpStudApplicationRole("PRO");
        emp.setEmpCampusId(-1); // Invalid
        when(scEmployeeRepository.findByEmpId(6)).thenReturn(Collections.singletonList(emp));
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, 100.0f, 6);
        assertNotNull(result);
    }

    @Test
    @SuppressWarnings("unchecked")
    void testGetDgmDirectAnalytics_EmptyCampuses() throws Exception {
        Method method = ApplicationAnalyticsService.class.getDeclaredMethod("getDgmDirectAnalytics", SCEmployeeEntity.class);
        method.setAccessible(true);
        
        SCEmployeeEntity emp = new SCEmployeeEntity(); emp.setEmpId(101);
        when(dgmRepository.findCampusIdsByEmployeeId(101)).thenReturn(new ArrayList<>());
        
        CombinedAnalyticsDTO result = (CombinedAnalyticsDTO) method.invoke(analyticsService, emp);
        assertNotNull(result);
    }

    @Test
    @SuppressWarnings("unchecked")
    void testGetZonalDirectAnalytics_EmptyZone() throws Exception {
        Method method = ApplicationAnalyticsService.class.getDeclaredMethod("getZonalDirectAnalytics", SCEmployeeEntity.class);
        method.setAccessible(true);
        
        SCEmployeeEntity emp = new SCEmployeeEntity(); emp.setEmpId(101);
        when(zonalAccountantRepository.findActiveByEmployee(101)).thenReturn(new ArrayList<>());
        
        CombinedAnalyticsDTO result = (CombinedAnalyticsDTO) method.invoke(analyticsService, emp);
        assertNotNull(result);
    }

    @Test
    @SuppressWarnings("unchecked")
    void testGetCampusDirectAnalytics_Basic() throws Exception {
        Method method = ApplicationAnalyticsService.class.getDeclaredMethod("getCampusDirectAnalytics", SCEmployeeEntity.class);
        method.setAccessible(true);
        
        SCEmployeeEntity emp = new SCEmployeeEntity(); emp.setEmpId(101); emp.setEmpCampusId(5);
        CombinedAnalyticsDTO result = (CombinedAnalyticsDTO) method.invoke(analyticsService, emp);
        assertNotNull(result);
    }
    
    @Test
    void testGetCampusAnalytics_PRO_WithDist() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(6); emp.setEmpStudApplicationRole("PRO"); emp.setEmpCampusId(5);
        when(scEmployeeRepository.findByEmpId(6)).thenReturn(Collections.singletonList(emp));
        stubCampusAnalytics(5);
        
        // Mock distribution count > 0 to hit line 2738
        when(distributionRepository.sumProDistributionByEmpIdAndYear(anyInt(), anyInt()))
                .thenReturn(Optional.of(100));
        
        CombinedAnalyticsDTO result = analyticsService.getAnalyticsForEmployee(6);
        assertNotNull(result);
    }

    @Test
    void testGetCampusAnalytics_PRO_ZeroDist() {
        SCEmployeeEntity emp = new SCEmployeeEntity();
        emp.setEmpId(7); emp.setEmpStudApplicationRole("PRO"); emp.setEmpCampusId(5);
        when(scEmployeeRepository.findByEmpId(7)).thenReturn(Collections.singletonList(emp));
        stubCampusAnalytics(5);
        
        when(distributionRepository.sumProDistributionByEmpIdAndYear(anyInt(), anyInt()))
                .thenReturn(Optional.of(0));
        
        CombinedAnalyticsDTO result = analyticsService.getAnalyticsForEmployee(7);
        assertNotNull(result);
    }

    @Test
    void testGetGraphData_ForceException() {
        // Force exception in dataFetcher lambda within getGraphData
        // getGraphData is called by getGraphDataByZoneIdAndAmount
        when(userAppSoldRepository.getSalesSummaryByZoneAndAmount(anyInt(), anyInt(), anyFloat()))
                .thenThrow(new RuntimeException("Failure"));
        when(userAppSoldRepository.findDistinctYearIdsByZoneAndAmount(anyInt(), anyFloat()))
                .thenReturn(Arrays.asList(1));
                
        GraphDTO result = analyticsService.getGraphDataByZoneIdAndAmount(1, 100.0f);
        assertNotNull(result);
    }

    @Test
    void testCalculatePercentage_NegativeChange() {
        // Hit clamp(value) where value < -100 (though unlikely with natural data)
        // calculatePercentage(prev=10, current=0) -> change = -100
        // We'd need something where (current-prev)/prev * 100 < -100
        // current-prev < -prev ? current < 0
        // Let's just use reflection to hit clamp directly if needed, or check if it's hit.
        // Actually, clamp(value) is private but hit by calculatePercentage
        stubZoneAnalytics(1);
        // current 0, prev 10 -> -100
        when(appStatusTrackRepository.getMetricsByZoneIdAndYear(eq(1), eq(1)))
                .thenReturn(Optional.of(new MetricsAggregateDTO(0L, 0L, 0L, 0L, 0L, 0L, 0L)));
        when(appStatusTrackRepository.getMetricsByZoneIdAndYear(eq(1), eq(0)))
                .thenReturn(Optional.of(new MetricsAggregateDTO(10L, 10L, 10L, 10L, 10L, 10L, 10L)));
        
        CombinedAnalyticsDTO result = analyticsService.getZoneAnalytics(1L);
        assertNotNull(result);
    }

    @Test
    void testGetRollupAnalytics_Principal() {
        SCEmployeeEntity emp = new SCEmployeeEntity(); 
        emp.setEmpId(50); emp.setEmpStudApplicationRole("PRINCIPAL"); emp.setEmpCampusId(5);
        when(scEmployeeRepository.findByEmpId(50)).thenReturn(Collections.singletonList(emp));
        stubCampusAnalytics(5);
        CombinedAnalyticsDTO result = analyticsService.getRollupAnalytics(50);
        assertNotNull(result);
    }

    @Test
    void testGetAllZones_NullCategory() {
        GenericDropdownDTO z1 = new GenericDropdownDTO(1, "Main Zone");
        when(zoneRepository.findAllActiveZonesForDropdown()).thenReturn(Collections.singletonList(z1));
        List<GenericDropdownDTO> result = analyticsService.getAllZones(null);
        assertEquals(1, result.size());
    }

    @Test
    void testGetFlexibleGraphData_Zonal_NoAmount() {
        SCEmployeeEntity emp = new SCEmployeeEntity(); 
        emp.setEmpId(10); emp.setEmpStudApplicationRole("ZONAL ACCOUNTANT"); emp.setZoneId(1);
        when(scEmployeeRepository.findByEmpId(10)).thenReturn(Collections.singletonList(emp));
        
        when(distributionRepository.sumAdminToDgmDistributionByZoneAndYear(anyInt(), anyInt())).thenReturn(Optional.of(50));
        when(distributionRepository.sumAdminToCampusDistributionByZoneAndYear(anyInt(), anyInt())).thenReturn(Optional.of(30));
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByZone(eq(1))).thenReturn(
            Collections.singletonList(new Object[]{1, 100L, 50L})
        );
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, null, 10);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_DGM_NoAmount() {
        SCEmployeeEntity emp = new SCEmployeeEntity(); 
        emp.setEmpId(20); emp.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findByEmpId(20)).thenReturn(Collections.singletonList(emp));
        
        when(dgmRepository.findCampusIdsByEmployeeId(20)).thenReturn(Arrays.asList(5));
        when(distributionRepository.sumAdminToCampusDistributionByCampusIdsAndYear(anyList(), anyInt())).thenReturn(Optional.of(50));
        when(distributionRepository.sumZoneToCampusDistributionByCampusIdsAndYear(anyList(), anyInt())).thenReturn(Optional.of(20));
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByCampusList(anyList())).thenReturn(
            Collections.singletonList(new Object[]{1, 100L, 50L})
        );
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, null, 20);
        assertNotNull(result);
    }

    @Test
    void testGetFlexibleGraphData_PRO_NoAmount() {
        SCEmployeeEntity emp = new SCEmployeeEntity(); 
        emp.setEmpId(30); emp.setEmpStudApplicationRole("PRO"); emp.setEmpCampusId(5);
        when(scEmployeeRepository.findByEmpId(30)).thenReturn(Collections.singletonList(emp));
        
        when(distributionRepository.sumProDistributionByEmpIdAndYear(anyInt(), anyInt())).thenReturn(Optional.of(50));
        when(userAppSoldRepository.getYearWiseIssuedAndSoldByCampus(eq(5))).thenReturn(
            Collections.singletonList(new Object[]{1, 100L, 50L})
        );
        
        List<GraphBarDTO> result = analyticsService.getFlexibleGraphData(null, null, null, null, 30);
        assertNotNull(result);
    }

    @Test
    void testGetRollupAnalytics_DGM_NoCampuses() {
        SCEmployeeEntity emp = new SCEmployeeEntity(); 
        emp.setEmpId(101); emp.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findByEmpId(101)).thenReturn(Collections.singletonList(emp));
        when(dgmRepository.findCampusIdsByEmployeeId(101)).thenReturn(Collections.emptyList());
        
        CombinedAnalyticsDTO result = analyticsService.getRollupAnalytics(101);
        assertEquals("No active DGM records found", result.getEntityName());
    }

    @Test
    void testGetRollupAnalytics_DGM_Success() {
        SCEmployeeEntity emp = new SCEmployeeEntity(); 
        emp.setEmpId(104); emp.setEmpStudApplicationRole("DGM");
        when(scEmployeeRepository.findByEmpId(104)).thenReturn(Collections.singletonList(emp));
        
        when(dgmRepository.findCampusIdsByEmployeeId(104)).thenReturn(Collections.singletonList(5));
        when(dgmRepository.findZoneIdByEmpId(104)).thenReturn(Optional.of(1));
        stubZoneAnalytics(1);
        stubCampusAnalytics(5);
        
        CombinedAnalyticsDTO result = analyticsService.getRollupAnalytics(104);
        assertEquals("1 Campuses Managed", result.getEntityName());
    }

    @Test
    void testGetRollupAnalytics_Zonal_NoZone() {
        SCEmployeeEntity emp = new SCEmployeeEntity(); 
        emp.setEmpId(102); emp.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findByEmpId(102)).thenReturn(Collections.singletonList(emp));
        
        ZonalAccountant record = new ZonalAccountant();
        record.setZone(null);
        when(zonalAccountantRepository.findActiveByEmployee(102)).thenReturn(Collections.singletonList(record));
        
        CombinedAnalyticsDTO result = analyticsService.getRollupAnalytics(102);
        assertNotNull(result);
    }

    @Test
    void testGetRollupAnalytics_Zonal_EmptyRecords() {
        SCEmployeeEntity emp = new SCEmployeeEntity(); 
        emp.setEmpId(103); emp.setEmpStudApplicationRole("ZONAL ACCOUNTANT");
        when(scEmployeeRepository.findByEmpId(103)).thenReturn(Collections.singletonList(emp));
        when(zonalAccountantRepository.findActiveByEmployee(103)).thenReturn(Collections.emptyList());
        
        CombinedAnalyticsDTO result = analyticsService.getRollupAnalytics(103);
        assertNotNull(result);
    }
}
