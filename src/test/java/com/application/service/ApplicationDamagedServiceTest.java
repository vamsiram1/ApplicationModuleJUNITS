package com.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.application.dto.*;
import com.application.entity.*;
import com.application.exception.ApplicationAlreadyExistsException;
import com.application.repository.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
public class ApplicationDamagedServiceTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private AppStatusRepository appStatusRepository;

    @Mock
    private StatusRepository statusRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private CampusRepository campusRepository;

    @Mock
    private CampusProViewRepository campusProViewRepository;

    @Mock
    private AppStatusTrackViewRepository appStatusTrackViewRepository;

    @Mock
    private ApplicationStatusRepository applicationStatusRepository;

    @Mock
    private DgmRepository dgmRepository;

    @Mock
    private ZoneRepository zoneRepository;

    @Mock
    private StudentAcademicDetailsRepository studentAcademicDetailsRepository;

    @InjectMocks
    private ApplicationDamagedService damagedService;

    private ApplicationDamagedDto damagedDto;
    private AppStatus appStatusEntity;
    private Status statusEntity;
    private Campus campus;
    private Employee proEmployee;
    private Zone zone;
    private Employee dgmEmployee;
    private ApplicationStatus applicationStatus;

    @BeforeEach
    void setUp() {
        damagedDto = new ApplicationDamagedDto();
        damagedDto.setApplicationNo(1001);
        damagedDto.setStatusId(1);
        damagedDto.setCampusId(101);
        damagedDto.setProId(201);
        damagedDto.setZoneId(1);
        damagedDto.setDgmEmpId(301);
        damagedDto.setReason("Damaged during transit");
        damagedDto.setCreatedBy(2);
        damagedDto.setUpdatedBy(2);

        appStatusEntity = new AppStatus();
        appStatusEntity.setApp_no(1001);
        
        statusEntity = new Status();
        statusEntity.setStatus_id(1);
        statusEntity.setStatus_type("DAMAGED");
        
        campus = new Campus();
        campus.setCampusId(101);
        campus.setCampusName("Test Campus");
        
        proEmployee = new Employee();
        proEmployee.setEmp_id(201);
        proEmployee.setFirst_name("John");
        proEmployee.setLast_name("Doe");
        
        zone = new Zone();
        zone.setZoneId(1);
        zone.setZoneName("Test Zone");
        
        dgmEmployee = new Employee();
        dgmEmployee.setEmp_id(301);
        dgmEmployee.setFirst_name("Jane");
        dgmEmployee.setLast_name("Smith");

        applicationStatus = new ApplicationStatus();
        applicationStatus.setStatus_id(1);
        applicationStatus.setStatus("DAMAGED");
    }

    @Test
    void testGetEntityByApplicationNo() {
        AppStatusTrackView view = new AppStatusTrackView();
        view.setNum(1001);
        when(appStatusTrackViewRepository.findById(1001)).thenReturn(Optional.of(view));

        AppStatusTrackView result = damagedService.getEntityByApplicationNo(1001);
        assertNotNull(result);
        assertEquals(1001, result.getNum());
    }

    @Test
    void testGetDetailsByApplicationNo() {
        AppStatusTrackView view = new AppStatusTrackView();
        view.setNum(1001);
        view.setPro_name("John");
        view.setStatus("DAMAGED");
        when(appStatusTrackViewRepository.findById(1001)).thenReturn(Optional.of(view));

        Appstatusdtodamaged result = damagedService.getDetailsByApplicationNo(1001);
        assertNotNull(result);
        assertEquals(1001, result.getApplicationNo());
        assertEquals("John", result.getProName());
        assertEquals("DAMAGED", result.getStatus());
    }

    @Test
    void testGetDetailsByApplicationNo_Null() {
        when(appStatusTrackViewRepository.findById(9999)).thenReturn(Optional.empty());
        Appstatusdtodamaged result = damagedService.getDetailsByApplicationNo(9999);
        assertNull(result);
    }

    @Test
    void testGetAllZoneEmployees() {
        List<Employee> employees = Arrays.asList(new Employee(), new Employee());
        when(employeeRepository.findAll()).thenReturn(employees);

        List<Employee> result = damagedService.getAllZoneEmployees();
        assertEquals(2, result.size());
    }

    @Test
    void testGetActiveCampusesDropdown() {
        List<GenericDropdownDTO> dropdowns = Arrays.asList(new GenericDropdownDTO(), new GenericDropdownDTO());
        when(campusRepository.findAllActiveCampusesForDropdown()).thenReturn(dropdowns);

        List<GenericDropdownDTO> result = damagedService.getActiveCampusesDropdown();
        assertEquals(2, result.size());
    }

    @Test
    void testGetDgmCampusesDropdown() {
        List<GenericDropdownDTO> dropdowns = Arrays.asList(new GenericDropdownDTO());
        when(dgmRepository.findDistinctActiveCampusesByDgm()).thenReturn(dropdowns);

        List<GenericDropdownDTO> result = damagedService.getDgmCampusesDropdown();
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllStatus() {
        List<ApplicationStatus> statuses = Arrays.asList(new ApplicationStatus());
        when(applicationStatusRepository.findByIsActive(1)).thenReturn(statuses);

        List<ApplicationStatus> result = damagedService.getAllStatus();
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllZones() {
        List<GenericDropdownDTO> zones = Arrays.asList(new GenericDropdownDTO());
        when(zoneRepository.findAllActiveZonesForDropdown()).thenReturn(zones);

        List<GenericDropdownDTO> result = damagedService.getAllZones();
        assertEquals(1, result.size());
    }

    @Test
    void testGetCampusesByDgmId() {
        Dgm dgmEntry = new Dgm();
        dgmEntry.setCampus(campus);
        when(dgmRepository.findByDgmId(301)).thenReturn(Arrays.asList(dgmEntry));

        List<Campus> result = damagedService.getCampusesByDgmId(301);
        assertEquals(1, result.size());
        assertEquals(101, result.get(0).getCampusId());
    }

    @Test
    void testGetCampusesByDgmId_Empty() {
        when(dgmRepository.findByDgmId(999)).thenReturn(Collections.emptyList());
        List<Campus> result = damagedService.getCampusesByDgmId(999);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAppStatusDetails() {
        AppStatus as = new AppStatus();
        as.setEmployee(proEmployee);
        as.setZone(zone);
        as.setEmployee2(dgmEmployee);
        as.setCampus(campus);
        Status ast = new Status();
        ast.setStatus_type("DAMAGED");
        as.setStatus(ast);
        as.setReason("Test Reason");

        when(appStatusRepository.findByApplicationNumber(1001)).thenReturn(Optional.of(as));

        Optional<AppStatusDetailsDTO> result = damagedService.getAppStatusDetails(1001);
        assertTrue(result.isPresent());
        assertEquals("John Doe", result.get().getProName());
        assertEquals("Test Zone", result.get().getZoneName());
        assertEquals("Jane Smith", result.get().getDgmEmpName());
        assertEquals("Test Campus", result.get().getCampusName());
        assertEquals("DAMAGED", result.get().getStatus());
        assertEquals("Test Reason", result.get().getReason());
    }

    @Test
    void testGetAppStatusDetails_Empty() {
        when(appStatusRepository.findByApplicationNumber(9999)).thenReturn(Optional.empty());
        Optional<AppStatusDetailsDTO> result = damagedService.getAppStatusDetails(9999);
        assertFalse(result.isPresent());
    }

    @Test
    void testGetCampusDtosByZoneId() {
        when(zoneRepository.findById(1)).thenReturn(Optional.of(zone));
        List<CampusDto> dtos = Arrays.asList(new CampusDto());
        when(campusRepository.findByZoneAsDto(zone)).thenReturn(dtos);

        List<CampusDto> result = damagedService.getCampusDtosByZoneId(1);
        assertEquals(1, result.size());
    }

    @Test
    void testGetCampusDtosByZoneId_Empty() {
        when(zoneRepository.findById(999)).thenReturn(Optional.empty());
        List<CampusDto> result = damagedService.getCampusDtosByZoneId(999);
        assertTrue(result.isEmpty());
    }

    @Test
    void testSaveOrUpdateApplicationStatus_New() {
        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.empty());
        when(appStatusRepository.findByApp_no(1001)).thenReturn(Optional.empty());
        when(statusRepository.findById(1)).thenReturn(Optional.of(statusEntity));
        when(campusRepository.findById(101)).thenReturn(Optional.of(campus));
        when(employeeRepository.findById(201)).thenReturn(Optional.of(proEmployee));
        when(zoneRepository.findById(1)).thenReturn(Optional.of(zone));
        when(employeeRepository.findById(301)).thenReturn(Optional.of(dgmEmployee));
        
        when(appStatusRepository.save(any(AppStatus.class))).thenAnswer(i -> {
            AppStatus as = i.getArgument(0);
            as.setStatus(statusEntity);
            as.setCampus(campus);
            as.setEmployee(proEmployee);
            as.setZone(zone);
            as.setEmployee2(dgmEmployee);
            return as;
        });
        when(applicationStatusRepository.findById(anyInt())).thenReturn(Optional.of(applicationStatus));

        AppStatusResponseDTO result = damagedService.saveOrUpdateApplicationStatus(damagedDto);
        assertNotNull(result);
        assertEquals(1001, result.getAppNo());
        assertEquals("DAMAGED", result.getStatus());
        verify(appStatusRepository).save(any(AppStatus.class));
    }

    @Test
    void testSaveOrUpdateApplicationStatus_ExistingUpdate() {
        AppStatus existing = new AppStatus();
        existing.setApp_no(1001);
        Status currentStatus = new Status();
        currentStatus.setStatus_id(1); // PRO stage
        existing.setStatus(currentStatus);
        existing.setCampus(campus);
        existing.setEmployee(proEmployee);
        existing.setZone(zone);
        existing.setEmployee2(dgmEmployee);

        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.empty());
        when(appStatusRepository.findByApp_no(1001)).thenReturn(Optional.of(existing));
        when(statusRepository.findById(1)).thenReturn(Optional.of(statusEntity));
        when(campusRepository.findById(101)).thenReturn(Optional.of(campus));
        when(employeeRepository.findById(201)).thenReturn(Optional.of(proEmployee));
        when(zoneRepository.findById(1)).thenReturn(Optional.of(zone));
        when(employeeRepository.findById(301)).thenReturn(Optional.of(dgmEmployee));
        
        when(appStatusRepository.save(any(AppStatus.class))).thenReturn(existing);
        when(applicationStatusRepository.findById(anyInt())).thenReturn(Optional.of(applicationStatus));

        AppStatusResponseDTO result = damagedService.saveOrUpdateApplicationStatus(damagedDto);
        assertNotNull(result);
        verify(appStatusRepository).save(existing);
    }

    @Test
    void testSaveOrUpdateApplicationStatus_AlreadyUsed() {
        StudentAcademicDetails student = new StudentAcademicDetails();
        Status s = new Status();
        s.setStatus_type("CONFIRMED");
        student.setStatus(s);
        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));

        assertThrows(ApplicationAlreadyExistsException.class, () -> damagedService.saveOrUpdateApplicationStatus(damagedDto));
    }

    @Test
    void testSaveOrUpdateApplicationStatus_NotWithPro() {
        AppStatus existing = new AppStatus();
        Status currentStatus = new Status();
        currentStatus.setStatus_id(4); // Not PRO stage (1 or 2)
        currentStatus.setStatus_type("SOLD");
        existing.setStatus(currentStatus);

        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.empty());
        when(appStatusRepository.findByApp_no(1001)).thenReturn(Optional.of(existing));

        assertThrows(IllegalStateException.class, () -> damagedService.saveOrUpdateApplicationStatus(damagedDto));
    }

    @Test
    void testGetDgmNamesByZoneId() {
        Dgm dgm = new Dgm();
        dgm.setEmployee(dgmEmployee);
        when(dgmRepository.findByZoneId(1)).thenReturn(Arrays.asList(dgm));

        List<EmployeeDto> result = damagedService.getDgmNamesByZoneId(1);
        assertEquals(1, result.size());
        assertEquals("Jane Smith", result.get(0).getName());
    }

    @Test
    void testGetEmployeeNamesByCampusId() {
        CampusProView view = new CampusProView();
        view.setCmps_emp_id(201);
        when(campusProViewRepository.findByCampusId(101)).thenReturn(Arrays.asList(view));
        when(employeeRepository.findById(201)).thenReturn(Optional.of(proEmployee));

        List<EmployeeDto> result = damagedService.getEmployeeNamesByCampusId(101);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
    }

    @Test
    void testGetAppStatusByCampusAndNumber() {
        AppStatusTrackView view = new AppStatusTrackView();
        when(appStatusTrackViewRepository.findByNumAndCmps_name(1001, "Test Campus")).thenReturn(Optional.of(view));

        AppStatusTrackView result = damagedService.getAppStatusByCampusAndNumber(1001, "Test Campus");
        assertNotNull(result);
    }

    @Test
    void testGetAppStatusByCampusAndNumber_NotFound() {
        when(appStatusTrackViewRepository.findByNumAndCmps_name(anyInt(), anyString())).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> damagedService.getAppStatusByCampusAndNumber(999, "None"));
    }

    @Test
    void testSaveOrUpdateApplicationStatus_NullDto() {
        assertThrows(IllegalArgumentException.class, () -> damagedService.saveOrUpdateApplicationStatus(null));
    }

    @Test
    void testGetAppStatusDetails_WithNulls() {
        AppStatus as = new AppStatus();
        as.setEmployee(null);
        as.setZone(null);
        as.setEmployee2(null);
        as.setCampus(null);
        as.setStatus(null);
        as.setReason("Empty Reason");

        when(appStatusRepository.findByApplicationNumber(1001)).thenReturn(Optional.of(as));

        Optional<AppStatusDetailsDTO> result = damagedService.getAppStatusDetails(1001);
        assertTrue(result.isPresent());
        assertNull(result.get().getProName());
        assertNull(result.get().getZoneName());
        assertNull(result.get().getDgmEmpName());
        assertNull(result.get().getCampusName());
        assertNull(result.get().getStatus());
        assertEquals("Empty Reason", result.get().getReason());
    }

    @Test
    void testGetDgmNamesByZoneId_NullEmployee() {
        Dgm dgm = new Dgm();
        dgm.setEmployee(null);
        when(dgmRepository.findByZoneId(1)).thenReturn(Arrays.asList(dgm));

        List<EmployeeDto> result = damagedService.getDgmNamesByZoneId(1);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetEmployeeNamesByCampusId_NotFound() {
        CampusProView view = new CampusProView();
        view.setCmps_emp_id(999);
        when(campusProViewRepository.findByCampusId(101)).thenReturn(Arrays.asList(view));
        when(employeeRepository.findById(999)).thenReturn(Optional.empty());

        List<EmployeeDto> result = damagedService.getEmployeeNamesByCampusId(101);
        assertTrue(result.isEmpty());
    }

    @Test
    void testSaveOrUpdateApplicationStatus_NullCreatedByUpdatedBy() {
        damagedDto.setCreatedBy(null);
        damagedDto.setUpdatedBy(null);
        
        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.empty());
        when(appStatusRepository.findByApp_no(1001)).thenReturn(Optional.empty());
        when(statusRepository.findById(1)).thenReturn(Optional.of(statusEntity));
        when(campusRepository.findById(101)).thenReturn(Optional.of(campus));
        when(employeeRepository.findById(201)).thenReturn(Optional.of(proEmployee));
        when(zoneRepository.findById(1)).thenReturn(Optional.of(zone));
        when(employeeRepository.findById(301)).thenReturn(Optional.of(dgmEmployee));
        when(applicationStatusRepository.findById(anyInt())).thenReturn(Optional.of(applicationStatus));
        
        when(appStatusRepository.save(any())).thenAnswer(i -> {
            AppStatus as = i.getArgument(0);
            as.setStatus(statusEntity);
            as.setCampus(campus);
            as.setEmployee(proEmployee);
            as.setZone(zone);
            as.setEmployee2(dgmEmployee);
            return as;
        });

        AppStatusResponseDTO result = damagedService.saveOrUpdateApplicationStatus(damagedDto);
        assertNotNull(result);
    }
    
    @Test
    void testSaveOrUpdateApplicationStatus_ExistingUpdate_NullUpdatedBy() {
        AppStatus existing = new AppStatus();
        existing.setApp_no(1001);
        existing.setStatus(statusEntity);
        existing.setCampus(campus);
        existing.setEmployee(proEmployee);
        existing.setZone(zone);
        existing.setEmployee2(dgmEmployee);

        damagedDto.setUpdatedBy(null);

        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.empty());
        when(appStatusRepository.findByApp_no(1001)).thenReturn(Optional.of(existing));
        when(statusRepository.findById(1)).thenReturn(Optional.of(statusEntity));
        when(campusRepository.findById(101)).thenReturn(Optional.of(campus));
        when(employeeRepository.findById(201)).thenReturn(Optional.of(proEmployee));
        when(zoneRepository.findById(1)).thenReturn(Optional.of(zone));
        when(employeeRepository.findById(301)).thenReturn(Optional.of(dgmEmployee));
        when(applicationStatusRepository.findById(anyInt())).thenReturn(Optional.of(applicationStatus));
        when(appStatusRepository.save(any())).thenReturn(existing);

        AppStatusResponseDTO result = damagedService.saveOrUpdateApplicationStatus(damagedDto);
        assertNotNull(result);
    }

    @Test
    void testSaveOrUpdateApplicationStatus_AvailableStatus() {
        damagedDto.setStatusId(3); // AVAILABLE path
        
        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.empty());
        when(appStatusRepository.findByApp_no(1001)).thenReturn(Optional.empty());
        when(statusRepository.findById(3)).thenReturn(Optional.of(statusEntity));
        when(campusRepository.findById(101)).thenReturn(Optional.of(campus));
        when(employeeRepository.findById(201)).thenReturn(Optional.of(proEmployee));
        when(zoneRepository.findById(1)).thenReturn(Optional.of(zone));
        when(employeeRepository.findById(301)).thenReturn(Optional.of(dgmEmployee));
        when(applicationStatusRepository.findById(anyInt())).thenReturn(Optional.of(applicationStatus));
        
        when(appStatusRepository.save(any())).thenAnswer(i -> {
            AppStatus as = i.getArgument(0);
            as.setStatus(statusEntity);
            as.setCampus(campus);
            as.setEmployee(proEmployee);
            as.setZone(zone);
            as.setEmployee2(dgmEmployee);
            return as;
        });

        AppStatusResponseDTO result = damagedService.saveOrUpdateApplicationStatus(damagedDto);
        assertNotNull(result);
    }

    @Test
    void testSaveOrUpdateApplicationStatus_ExistingUpdate_StatusId2() {
        AppStatus existing = new AppStatus();
        existing.setApp_no(1001);
        Status currentStatus = new Status();
        currentStatus.setStatus_id(2); // Also allowed path
        existing.setStatus(currentStatus);
        existing.setCampus(campus);
        existing.setEmployee(proEmployee);
        existing.setZone(zone);
        existing.setEmployee2(dgmEmployee);

        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.empty());
        when(appStatusRepository.findByApp_no(1001)).thenReturn(Optional.of(existing));
        when(statusRepository.findById(1)).thenReturn(Optional.of(statusEntity));
        when(campusRepository.findById(101)).thenReturn(Optional.of(campus));
        when(employeeRepository.findById(201)).thenReturn(Optional.of(proEmployee));
        when(zoneRepository.findById(1)).thenReturn(Optional.of(zone));
        when(employeeRepository.findById(301)).thenReturn(Optional.of(dgmEmployee));
        when(applicationStatusRepository.findById(anyInt())).thenReturn(Optional.of(applicationStatus));
        when(appStatusRepository.save(any())).thenReturn(existing);

        AppStatusResponseDTO result = damagedService.saveOrUpdateApplicationStatus(damagedDto);
        assertNotNull(result);
    }

    @Test
    void testSaveOrUpdateApplicationStatus_ConvertToDTO_NullStatus() {
        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.empty());
        when(appStatusRepository.findByApp_no(1001)).thenReturn(Optional.empty());
        when(statusRepository.findById(1)).thenReturn(Optional.of(statusEntity));
        when(campusRepository.findById(101)).thenReturn(Optional.of(campus));
        when(employeeRepository.findById(201)).thenReturn(Optional.of(proEmployee));
        when(zoneRepository.findById(1)).thenReturn(Optional.of(zone));
        when(employeeRepository.findById(301)).thenReturn(Optional.of(dgmEmployee));
        
        // This triggers the 'status == null' branch in convertToDTO
        when(applicationStatusRepository.findById(anyInt())).thenReturn(Optional.empty());
        
        when(appStatusRepository.save(any())).thenAnswer(i -> {
            AppStatus as = i.getArgument(0);
            as.setStatus(statusEntity);
            as.setCampus(campus);
            as.setEmployee(proEmployee);
            as.setZone(zone);
            as.setEmployee2(dgmEmployee);
            return as;
        });

        AppStatusResponseDTO result = damagedService.saveOrUpdateApplicationStatus(damagedDto);
        assertNotNull(result);
        assertNull(result.getStatus());
    }

    @Test
    void testSaveOrUpdateApplicationStatus_StatusNotFound() {
        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.empty());
        when(appStatusRepository.findByApp_no(1001)).thenReturn(Optional.empty());
        when(statusRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> damagedService.saveOrUpdateApplicationStatus(damagedDto));
    }

    @Test
    void testSaveOrUpdateApplicationStatus_CampusNotFound() {
        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.empty());
        when(appStatusRepository.findByApp_no(1001)).thenReturn(Optional.empty());
        when(statusRepository.findById(1)).thenReturn(Optional.of(statusEntity));
        when(campusRepository.findById(101)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> damagedService.saveOrUpdateApplicationStatus(damagedDto));
    }

    @Test
    void testSaveOrUpdateApplicationStatus_ProEmployeeNotFound() {
        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.empty());
        when(appStatusRepository.findByApp_no(1001)).thenReturn(Optional.empty());
        when(statusRepository.findById(1)).thenReturn(Optional.of(statusEntity));
        when(campusRepository.findById(101)).thenReturn(Optional.of(campus));
        when(employeeRepository.findById(201)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> damagedService.saveOrUpdateApplicationStatus(damagedDto));
    }

    @Test
    void testSaveOrUpdateApplicationStatus_ZoneNotFound() {
        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.empty());
        when(appStatusRepository.findByApp_no(1001)).thenReturn(Optional.empty());
        when(statusRepository.findById(1)).thenReturn(Optional.of(statusEntity));
        when(campusRepository.findById(101)).thenReturn(Optional.of(campus));
        when(employeeRepository.findById(201)).thenReturn(Optional.of(proEmployee));
        when(zoneRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> damagedService.saveOrUpdateApplicationStatus(damagedDto));
    }

    @Test
    void testSaveOrUpdateApplicationStatus_DgmEmployeeNotFound() {
        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.empty());
        when(appStatusRepository.findByApp_no(1001)).thenReturn(Optional.empty());
        when(statusRepository.findById(1)).thenReturn(Optional.of(statusEntity));
        when(campusRepository.findById(101)).thenReturn(Optional.of(campus));
        when(employeeRepository.findById(201)).thenReturn(Optional.of(proEmployee));
        when(zoneRepository.findById(1)).thenReturn(Optional.of(zone));
        when(employeeRepository.findById(301)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> damagedService.saveOrUpdateApplicationStatus(damagedDto));
    }

    @Test
    void testSaveOrUpdateApplicationStatus_Existing_Status_3() {
        // Test branch: if existing status is NOT 1 or 2
        AppStatus existing = new AppStatus();
        Status s = new Status();
        s.setStatus_id(3); // Not 1 or 2
        s.setStatus_type("AVLB");
        existing.setStatus(s);

        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.empty());
        when(appStatusRepository.findByApp_no(1001)).thenReturn(Optional.of(existing));

        assertThrows(IllegalStateException.class, () -> damagedService.saveOrUpdateApplicationStatus(damagedDto));
    }

    @Test
    void testSaveOrUpdateApplicationStatus_New_NoCreatedBy() {
        damagedDto.setCreatedBy(null);
        when(studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.empty());
        when(appStatusRepository.findByApp_no(1001)).thenReturn(Optional.empty());
        when(statusRepository.findById(1)).thenReturn(Optional.of(statusEntity));
        when(campusRepository.findById(101)).thenReturn(Optional.of(campus));
        when(employeeRepository.findById(201)).thenReturn(Optional.of(proEmployee));
        when(zoneRepository.findById(1)).thenReturn(Optional.of(zone));
        when(employeeRepository.findById(301)).thenReturn(Optional.of(dgmEmployee));
        when(applicationStatusRepository.findById(anyInt())).thenReturn(Optional.of(applicationStatus));
        when(appStatusRepository.save(any())).thenAnswer(i -> {
            AppStatus as = i.getArgument(0);
            as.setStatus(statusEntity);
            as.setCampus(campus);
            as.setEmployee(proEmployee);
            as.setZone(zone);
            as.setEmployee2(dgmEmployee);
            return as;
        });

        AppStatusResponseDTO result = damagedService.saveOrUpdateApplicationStatus(damagedDto);
        assertNotNull(result);
    }
}
