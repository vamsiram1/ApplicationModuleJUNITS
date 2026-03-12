package com.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.application.dto.DistributionGetTableDTO;
import com.application.entity.Distribution;
import com.application.repository.AdminAppRepository;
import com.application.repository.DistributionRepository;
import com.application.repository.EmployeeRepository;
import com.application.repository.CampusProViewRepository;
import com.application.repository.ProDetailsRepository;
import com.application.repository.AppStatusTrackViewRepository;
import com.application.repository.StateRepository;
import com.application.repository.DistrictRepository;
import com.application.repository.CityRepository;
import com.application.entity.*;
import com.application.dto.AppSeriesDTO;
import java.util.Optional;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DistributionGetTableServiceTest {

    @Mock
    private DistributionRepository distributionRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private AdminAppRepository adminAppRepository;

    @Mock
    private CampusProViewRepository campusProViewRepository;

    @Mock
    private ProDetailsRepository proDetailsRepository;

    @Mock
    private AppStatusTrackViewRepository appStatusTrackViewRepository;

    @Mock
    private StateRepository stateRepository;

    @Mock
    private DistrictRepository districtRepository;

    @Mock
    private CityRepository cityRepository;

    @InjectMocks
    private DistributionGetTableService distributionGetTableService;

    @Test
    void testGetDistributionsByEmployeeAndIssuedToType() {
        // Arrange
        int empId = 1;
        int issuedToTypeId = 4;

        Distribution distribution = new Distribution();
        distribution.setAppDistributionId(101);
        distribution.setAppStartNo(1);
        distribution.setAppEndNo(10);
        distribution.setTotalAppCount(10);
        distribution.setAmount(100.0f);
        distribution.setCreated_by(empId);

        when(distributionRepository.findByCreatedByAndIssuedToType(empId, issuedToTypeId))
                .thenReturn(Collections.singletonList(distribution));

        when(employeeRepository.findMobileNoByEmpId(empId)).thenReturn("9876543210");

        // Act
        List<DistributionGetTableDTO> result = distributionGetTableService
                .getDistributionsByEmployeeAndIssuedToType(empId, issuedToTypeId);

        // Assert
        assertThat(result).hasSize(1);
        DistributionGetTableDTO dto = result.get(0);
        assertThat(dto.getAppDistributionId()).isEqualTo(101);
        assertThat(dto.getDisplaySeries()).isEqualTo("1 - 10");
        assertThat(dto.getMobileNmuber()).isEqualTo(Long.valueOf(9876543210L));
    }

    @Test
    void testGetDistributionsWithDifferentIssuedToTypes() {
        int empId = 1;
        Distribution d1 = new Distribution();
        d1.setAppDistributionId(101);
        d1.setAppStartNo(1);
        d1.setAppEndNo(10);
        d1.setAmount(100.0f);
        d1.setIssued_to_emp_id(2); // Branch: issuedToEmpId != null

        Distribution d2 = new Distribution();
        d2.setAppDistributionId(102);
        d2.setAppStartNo(11);
        d2.setAppEndNo(20);
        d2.setAmount(100.0f);
        d2.setIssued_to_pro_id(301); // Branch: issuedToProId != null
        AppIssuedType proType = new AppIssuedType();
        proType.setAppIssuedId(4);
        d2.setIssuedToType(proType);

        when(distributionRepository.findByCreatedByAndIssuedToType(anyInt(), anyInt()))
                .thenReturn(List.of(d1, d2));

        // Mock CampusProView for d2
        com.application.dto.GenericDropdownDTO proDto = mock(com.application.dto.GenericDropdownDTO.class);
        when(proDto.getName()).thenReturn("PRO Name");
        when(campusProViewRepository.findDropdownByCampusId(301)).thenReturn(List.of(proDto));

        List<DistributionGetTableDTO> result = distributionGetTableService
                .getDistributionsByEmployeeAndIssuedToType(empId, 4);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getIssued_to_emp_id()).isEqualTo(2);
        assertThat(result.get(1).getIssued_to_emp_id()).isEqualTo(301);
        assertThat(result.get(1).getIssuedToName()).isEqualTo("PRO Name");
    }

    @Test
    void testGetDistributionsWithLocationsAndMasterRecords() {
        Distribution d = new Distribution();
        d.setAppDistributionId(1);
        d.setAppStartNo(1);
        d.setAppEndNo(10);
        d.setAmount(500.0f);

        State s = new State();
        s.setStateId(10);
        s.setStateName("StateXY");
        d.setState(s);
        District dist = new District();
        dist.setDistrictId(20);
        dist.setDistrictName("DistXY");
        d.setDistrict(dist);
        City city = new City();
        city.setCityId(30);
        city.setCityName("CityXY");
        d.setCity(city);

        AcademicYear ay = new AcademicYear();
        ay.setAcdcYearId(1);
        ay.setAcademicYear("2024");
        d.setAcademicYear(ay);

        when(distributionRepository.findByCreatedByAndIssuedToType(anyInt(), anyInt())).thenReturn(List.of(d));

        AdminApp master = new AdminApp();
        master.setAppFromNo(100);
        master.setAppToNo(200);
        when(adminAppRepository.findMasterRecordByYearAndAmount(1, 500.0)).thenReturn(List.of(master));

        List<DistributionGetTableDTO> result = distributionGetTableService.getDistributionsByEmployeeAndIssuedToType(1,
                4);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatename()).isEqualTo("StateXY");
        assertThat(result.get(0).getDistrictname()).isEqualTo("DistXY");
        assertThat(result.get(0).getCityname()).isEqualTo("CityXY");
    }

    @Test
    void testGetMobileByCmpsEmpId_AllBranches() {
        // Branch: viewRecord == null
        when(campusProViewRepository.findByEmp_id(101)).thenReturn(Optional.empty());
        assertThat(distributionGetTableService.getMobileByCmpsEmpId(101)).isNull();

        // Branch: isOurEmp == 1
        CampusProView v1 = new CampusProView();
        v1.setIsOurEmp(1);
        when(campusProViewRepository.findByEmp_id(102)).thenReturn(Optional.of(v1));
        when(employeeRepository.findMobileNoByEmpId(102)).thenReturn("1111111111");
        assertThat(distributionGetTableService.getMobileByCmpsEmpId(102)).isEqualTo("1111111111");

        // Branch: isOurEmp == 0
        CampusProView v2 = new CampusProView();
        v2.setIsOurEmp(0);
        when(campusProViewRepository.findByEmp_id(103)).thenReturn(Optional.of(v2));
        when(proDetailsRepository.findMobileNoByProDetlId(103)).thenReturn(2222222222L);
        assertThat(distributionGetTableService.getMobileByCmpsEmpId(103)).isEqualTo("2222222222");
    }

    @Test
    void testGetProSeriesByDistribution_Complex() {
        // Branch: distOpt.isEmpty()
        when(distributionRepository.findById(999)).thenReturn(Optional.empty());
        assertThat(distributionGetTableService.getProSeriesByDistribution(999, 1, 10, 4)).isEmpty();

        // Branch: Success with gaps
        Distribution d = new Distribution();
        d.setAppDistributionId(1);
        d.setAppStartNo(1);
        d.setAppEndNo(10);
        when(distributionRepository.findById(1)).thenReturn(Optional.of(d));

        AppStatusTrackView a1 = new AppStatusTrackView();
        a1.setNum(1);
        a1.setStatus("WITH PRO");
        AppStatusTrackView a2 = new AppStatusTrackView();
        a2.setNum(2);
        a2.setStatus("WITH PRO");
        AppStatusTrackView a4 = new AppStatusTrackView();
        a4.setNum(4);
        a4.setStatus("WITH PRO");

        when(appStatusTrackViewRepository.findByApplicationNumberRange(1, 4)).thenReturn(List.of(a1, a2, a4));

        List<AppSeriesDTO> seriesList = distributionGetTableService.getProSeriesByDistribution(1, 1, 4, 4);

        // Should find 1-2 and 4-4
        assertThat(seriesList).hasSize(2);
        assertThat(seriesList.get(0).getDisplaySeries()).isEqualTo("1 - 2");
        assertThat(seriesList.get(1).getDisplaySeries()).isEqualTo("4 - 4");
    }

    @Test
    void testGetDistributions_CatchBlock() {
        Distribution d = new Distribution();
        // Force NPE by keeping fields null and causing some logic to fail or just
        // mocking repository to throw
        when(distributionRepository.findByCreatedByAndIssuedToType(anyInt(), anyInt())).thenReturn(List.of(d));
        // d.getAppStartNo() will return 0 (primitive), but let's say d is mocked and
        // throws
        Distribution dMock = mock(Distribution.class);
        when(dMock.getAppStartNo()).thenThrow(new RuntimeException("Test Exception"));
        when(distributionRepository.findByCreatedByAndIssuedToType(1, 4)).thenReturn(List.of(dMock));

        List<DistributionGetTableDTO> result = distributionGetTableService.getDistributionsByEmployeeAndIssuedToType(1,
                4);
        assertThat(result.get(0).getDisplaySeries()).isEqualTo("Error loading data");
    }

    @Test
    void testGetDistributions_LocationNameFallbacks() {
        // Test Campus fallback
        Distribution d1 = new Distribution();
        d1.setAppDistributionId(1);
        Campus c = new Campus();
        c.setCampusId(1);
        c.setCampusName("CampusName");
        d1.setCampus(c);
        d1.setAmount(100.0f);
        d1.setAppStartNo(1);
        d1.setAppEndNo(10);

        // Test Zone fallback
        Distribution d2 = new Distribution();
        d2.setAppDistributionId(2);
        Zone z = new Zone();
        z.setZoneId(1);
        z.setZoneName("ZoneName");
        d2.setZone(z);
        d2.setAmount(100.0f);
        d2.setAppStartNo(11);
        d2.setAppEndNo(20);

        // Test District fallback
        Distribution d3 = new Distribution();
        d3.setAppDistributionId(3);
        District dist = new District();
        dist.setDistrictId(1);
        dist.setDistrictName("DistrictName");
        d3.setDistrict(dist);
        d3.setAmount(100.0f);
        d3.setAppStartNo(21);
        d3.setAppEndNo(30);

        // Test City fallback
        Distribution d4 = new Distribution();
        d4.setAppDistributionId(4);
        City city = new City();
        city.setCityId(1);
        city.setCityName("CityName");
        d4.setCity(city);
        d4.setAmount(100.0f);
        d4.setAppStartNo(31);
        d4.setAppEndNo(40);

        // Test State fallback
        Distribution d5 = new Distribution();
        d5.setAppDistributionId(5);
        State s = new State();
        s.setStateId(1);
        s.setStateName("StateName");
        d5.setState(s);
        d5.setAmount(100.0f);
        d5.setAppStartNo(41);
        d5.setAppEndNo(50);

        when(distributionRepository.findByCreatedByAndIssuedToType(1, 99)).thenReturn(List.of(d1, d2, d3, d4, d5));

        List<DistributionGetTableDTO> results = distributionGetTableService.getDistributionsByEmployeeAndIssuedToType(1,
                99);

        assertThat(results.get(0).getIssuedToName()).isEqualTo("CampusName");
        assertThat(results.get(1).getIssuedToName()).isEqualTo("ZoneName");
        assertThat(results.get(2).getIssuedToName()).isEqualTo("DistrictName");
        assertThat(results.get(3).getIssuedToName()).isEqualTo("CityName");
        assertThat(results.get(4).getIssuedToName()).isEqualTo("StateName");
    }

    @Test
    void testGetDistributions_ProListEdgeCases() {
        Distribution d = new Distribution();
        d.setAppDistributionId(101);
        d.setIssued_to_pro_id(301);
        d.setAmount(100.0f);
        d.setAppStartNo(1);
        d.setAppEndNo(10);
        AppIssuedType proType = new AppIssuedType();
        proType.setAppIssuedId(4);
        d.setIssuedToType(proType);

        when(distributionRepository.findByCreatedByAndIssuedToType(1, 4)).thenReturn(List.of(d));

        // Case: proList is empty
        when(campusProViewRepository.findDropdownByCampusId(301)).thenReturn(List.of());
        List<DistributionGetTableDTO> r1 = distributionGetTableService.getDistributionsByEmployeeAndIssuedToType(1, 4);
        assertThat(r1.get(0).getIssuedToName()).isNull();

        // Case: Repository throws exception
        when(campusProViewRepository.findDropdownByCampusId(301)).thenThrow(new RuntimeException("DB Error"));
        List<DistributionGetTableDTO> r2 = distributionGetTableService.getDistributionsByEmployeeAndIssuedToType(1, 4);
        assertThat(r2.get(0).getIssuedToName()).isNull();
    }

    @Test
    void testGetMobileByCmpsEmpId_NullCases() {
        // Case: isOurEmp is null
        CampusProView v1 = new CampusProView();
        v1.setIsOurEmp(null);
        when(campusProViewRepository.findByEmp_id(1)).thenReturn(Optional.of(v1));
        assertThat(distributionGetTableService.getMobileByCmpsEmpId(1)).isNull();

        // Case: proDetailsRepository returns null
        CampusProView v2 = new CampusProView();
        v2.setIsOurEmp(0);
        when(campusProViewRepository.findByEmp_id(2)).thenReturn(Optional.of(v2));
        when(proDetailsRepository.findMobileNoByProDetlId(2)).thenReturn(null);
        assertThat(distributionGetTableService.getMobileByCmpsEmpId(2)).isNull();
    }

    @Test
    void testGetProSeries_StatusVariationsAndEdgeCases() {
        Distribution d = new Distribution();
        d.setAppDistributionId(1);
        when(distributionRepository.findById(1)).thenReturn(Optional.of(d));

        // Mismatch warning branch
        distributionGetTableService.getProSeriesByDistribution(1, 1, 5, 99);

        // Status variations filtering
        AppStatusTrackView a1 = new AppStatusTrackView();
        a1.setNum(1);
        a1.setStatus(null); // Should be filtered
        AppStatusTrackView a2 = new AppStatusTrackView();
        a2.setNum(2);
        a2.setStatus("SOLD"); // Should be filtered
        AppStatusTrackView a3 = new AppStatusTrackView();
        a3.setNum(3);
        a3.setStatus("with_pro"); // Should match
        AppStatusTrackView a4 = new AppStatusTrackView();
        a4.setNum(4);
        a4.setStatus("  WITH PRO  "); // Should match

        when(appStatusTrackViewRepository.findByApplicationNumberRange(1, 5)).thenReturn(List.of(a1, a2, a3, a4));

        List<AppSeriesDTO> series = distributionGetTableService.getProSeriesByDistribution(1, 1, 5, 4);
        assertThat(series).hasSize(1);
        assertThat(series.get(0).getDisplaySeries()).isEqualTo("3 - 4");

        // proApps.isEmpty() branch
        when(appStatusTrackViewRepository.findByApplicationNumberRange(1, 5)).thenReturn(List.of());
        assertThat(distributionGetTableService.getProSeriesByDistribution(1, 1, 5, 4)).isEmpty();

        // Exception branch
        when(distributionRepository.findById(1)).thenThrow(new RuntimeException("Error"));
        assertThat(distributionGetTableService.getProSeriesByDistribution(1, 1, 5, 4)).isEmpty();
    }

    @Test
    void testMobileParsing_Exception() {
        Distribution d = new Distribution();
        d.setAppDistributionId(101);
        d.setCreated_by(1);
        d.setAmount(100.0f);
        d.setAppStartNo(1);
        d.setAppEndNo(10);
        when(distributionRepository.findByCreatedByAndIssuedToType(1, 4)).thenReturn(List.of(d));
        when(employeeRepository.findMobileNoByEmpId(1)).thenReturn("INVALID_LONG");

        // This should hit the catch block at line 100 within the try-catch at 92
        List<DistributionGetTableDTO> result = distributionGetTableService.getDistributionsByEmployeeAndIssuedToType(1,
                4);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getMobileNmuber()).isNull();
    }
}
