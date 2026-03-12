package com.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.application.dto.DashboardResponseDTO;
import com.application.entity.AcademicYear;
import com.application.entity.AppStatusTrackView;
import com.application.entity.Distribution;
import com.application.repository.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AdminDashboardServiceTest {

    @Mock
    private AdminAppRepository adminAppRepository;
    @Mock
    private AcademicYearRepository academicYearRepository;
    @Mock
    private DistributionRepository distributionRepository;
    @Mock
    private AppStatusTrackViewRepository appStatusTrackViewRepository;
    @Mock
    private AppStatusTrackRepository appStatusTrackRepository;
    @Mock
    private BalanceTrackRepository balanceTrackRepository;
    @Mock
    private UserAppSoldRepository userAppSoldRepository;

    @InjectMocks
    private AdminDashboardService adminDashboardService;

    @Test
    void testGetDashboardData_Success() {
        AcademicYear yr = new AcademicYear(1, 2026, "2026-27", 1);
        when(academicYearRepository.findByYearAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(yr));
        when(academicYearRepository.findById(anyInt())).thenReturn(Optional.of(yr));
        when(academicYearRepository.findAllActiveOrderedByYearDesc()).thenReturn(Collections.singletonList(yr));
        when(academicYearRepository.findByAcdcYearIdIn(anyList())).thenReturn(Collections.singletonList(yr));

        when(adminAppRepository.sumTotalAppByEmployeeAndAcademicYear(anyInt(), anyInt())).thenReturn(100L);
        
        Distribution dist = new Distribution();
        dist.setAppStartNo(1); dist.setAppEndNo(5);
        when(distributionRepository.findByCreatedByAndYear(anyInt(), anyInt())).thenReturn(Collections.singletonList(dist));

        AppStatusTrackView app = new AppStatusTrackView();
        app.setNum(1); app.setStatus("confirmed");
        when(appStatusTrackViewRepository.findByApplicationNumberRange(anyInt(), anyInt())).thenReturn(Collections.singletonList(app));

        DashboardResponseDTO result = adminDashboardService.getDashboardData(1);
        assertNotNull(result);
        assertFalse(result.getMetricCards().isEmpty());
    }

    @Test
    void testGetDashboardData_EmptyResources() {
        when(academicYearRepository.findByYearAndIsActive(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(academicYearRepository.findAllActiveOrderedByYearDesc()).thenReturn(Collections.emptyList());

        DashboardResponseDTO result = adminDashboardService.getDashboardData(1);
        assertNotNull(result);
        assertEquals(0, result.getMetricCards().get(0).getValue());
    }

    @Test
    void testGetDashboardData_FallbackToLatestYear() {
        AcademicYear latestYr = new AcademicYear(2, 2025, "2025-26", 1);
        when(academicYearRepository.findByYearAndIsActive(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(academicYearRepository.findAllActiveOrderedByYearDesc()).thenReturn(Collections.singletonList(latestYr));
        when(academicYearRepository.findById(anyInt())).thenReturn(Optional.of(latestYr));

        DashboardResponseDTO result = adminDashboardService.getDashboardData(1);
        assertNotNull(result);
    }

    @Test
    void testGetDashboardData_VariousStatuses() {
        AcademicYear yr = new AcademicYear(1, 2026, "2026-27", 1);
        when(academicYearRepository.findByYearAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(yr));
        when(academicYearRepository.findById(anyInt())).thenReturn(Optional.of(yr));
        
        Distribution dist = new Distribution();
        dist.setAppStartNo(1); dist.setAppEndNo(10);
        when(distributionRepository.findByCreatedByAndYear(anyInt(), anyInt())).thenReturn(Collections.singletonList(dist));

        List<AppStatusTrackView> apps = new ArrayList<>();
        // Grouping status variations to cover normalizeStatus logic
        String[] statuses = {
            "sold", "not confirmed", "fast sale", "fast-sale", "fast_sale", "fastsale",
            "confirmed", "damaged", 
            "unavailable", "un available", "un_available", "un-available",
            "with pro", "withpro", "with_pro", "with-pro",
            "payment pending", "paymentpending", "payment_pending", "payment-pending",
            null, "unknown"
        };
        for (int i = 0; i < statuses.length; i++) {
            AppStatusTrackView a = new AppStatusTrackView();
            a.setNum(i + 1);
            a.setStatus(statuses[i]);
            apps.add(a);
        }
        when(appStatusTrackViewRepository.findByApplicationNumberRange(anyInt(), anyInt())).thenReturn(apps);

        DashboardResponseDTO result = adminDashboardService.getDashboardData(1);
        assertNotNull(result);
    }

    @Test
    void testGetDashboardData_WithProStatusHandled() {
        AcademicYear yr = new AcademicYear(1, 2026, "2026-27", 1);
        when(academicYearRepository.findByYearAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(yr));
        when(academicYearRepository.findById(anyInt())).thenReturn(Optional.of(yr));

        Distribution dist = new Distribution();
        dist.setAppStartNo(1); dist.setAppEndNo(1);
        when(distributionRepository.findByCreatedByAndYear(anyInt(), anyInt())).thenReturn(Collections.singletonList(dist));

        AppStatusTrackView app = new AppStatusTrackView();
        app.setNum(1);
        app.setStatus("payment pending");
        when(appStatusTrackViewRepository.findByApplicationNumberRange(anyInt(), anyInt())).thenReturn(Collections.singletonList(app));

        DashboardResponseDTO result = adminDashboardService.getDashboardData(1);
        assertNotNull(result);
        assertEquals(1, result.getMetricCards().get(7).getValue()); // with_pro card
    }

    @Test
    void testGenerateGraphData_FallbackToSequential() {
        AcademicYear yr = new AcademicYear(5, 2026, "2026-27", 1);
        when(academicYearRepository.findByYearAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(yr));
        
        // Mock findById to return empty for the graph year ID to trigger fallback
        when(academicYearRepository.findById(anyInt())).thenReturn(Optional.empty());

        DashboardResponseDTO result = adminDashboardService.getDashboardData(1);
        assertNotNull(result);
    }

    @Test
    void testPercentageCalculations_EdgeCases() {
        AcademicYear yr = new AcademicYear(1, 2026, "2026-27", 1);
        when(academicYearRepository.findByYearAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(yr));
        when(academicYearRepository.findById(anyInt())).thenReturn(Optional.of(yr));

        // Mock current total apps = 100, prev total apps = 0 (triggers 100% growth)
        when(adminAppRepository.sumTotalAppByEmployeeAndAcademicYear(anyInt(), eq(1))).thenReturn(100L);
        when(adminAppRepository.sumTotalAppByEmployeeAndAcademicYear(anyInt(), eq(0))).thenReturn(0L);

        DashboardResponseDTO result = adminDashboardService.getDashboardData(1);
        assertNotNull(result);
        assertEquals(100, result.getMetricCards().get(0).getPercentage());
    }

    @Test
    void testNegativeChangeClamping() {
         AcademicYear yr = new AcademicYear(10, 2026, "2026-27", 1);
         when(academicYearRepository.findByYearAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(yr));
         when(academicYearRepository.findById(anyInt())).thenReturn(Optional.of(yr));

         // Current = 10, Previous = 1000 -> raw change = -99%
         when(adminAppRepository.sumTotalAppByEmployeeAndAcademicYear(anyInt(), eq(10))).thenReturn(10L);
         when(adminAppRepository.sumTotalAppByEmployeeAndAcademicYear(anyInt(), eq(9))).thenReturn(1000L);

         DashboardResponseDTO result = adminDashboardService.getDashboardData(1);
         assertNotNull(result);
    }

    @Test
    void testCalculateAvailableByAmount_NegativeSafety() {
        AcademicYear yr = new AcademicYear(1, 2026, "2026-27", 1);
        when(academicYearRepository.findByYearAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(yr));
        when(academicYearRepository.findById(anyInt())).thenReturn(Optional.of(yr));

        // total_app = 10, distributed = 20 -> available = -10 -> should be clamped to 0
        when(adminAppRepository.sumTotalAppByEmployeeAndAcademicYear(anyInt(), anyInt())).thenReturn(10L);
        when(distributionRepository.sumTotalAppCountByCreatedByAndYear(anyInt(), anyInt())).thenReturn(20);

        DashboardResponseDTO result = adminDashboardService.getDashboardData(1);
        assertNotNull(result);
        assertEquals(0, result.getMetricCards().get(3).getValue()); // Available card
    }

    @Test
    void testCountApplicationsByStatus_EmptyDistributions() {
        AcademicYear yr = new AcademicYear(1, 2026, "2026-27", 1);
        when(academicYearRepository.findByYearAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(yr));
        when(academicYearRepository.findById(anyInt())).thenReturn(Optional.of(yr));
        
        when(distributionRepository.findByCreatedByAndYear(anyInt(), anyInt())).thenReturn(null);

        DashboardResponseDTO result = adminDashboardService.getDashboardData(1);
        assertNotNull(result);
        assertEquals(0, result.getMetricCards().get(1).getValue()); // Sold card
    }

    @Test
    void testCalculateAvailableByAmount_NullChecks() {
        AcademicYear yr = new AcademicYear(1, 2026, "2026-27", 1);
        when(academicYearRepository.findByYearAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(yr));
        when(academicYearRepository.findById(anyInt())).thenReturn(Optional.of(yr));

        // Test with nulls from repositories
        when(adminAppRepository.sumTotalAppByEmployeeAndAcademicYear(anyInt(), anyInt())).thenReturn(null);
        when(distributionRepository.sumTotalAppCountByCreatedByAndYear(anyInt(), anyInt())).thenReturn(null);

        DashboardResponseDTO result = adminDashboardService.getDashboardData(1);
        assertNotNull(result);
        assertEquals(0, result.getMetricCards().get(3).getValue()); // Available card
    }

    @Test
    void testPrivateHelperMethods_Reflection() throws Exception {
        // Test clamp(double)
        java.lang.reflect.Method clampMethod = AdminDashboardService.class.getDeclaredMethod("clamp", double.class);
        clampMethod.setAccessible(true);
        
        assertEquals(100, (int) clampMethod.invoke(adminDashboardService, 150.0));
        assertEquals(-100, (int) clampMethod.invoke(adminDashboardService, -150.0));
        assertEquals(50, (int) clampMethod.invoke(adminDashboardService, 50.4));
        assertEquals(51, (int) clampMethod.invoke(adminDashboardService, 50.6));

        // Test clampChange(int, int)
        java.lang.reflect.Method clampChangeMethod = AdminDashboardService.class.getDeclaredMethod("clampChange", int.class, int.class);
        clampChangeMethod.setAccessible(true);

        assertEquals(0, (int) clampChangeMethod.invoke(adminDashboardService, 0, 0));
        assertEquals(100, (int) clampChangeMethod.invoke(adminDashboardService, 0, 10));
        assertEquals(100, (int) clampChangeMethod.invoke(adminDashboardService, 10, 50)); // 400% -> clamped to 100
        assertEquals(-100, (int) clampChangeMethod.invoke(adminDashboardService, 50, 0)); // -100%
        assertEquals(0, (int) clampChangeMethod.invoke(adminDashboardService, 10, 10));
    }
}

