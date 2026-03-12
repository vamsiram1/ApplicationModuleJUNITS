package com.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Method;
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
import com.application.entity.AcademicYear;
import com.application.repository.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AppStatusTrackServiceTest {

    @Mock private AppStatusTrackRepository appStatusTrackRepository;
    @Mock private DgmRepository dgmRepository;
    @Mock private UserAppSoldService userAppSoldService;
    @Mock private UserAppSoldRepository userAppSoldRepository;
    @Mock private AcademicYearRepository academicYearRepository;

    @InjectMocks
    private AppStatusTrackService appStatusTrackService;

    // ─── Shared reusable helpers ──────────────────────────────────────────────

    private AppStatusTrackDTO fullStats() {
        AppStatusTrackDTO stats = new AppStatusTrackDTO();
        stats.setTotalApplications(100L);
        stats.setTotalApplicationsLastYear(80L);
        stats.setAppSold(50L);
        stats.setAppSoldLastYear(40L);
        stats.setAppConfirmed(30L);
        stats.setAppConfirmedLastYear(25L);
        stats.setAppAvailable(20L);
        stats.setAppAvailableLastYear(15L);
        stats.setAppIssued(10L);
        stats.setAppIssuedLastYear(8L);
        stats.setAppDamaged(5L);
        stats.setAppDamagedLastYear(4L);
        stats.setAppUnavailable(2L);
        stats.setAppUnavailableLastYear(1L);
        return stats;
    }

    private void mockMetricCardDeps(Object[] overall, Object[] curr, Object[] prev,
                                     Long proOverall, Long currPro, Long prevPro) {
        when(appStatusTrackRepository.findLatestYearId()).thenReturn(2024);
        when(appStatusTrackRepository.getOverallTotals()).thenReturn(Collections.singletonList(overall));
        when(appStatusTrackRepository.getOverallWithPro()).thenReturn(proOverall);
        when(appStatusTrackRepository.getTotalsByYear(2024)).thenReturn(Collections.singletonList(curr));
        when(appStatusTrackRepository.getTotalsByYear(2023)).thenReturn(Collections.singletonList(prev));
        when(appStatusTrackRepository.getWithProByYear(2024)).thenReturn(currPro);
        when(appStatusTrackRepository.getWithProByYear(2023)).thenReturn(prevPro);
    }

    // ═══════════════════ getDashboardCards ════════════════════════════════════

    @Test
    void testGetDashboardCards_AllPopulated() {
        when(appStatusTrackRepository.findLatestAggregatedStats()).thenReturn(Optional.of(fullStats()));
        List<MetricCardDTO> result = appStatusTrackService.getDashboardCards();
        assertEquals(7, result.size());
        assertEquals("Total Applications", result.get(0).getTitle());
        assertEquals(100, result.get(0).getValue());
        assertEquals(25, result.get(0).getPercentage()); // ((100-80)/80)*100 = 25
    }

    @Test
    void testGetDashboardCards_EmptyOptional() {
        when(appStatusTrackRepository.findLatestAggregatedStats()).thenReturn(Optional.empty());
        List<MetricCardDTO> result = appStatusTrackService.getDashboardCards();
        assertEquals(7, result.size());
        assertEquals(0, result.get(0).getValue());
        assertEquals(0, result.get(0).getPercentage());
    }

    @Test
    void testGetDashboardCards_AllNullFields() {
        // Forces every null-check branch (both sides) in transformToMetricCards
        AppStatusTrackDTO allNull = new AppStatusTrackDTO();
        // all fields stay null → each ternary takes the 'null' branch
        when(appStatusTrackRepository.findLatestAggregatedStats()).thenReturn(Optional.of(allNull));
        List<MetricCardDTO> result = appStatusTrackService.getDashboardCards();
        assertEquals(7, result.size());
        for (MetricCardDTO card : result) {
            assertEquals(0, card.getValue());
            assertEquals(0, card.getPercentage());
        }
    }

    @Test
    void testGetDashboardCards_NullTotalApplications() {
        AppStatusTrackDTO stats = fullStats();
        stats.setTotalApplications(null);     // null branch for totalThisYear
        stats.setTotalApplicationsLastYear(null); // null branch for totalLastYear
        when(appStatusTrackRepository.findLatestAggregatedStats()).thenReturn(Optional.of(stats));
        List<MetricCardDTO> result = appStatusTrackService.getDashboardCards();
        assertEquals(0, result.get(0).getValue());
    }

    @Test
    void testGetDashboardCards_NullSold() {
        AppStatusTrackDTO stats = fullStats();
        stats.setAppSold(null);
        stats.setAppSoldLastYear(null);
        when(appStatusTrackRepository.findLatestAggregatedStats()).thenReturn(Optional.of(stats));
        List<MetricCardDTO> result = appStatusTrackService.getDashboardCards();
        assertEquals(0, result.get(1).getValue());
    }

    @Test
    void testGetDashboardCards_NullConfirmed() {
        AppStatusTrackDTO stats = fullStats();
        stats.setAppConfirmed(null);
        stats.setAppConfirmedLastYear(null);
        when(appStatusTrackRepository.findLatestAggregatedStats()).thenReturn(Optional.of(stats));
        List<MetricCardDTO> result = appStatusTrackService.getDashboardCards();
        assertEquals(0, result.get(2).getValue());
    }

    @Test
    void testGetDashboardCards_NullAvailable() {
        AppStatusTrackDTO stats = fullStats();
        stats.setAppAvailable(null);
        stats.setAppAvailableLastYear(null);
        when(appStatusTrackRepository.findLatestAggregatedStats()).thenReturn(Optional.of(stats));
        List<MetricCardDTO> result = appStatusTrackService.getDashboardCards();
        assertEquals(0, result.get(3).getValue());
    }

    @Test
    void testGetDashboardCards_NullIssued() {
        AppStatusTrackDTO stats = fullStats();
        stats.setAppIssued(null);
        stats.setAppIssuedLastYear(null);
        when(appStatusTrackRepository.findLatestAggregatedStats()).thenReturn(Optional.of(stats));
        List<MetricCardDTO> result = appStatusTrackService.getDashboardCards();
        assertEquals(0, result.get(4).getValue());
    }

    @Test
    void testGetDashboardCards_NullDamaged() {
        AppStatusTrackDTO stats = fullStats();
        stats.setAppDamaged(null);
        stats.setAppDamagedLastYear(null);
        when(appStatusTrackRepository.findLatestAggregatedStats()).thenReturn(Optional.of(stats));
        List<MetricCardDTO> result = appStatusTrackService.getDashboardCards();
        assertEquals(0, result.get(5).getValue());
    }

    @Test
    void testGetDashboardCards_NullUnavailable() {
        AppStatusTrackDTO stats = fullStats();
        stats.setAppUnavailable(null);
        stats.setAppUnavailableLastYear(null);
        when(appStatusTrackRepository.findLatestAggregatedStats()).thenReturn(Optional.of(stats));
        List<MetricCardDTO> result = appStatusTrackService.getDashboardCards();
        assertEquals(0, result.get(6).getValue());
    }

    @Test
    void testGetDashboardCards_Decrease() {
        // curr < prev → negative percentage
        AppStatusTrackDTO stats = fullStats();
        stats.setTotalApplications(50L);
        stats.setTotalApplicationsLastYear(100L);
        when(appStatusTrackRepository.findLatestAggregatedStats()).thenReturn(Optional.of(stats));
        List<MetricCardDTO> result = appStatusTrackService.getDashboardCards();
        assertEquals(-50, result.get(0).getPercentage()); // ((50-100)/100)*100 = -50
    }

    // ═══════════════════ calculatePercentageChange ════════════════════════════

    @Test
    void testCalculatePercentageChange_PrevZero_CurrPositive() {
        // previousValue==0, currentValue>0 → 100
        AppStatusTrackDTO stats = new AppStatusTrackDTO();
        stats.setTotalApplications(10L);
        stats.setTotalApplicationsLastYear(0L);
        when(appStatusTrackRepository.findLatestAggregatedStats()).thenReturn(Optional.of(stats));
        List<MetricCardDTO> result = appStatusTrackService.getDashboardCards();
        assertEquals(100, result.get(0).getPercentage());
    }

    @Test
    void testCalculatePercentageChange_BothZero() {
        // previousValue==0, currentValue==0 → 0
        AppStatusTrackDTO stats = new AppStatusTrackDTO();
        stats.setTotalApplications(0L);
        stats.setTotalApplicationsLastYear(0L);
        when(appStatusTrackRepository.findLatestAggregatedStats()).thenReturn(Optional.of(stats));
        List<MetricCardDTO> result = appStatusTrackService.getDashboardCards();
        assertEquals(0, result.get(0).getPercentage());
    }

    @Test
    void testCalculatePercentageChange_NormalIncrease() {
        AppStatusTrackDTO stats = new AppStatusTrackDTO();
        stats.setTotalApplications(200L);
        stats.setTotalApplicationsLastYear(100L);
        when(appStatusTrackRepository.findLatestAggregatedStats()).thenReturn(Optional.of(stats));
        List<MetricCardDTO> result = appStatusTrackService.getDashboardCards();
        assertEquals(100, result.get(0).getPercentage());
    }

    // ═══════════════════ clampChange + clamp ══════════════════════════════════

    @Test
    void testClampChange_PrevZero_ReturnsHundred() {
        Object[] overall = {100, 100, 100, 100, 100, 100, 100};
        Object[] curr    = {100, 100, 100, 100, 100, 100, 100};
        Object[] prev    = {0, 0, 0, 0, 0, 0, 0}; // all prev=0 → clampChange returns 100
        mockMetricCardDeps(overall, curr, prev, 100L, 100L, 0L);
        List<MetricCardDTO> result = appStatusTrackService.getMetricCards();
        for (MetricCardDTO card : result) {
            assertEquals(100, card.getPercentage());
        }
    }

    @Test
    void testClampChange_PositiveClamp_ExceedsHundred() {
        // prev=10, curr=200 → change=1900% → clamped to 100
        Object[] overall = {100, 100, 100, 100, 100, 100, 100};
        Object[] curr    = {200, 200, 200, 200, 200, 200, 200};
        Object[] prev    = {10, 10, 10, 10, 10, 10, 10};
        mockMetricCardDeps(overall, curr, prev, 100L, 200L, 10L);
        List<MetricCardDTO> result = appStatusTrackService.getMetricCards();
        for (MetricCardDTO card : result) {
            assertEquals(100, card.getPercentage());
        }
    }

    @Test
    void testClampChange_NegativeClamp_BelowMinusHundred() {
        // prev=100, curr=1 → change=-99% (within range)
        // prev=100, curr=0 → change=-100% (boundary)
        // prev=1, curr=0 → change=-100%
        Object[] overall = {100, 100, 100, 100, 100, 100, 100};
        Object[] curr    = {0, 0, 0, 0, 0, 0, 0};
        Object[] prev    = {1, 1, 1, 1, 1, 1, 1};
        mockMetricCardDeps(overall, curr, prev, 100L, 0L, 1L);
        List<MetricCardDTO> result = appStatusTrackService.getMetricCards();
        for (MetricCardDTO card : result) {
            assertEquals(-100, card.getPercentage());
        }
    }

    @Test
    void testClamp_ValueAbove100_ClampsTo100() {
        // via clampChange: prev=1, curr=1000 → 99900% → clamped 100
        Object[] overall = {100, 100, 100, 100, 100, 100, 100};
        Object[] curr    = {1000, 1000, 1000, 1000, 1000, 1000, 1000};
        Object[] prev    = {1, 1, 1, 1, 1, 1, 1};
        mockMetricCardDeps(overall, curr, prev, 100L, 1000L, 1L);
        List<MetricCardDTO> result = appStatusTrackService.getMetricCards();
        assertEquals(100, result.get(0).getPercentage());
    }

    @Test
    void testClamp_ValueBelow_Minus100_ClampsToMinusMinus100() {
        // prev=100, curr=-500 (not realistic but tests branch): use 1 and 0 as workaround
        // Actually prev=100, curr=0 → -100%
        Object[] overall = {100, 100, 100, 100, 100, 100, 100};
        Object[] curr    = {0, 0, 0, 0, 0, 0, 0};
        Object[] prev    = {100, 100, 100, 100, 100, 100, 100};
        mockMetricCardDeps(overall, curr, prev, 100L, 0L, 100L);
        List<MetricCardDTO> result = appStatusTrackService.getMetricCards();
        assertEquals(-100, result.get(0).getPercentage());
    }

    @Test
    void testClampChange_NormalDecrease_InRange() {
        Object[] overall = {100, 100, 100, 100, 100, 100, 100};
        Object[] curr    = {10, 10, 10, 10, 10, 10, 10};
        Object[] prev    = {100, 100, 100, 100, 100, 100, 100};
        mockMetricCardDeps(overall, curr, prev, 100L, 10L, 100L);
        List<MetricCardDTO> result = appStatusTrackService.getMetricCards();
        assertEquals(-90, result.get(0).getPercentage());
    }

    // ═══════════════════ toInt ════════════════════════════════════════════════

    @Test
    void testToInt_NullValue() {
        // getOverallWithPro returns null → toInt returns 0
        Object[] overall = {100, 50, 30, 20, 10, 5, 2};
        Object[] curr    = {100, 50, 30, 20, 10, 5, 2};
        Object[] prev    = {80, 40, 25, 15, 8, 4, 1};
        mockMetricCardDeps(overall, curr, prev, null, null, null);
        List<MetricCardDTO> result = appStatusTrackService.getMetricCards();
        assertNotNull(result);
        assertEquals(8, result.size());
        // "With PRO" card should be 0 (from null overallWithPro)
        MetricCardDTO withPro = result.stream().filter(c -> "With PRO".equals(c.getTitle())).findFirst().orElse(null);
        assertNotNull(withPro);
        assertEquals(0, withPro.getValue());
    }

    @Test
    void testToInt_NumberValue() {
        Object[] overall = {1000L, 500L, 300L, 200L, 100L, 50L, 10L};
        Object[] curr    = {100, 50, 30, 20, 10, 5, 2};
        Object[] prev    = {80, 40, 25, 15, 8, 4, 1};
        mockMetricCardDeps(overall, curr, prev, 100L, 10L, 8L);
        List<MetricCardDTO> result = appStatusTrackService.getMetricCards();
        assertEquals(1000, result.get(0).getValue());
    }

    // ═══════════════════ getMetricCards ════════════════════════════════════════

    @Test
    void testGetMetricCards_AllNormalValues() {
        Object[] overall = {1000, 500, 300, 200, 100, 50, 10};
        Object[] curr    = {100, 50, 30, 20, 10, 5, 2};
        Object[] prev    = {80, 40, 25, 15, 8, 4, 1};
        mockMetricCardDeps(overall, curr, prev, 100L, 10L, 8L);
        List<MetricCardDTO> result = appStatusTrackService.getMetricCards();
        assertEquals(8, result.size());
        assertEquals("Total Applications", result.get(0).getTitle());
        assertEquals(1000, result.get(0).getValue());
    }

    @Test
    void testGetMetricCards_PrevPrevYear() {
        // Ensure currentYearId-1 is used for prev correctly
        when(appStatusTrackRepository.findLatestYearId()).thenReturn(2025);
        Object[] overall = {200, 100, 60, 40, 20, 10, 4};
        Object[] curr    = {200, 100, 60, 40, 20, 10, 4};
        Object[] prev    = {100, 50, 30, 20, 10, 5, 2};
        when(appStatusTrackRepository.getOverallTotals()).thenReturn(Collections.singletonList(overall));
        when(appStatusTrackRepository.getOverallWithPro()).thenReturn(200L);
        when(appStatusTrackRepository.getTotalsByYear(2025)).thenReturn(Collections.singletonList(curr));
        when(appStatusTrackRepository.getTotalsByYear(2024)).thenReturn(Collections.singletonList(prev));
        when(appStatusTrackRepository.getWithProByYear(2025)).thenReturn(20L);
        when(appStatusTrackRepository.getWithProByYear(2024)).thenReturn(10L);
        List<MetricCardDTO> result = appStatusTrackService.getMetricCards();
        assertEquals(8, result.size());
        assertEquals(100, result.get(0).getPercentage()); // 100→200 = 100% clamped
    }

    // ═══════════════════ getDashboardData ════════════════════════════════════

    @Test
    void testGetDashboardData_WithGraph() {
        Object[] overall = {1000, 500, 300, 200, 100, 50, 10};
        Object[] curr    = {100, 50, 30, 20, 10, 5, 2};
        Object[] prev    = {80, 40, 25, 15, 8, 4, 1};
        mockMetricCardDeps(overall, curr, prev, 100L, 10L, 8L);
        GraphResponseDTO graphData = new GraphResponseDTO();
        when(userAppSoldService.generateYearWiseIssuedSoldPercentage()).thenReturn(graphData);
        DashboardResponseDTO result = appStatusTrackService.getDashboardData();
        assertNotNull(result);
        assertEquals(8, result.getMetricCards().size());
        assertSame(graphData, result.getGraphData());
    }

    @Test
    void testGetDashboardData_EmptyGraph() {
        Object[] overall = {0, 0, 0, 0, 0, 0, 0};
        Object[] curr    = {0, 0, 0, 0, 0, 0, 0};
        Object[] prev    = {0, 0, 0, 0, 0, 0, 0};
        mockMetricCardDeps(overall, curr, prev, 0L, 0L, 0L);
        GraphResponseDTO graph = new GraphResponseDTO(Collections.emptyList());
        when(userAppSoldService.generateYearWiseIssuedSoldPercentage()).thenReturn(graph);
        DashboardResponseDTO result = appStatusTrackService.getDashboardData();
        assertNotNull(result.getGraphData());
        assertTrue(result.getGraphData().getGraphBarData().isEmpty());
    }

    // ═══════════════════ getAllDgmEmployees ════════════════════════════════════

    @Test
    void testGetAllDgmEmployees_GroupedByEmployee() {
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{1, "John Doe", 101});
        rows.add(new Object[]{1, "John Doe", 102}); // same emp, extra campus
        rows.add(new Object[]{2, "Jane Smith", 201});
        when(dgmRepository.findAllDgmEmployeesWithCampusId()).thenReturn(rows);
        List<GenericDropdownDTO_Dgm> result = appStatusTrackService.getAllDgmEmployees();
        assertEquals(2, result.size());
        assertEquals(2, result.get(0).getCmpsId().size());
        assertTrue(result.get(0).getCmpsId().containsAll(Arrays.asList(101, 102)));
    }

    @Test
    void testGetAllDgmEmployees_EmptyRows() {
        when(dgmRepository.findAllDgmEmployeesWithCampusId()).thenReturn(Collections.emptyList());
        List<GenericDropdownDTO_Dgm> result = appStatusTrackService.getAllDgmEmployees();
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllDgmEmployees_NullRows() {
        when(dgmRepository.findAllDgmEmployeesWithCampusId()).thenReturn(null);
        List<GenericDropdownDTO_Dgm> result = appStatusTrackService.getAllDgmEmployees();
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllDgmEmployees_NullCampusId() {
        // campusId == null → should NOT be added to the list
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{1, "John Doe", null}); // null campusId
        when(dgmRepository.findAllDgmEmployeesWithCampusId()).thenReturn(rows);
        List<GenericDropdownDTO_Dgm> result = appStatusTrackService.getAllDgmEmployees();
        assertEquals(1, result.size());
        assertTrue(result.get(0).getCmpsId().isEmpty()); // null campus not added
    }

    @Test
    void testGetAllDgmEmployees_DuplicateCampusId_NotAdded() {
        // Same campusId entered twice → should only appear once
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{1, "John Doe", 101});
        rows.add(new Object[]{1, "John Doe", 101}); // duplicate
        when(dgmRepository.findAllDgmEmployeesWithCampusId()).thenReturn(rows);
        List<GenericDropdownDTO_Dgm> result = appStatusTrackService.getAllDgmEmployees();
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getCmpsId().size()); // only one 101
    }

    @Test
    void testGetAllDgmEmployees_MultipleDgmsWithSingleCampus() {
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{10, "Alice", 500});
        rows.add(new Object[]{20, "Bob", 600});
        rows.add(new Object[]{30, "Carol", 700});
        when(dgmRepository.findAllDgmEmployeesWithCampusId()).thenReturn(rows);
        List<GenericDropdownDTO_Dgm> result = appStatusTrackService.getAllDgmEmployees();
        assertEquals(3, result.size());
        assertEquals("Alice", result.get(0).getName());
    }

    // ═══════════════════ clamp — reflection tests for all 3 branches ══════════

    @Test
    void testClamp_ValueExactlyAbove100_ViaReflection() throws Exception {
        Method m = AppStatusTrackService.class.getDeclaredMethod("clamp", double.class);
        m.setAccessible(true);
        // value > 100 → return 100
        int result = (int) m.invoke(appStatusTrackService, 500.0);
        assertEquals(100, result);
    }

    @Test
    void testClamp_ValueBelow_Minus100_ViaReflection() throws Exception {
        Method m = AppStatusTrackService.class.getDeclaredMethod("clamp", double.class);
        m.setAccessible(true);
        // value < -100 → return -100
        int result = (int) m.invoke(appStatusTrackService, -500.0);
        assertEquals(-100, result);
    }

    @Test
    void testClamp_ValueInRange_ViaReflection() throws Exception {
        Method m = AppStatusTrackService.class.getDeclaredMethod("clamp", double.class);
        m.setAccessible(true);
        // normal value → rounds to int
        int result = (int) m.invoke(appStatusTrackService, -75.6);
        assertEquals(-76, result);
    }

    @Test
    void testClamp_ExactBoundary100_ViaReflection() throws Exception {
        Method m = AppStatusTrackService.class.getDeclaredMethod("clamp", double.class);
        m.setAccessible(true);
        // value == 100 exactly → normal round
        int result = (int) m.invoke(appStatusTrackService, 100.0);
        assertEquals(100, result);
    }

    @Test
    void testClamp_ExactBoundaryMinus100_ViaReflection() throws Exception {
        Method m = AppStatusTrackService.class.getDeclaredMethod("clamp", double.class);
        m.setAccessible(true);
        // value == -100 exactly → normal round (not < -100)
        int result = (int) m.invoke(appStatusTrackService, -100.0);
        assertEquals(-100, result);
    }
}
