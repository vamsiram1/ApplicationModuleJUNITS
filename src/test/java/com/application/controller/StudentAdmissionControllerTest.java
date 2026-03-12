package com.application.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.application.dto.*;
import com.application.entity.StudyType;
import com.application.service.StudentAdmissionService;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
public class StudentAdmissionControllerTest {

    @Mock
    private StudentAdmissionService studentAdmissionService;

    @InjectMocks
    private StudentAdmissionController controller;

    private GenericDropdownDTO dropdown;

    @BeforeEach
    void setUp() {
        dropdown = new GenericDropdownDTO(1, "Test");
    }

    // ───────────────────────────── createAdmissionForm ──────────────────────
    @Test
    void createAdmissionForm_success() {
        StudentAdmissionDTO dto = new StudentAdmissionDTO();
        ResponseEntity<String> response = controller.createAdmissionForm(dto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        String body = response.getBody();
        assertNotNull(body);
        assertTrue(body != null && body.contains("successfully"));
    }

    @Test
    void createAdmissionForm_exception_returns500() {
        StudentAdmissionDTO dto = new StudentAdmissionDTO();
        doThrow(new RuntimeException("DB error")).when(studentAdmissionService).createAdmissionAndSale(dto);
        ResponseEntity<String> response = controller.createAdmissionForm(dto);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        String body = response.getBody();
        assertNotNull(body);
        assertTrue(body != null && body.contains("DB error"));
    }

    // ───────────────────────────── createAdmission ───────────────────────────
    @Test
    void createAdmission_success() {
        StudentSaleDTO dto = new StudentSaleDTO();
        ResponseEntity<String> response = controller.createAdmission(dto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void createAdmission_exception_returns500() {
        StudentSaleDTO dto = new StudentSaleDTO();
        doThrow(new RuntimeException("error")).when(studentAdmissionService).createAdmission(dto);
        ResponseEntity<String> response = controller.createAdmission(dto);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // ───────────────────────────── getLocationByPinCode ─────────────────────
    @Test
    void getLocationByPinCode() {
        PinCodeLocationDTO expected = new PinCodeLocationDTO(1, "AP", 2, "Dist");
        when(studentAdmissionService.getLocationByPinCode(500001)).thenReturn(expected);
        PinCodeLocationDTO result = controller.getLocationByPinCode(500001);
        assertNotNull(result);
        assertEquals("AP", result.getStateName());
    }

    // ───────────────────────────── getCampusDetails ──────────────────────────
    @Test
    void getCampusDetails() {
        CampusDetailsDTO dto = new CampusDetailsDTO("RESIDENTIAL", 1, "CityName");
        when(studentAdmissionService.getCampusDetails(1)).thenReturn(dto);
        assertNotNull(controller.getCampusDetails(1));
    }

    // ───────────────────────────── dropdown getters ──────────────────────────
    @Test
    void getAdmissionTypes() {
        when(studentAdmissionService.getAllAdmissionTypes()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getAdmissionTypes().size());
    }

    @Test
    void getStudentTypes() {
        when(studentAdmissionService.getAllStudentTypes()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getStudentTypes().size());
    }

    @Test
    void getAllLanguages() {
        when(studentAdmissionService.getAllLanguages()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getAllLanguages().size());
    }

    @Test
    void getGenders() {
        when(studentAdmissionService.getAllGenders()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getGenders().size());
    }

    @Test
    void getCampuses() {
        when(studentAdmissionService.getAllCampuses()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getCampuses().size());
    }

    @Test
    void getOrientationsByCampus() {
        when(studentAdmissionService.getOrientationsByCampus(1)).thenReturn(Collections.emptyList());
        assertNotNull(controller.getOrientationsByCampus(1));
    }

    @Test
    void getStreamsByOrientationId() {
        when(studentAdmissionService.getStreamsByOrientationId(1)).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getStreamsByOrientationId(1).size());
    }

    @Test
    void getSubStreamsByOrientationId() {
        when(studentAdmissionService.getSubStreamsByOrientationId(1, 2)).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getSubStreamsByOrientationId(1, 2).size());
    }

    @Test
    void getProgramsByOrientationId() {
        when(studentAdmissionService.getProgramsByOrientationId(1)).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getProgramsByOrientationId(1).size());
    }

    @Test
    void getSubProgramsByOrientationId() {
        when(studentAdmissionService.getSubProgramsByOrientationId(1, 2)).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getSubProgramsByOrientationId(1, 2).size());
    }

    @Test
    void getExamProgramsByStreamId() {
        when(studentAdmissionService.getExamProgramsByStreamId(1)).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getExamProgramsByStreamId(1).size());
    }

    @Test
    void getDistrictsByState() {
        when(studentAdmissionService.getDistrictsByState(1)).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getDistrictsByState(1).size());
    }

    @Test
    void getMandalsByDistrict() {
        when(studentAdmissionService.getMandalsByDistrict(1)).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getMandalsByDistrict(1).size());
    }

    @Test
    void getCitiesByDistrict() {
        when(studentAdmissionService.getCitiesByDistrict(1)).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getCitiesByDistrict(1).size());
    }

    @Test
    void getAllOrganizations() {
        when(studentAdmissionService.getAllOrganizations()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getAllOrganizations().size());
    }

    @Test
    void getBanksByOrganization() {
        when(studentAdmissionService.getBanksByOrganization(1)).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getBanksByOrganization(1).size());
    }

    @Test
    void getAllStudentClass() {
        when(studentAdmissionService.getAllStudentclass()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getAllStudentClass().size());
    }

    @Test
    void getStudyTypeById_found() {
        StudyType st = new StudyType();
        when(studentAdmissionService.getStudyTypeById(1)).thenReturn(st);
        ResponseEntity<StudyType> resp = controller.getStudyTypeById(1);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
    }

    @Test
    void getStudyTypeById_notFound() {
        when(studentAdmissionService.getStudyTypeById(99)).thenReturn(null);
        ResponseEntity<StudyType> resp = controller.getStudyTypeById(99);
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }

    @Test
    void getSectionsByCmpsOrientationId() {
        when(studentAdmissionService.getSectionsByCmpsOrientationId(5)).thenReturn(List.of(dropdown));
        ResponseEntity<List<GenericDropdownDTO>> resp = controller.getSectionsByCmpsOrientationId(5);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        List<GenericDropdownDTO> body = resp.getBody();
        assertNotNull(body);
        assertEquals(1, body.size());
    }

    @Test
    void getSectionsByOrientationId() {
        when(studentAdmissionService.getSectionsByOrientationId(1, 2)).thenReturn(List.of(dropdown));
        ResponseEntity<List<GenericDropdownDTO>> resp = controller.getSectionsByOrientationId(1, 2);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
    }

    @Test
    void getBranchesByOrganizationAndBank() {
        when(studentAdmissionService.getBranchesByOrganizationAndBank(1, 2)).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getBranchesByOrganizationAndBank(1, 2).size());
    }

    // ───────────────────────────── getBankDetails ───────────────────────────
    @Test
    void getBankDetails_success() {
        BankDetailsDTO dto = new BankDetailsDTO("IFSC0001");
        when(studentAdmissionService.getBankDetails(1, 2, 3)).thenReturn(dto);
        ResponseEntity<BankDetailsDTO> resp = controller.getBankDetails(1, 2, 3);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
    }

    @Test
    void getBankDetails_notFound() {
        when(studentAdmissionService.getBankDetails(1, 2, 3))
                .thenThrow(new EntityNotFoundException("Not found"));
        ResponseEntity<BankDetailsDTO> resp = controller.getBankDetails(1, 2, 3);
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }

    // ───────────────────────────── more dropdowns ───────────────────────────
    @Test
    void getAllQuotas() {
        when(studentAdmissionService.getAllQuotas()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getAllQuotas().size());
    }

    @Test
    void getAllEmployees() {
        when(studentAdmissionService.getAllEmployees()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getAllEmployees().size());
    }

    @Test
    void getAllConcessionReasons() {
        when(studentAdmissionService.getAllConcessionReasons()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getAllConcessionReasons().size());
    }

    @Test
    void getAllBloodGroups() {
        when(studentAdmissionService.getAllBloodGroups()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getAllBloodGroups().size());
    }

    @Test
    void getAllPaymentModes() {
        when(studentAdmissionService.getAllPaymentModes()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getAllPaymentModes().size());
    }

    // ───────────────────────────── getDistinctActiveOrientations ───────────
    @Test
    void getDistinctActiveOrientations_noDistrictId() {
        when(studentAdmissionService.getDistinctActiveOrientationsByClassIdAndCmpsId(1, 2, null))
                .thenReturn(Collections.emptyList());
        assertTrue(controller.getDistinctActiveOrientations(1, 2, null).isEmpty());
    }

    @Test
    void getDistinctActiveOrientations_withDistrictId() {
        when(studentAdmissionService.getDistinctActiveOrientationsByClassIdAndCmpsId(1, 2, 3))
                .thenReturn(Collections.emptyList());
        assertNotNull(controller.getDistinctActiveOrientations(1, 2, 3));
    }

    // ───────────────────────────── getClasses ───────────────────────────────
    @Test
    void getClasses() {
        when(studentAdmissionService.getClassesByCampusId(1)).thenReturn(Collections.emptyList());
        assertNotNull(controller.getClasses(1));
    }

    @Test
    void getAllSchoolTypes() {
        when(studentAdmissionService.getAllSchoolTypes()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getAllSchoolTypes().size());
    }

    @Test
    void getConcessionTypesByNames() {
        List<String> names = List.of("Merit");
        List<ConcessionTypeDTO> result = List.of(new ConcessionTypeDTO());
        when(studentAdmissionService.getConcessionTypesByNames(names)).thenReturn(result);
        ResponseEntity<List<ConcessionTypeDTO>> resp = controller.getConcessionTypesByNames(names);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
    }

    @Test
    void getRelationTypes() {
        when(studentAdmissionService.getAllStudentRelations()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getRelationTypes().size());
    }

    // ───────────────────────────── study types ──────────────────────────────
    @Test
    void getStudyTypes_found() {
        when(studentAdmissionService.getStudyTypesByCampusAndClass(1, 2)).thenReturn(List.of(dropdown));
        ResponseEntity<List<GenericDropdownDTO>> resp = controller.getStudyTypes(1, 2);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
    }

    @Test
    void getStudyTypes_notFound() {
        when(studentAdmissionService.getStudyTypesByCampusAndClass(1, 2)).thenReturn(Collections.emptyList());
        ResponseEntity<List<GenericDropdownDTO>> resp = controller.getStudyTypes(1, 2);
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }

    // ───────────────────────────── orientations by campus/class/studyType ──
    @Test
    void getOrientations_found() {
        when(studentAdmissionService.getOrientationsByCampusClassAndStudyType(1, 2, 3))
                .thenReturn(List.of(dropdown));
        ResponseEntity<List<GenericDropdownDTO>> resp = controller.getOrientations(1, 2, 3);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
    }

    @Test
    void getOrientations_notFound() {
        when(studentAdmissionService.getOrientationsByCampusClassAndStudyType(1, 2, 3))
                .thenReturn(Collections.emptyList());
        ResponseEntity<List<GenericDropdownDTO>> resp = controller.getOrientations(1, 2, 3);
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }

    // ───────────────────────────── religion / caste ─────────────────────────
    @Test
    void getReligions() {
        when(studentAdmissionService.getAllReligions()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getReligions().size());
    }

    @Test
    void getCastes() {
        when(studentAdmissionService.getAllCastes()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getCastes().size());
    }

    // ───────────────────────────── getApplicationDetails ───────────────────
    @Test
    void getApplicationDetails_success() {
        ApplicationDetailsDTO detailsDTO = new ApplicationDetailsDTO();
        when(studentAdmissionService.getApplicationDetailsByAdmissionNo(1001L)).thenReturn(detailsDTO);
        ResponseEntity<ApiResponse<?>> resp = controller.getApplicationDetails(1001L);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
    }

    @Test
    void getApplicationDetails_entityNotFound() {
        when(studentAdmissionService.getApplicationDetailsByAdmissionNo(999L))
                .thenThrow(new EntityNotFoundException("Not found"));
        ResponseEntity<ApiResponse<?>> resp = controller.getApplicationDetails(999L);
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }

    @Test
    void getApplicationDetails_generalException() {
        when(studentAdmissionService.getApplicationDetailsByAdmissionNo(1001L))
                .thenThrow(new RuntimeException("unexpected"));
        ResponseEntity<ApiResponse<?>> resp = controller.getApplicationDetails(1001L);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }

    // ───────────────────────────── updateApplicationDetails ─────────────────
    @Test
    void updateApplicationDetails_success() {
        StudentSaleDTO saleDTO = new StudentSaleDTO();
        when(studentAdmissionService.updateApplicationDetails(any())).thenReturn(saleDTO);
        ResponseEntity<ApiResponse<?>> resp = controller.updateApplicationDetails(1001L, saleDTO);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
    }

    @Test
    void updateApplicationDetails_entityNotFound() {
        StudentSaleDTO saleDTO = new StudentSaleDTO();
        when(studentAdmissionService.updateApplicationDetails(any()))
                .thenThrow(new EntityNotFoundException("Not found"));
        ResponseEntity<ApiResponse<?>> resp = controller.updateApplicationDetails(1001L, saleDTO);
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }

    @Test
    void updateApplicationDetails_generalException() {
        StudentSaleDTO saleDTO = new StudentSaleDTO();
        when(studentAdmissionService.updateApplicationDetails(any()))
                .thenThrow(new RuntimeException("error"));
        ResponseEntity<ApiResponse<?>> resp = controller.updateApplicationDetails(1001L, saleDTO);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }

    // ───────────────────────────── getDetailsWithFee ────────────────────────
    @Test
    void getDetailsWithFee_success() {
        CampusAndZoneDTO dto = new CampusAndZoneDTO();
        when(studentAdmissionService.getApplicationDetailsWithFee(1001L)).thenReturn(dto);
        ResponseEntity<ApiResponse<CampusAndZoneDTO>> resp = controller.getDetailsWithFee(1001L);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
    }

    @Test
    void getDetailsWithFee_entityNotFound() {
        when(studentAdmissionService.getApplicationDetailsWithFee(1001L))
                .thenThrow(new EntityNotFoundException("not found"));
        ResponseEntity<ApiResponse<CampusAndZoneDTO>> resp = controller.getDetailsWithFee(1001L);
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }

    @Test
    void getDetailsWithFee_generalException() {
        when(studentAdmissionService.getApplicationDetailsWithFee(1001L))
                .thenThrow(new RuntimeException("error"));
        ResponseEntity<ApiResponse<CampusAndZoneDTO>> resp = controller.getDetailsWithFee(1001L);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }

    // ───────────────────────────── getCampuses by city ──────────────────────
    @Test
    void getCampusesByCity_returnsList() {
        when(studentAdmissionService.getCampusesByCityId(5)).thenReturn(List.of(dropdown));
        ResponseEntity<List<GenericDropdownDTO>> resp = controller.getCampuses(5);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        List<GenericDropdownDTO> body = resp.getBody();
        assertNotNull(body);
        assertEquals(1, body.size());
    }

    @Test
    void getCampusesByCity_empty() {
        when(studentAdmissionService.getCampusesByCityId(5)).thenReturn(Collections.emptyList());
        ResponseEntity<List<GenericDropdownDTO>> resp = controller.getCampuses(5);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        List<GenericDropdownDTO> body = resp.getBody();
        assertNotNull(body);
        assertTrue(body.isEmpty());
    }

    // ───────────────────────────── getCampusType ────────────────────────────
    @Test
    void getCampusType_returnsValue() {
        when(studentAdmissionService.getCampusType(1, 2)).thenReturn("RESIDENTIAL");
        ResponseEntity<String> resp = controller.getCampusType(1, 2);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertNotNull(resp.getBody());
        assertEquals("RESIDENTIAL", resp.getBody());
    }

    @Test
    void getCampusType_returnsEmptyWhenNull() {
        when(studentAdmissionService.getCampusType(1, 2)).thenReturn(null);
        ResponseEntity<String> resp = controller.getCampusType(1, 2);
        assertNotNull(resp.getBody());
        assertEquals("", resp.getBody());
    }

    // ───────────────────────────── getDetails (FeeAndDates) ─────────────────
    @Test
    void getOrientationFeeDetails_returnsOk() {
        OrientationFeeAndDatesDTO dto = new OrientationFeeAndDatesDTO();
        when(studentAdmissionService.getFeeAndDates(1, null, null, null)).thenReturn(dto);
        ResponseEntity<OrientationFeeAndDatesDTO> resp = controller.getDetails(1, null, null, null);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
    }

    // ───────────────────────────── getCategoryData ──────────────────────────
    @Test
    void getCategoryData() {
        when(studentAdmissionService.getByCategoryAndDistrict(1, "school")).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getCategoryData(1, "school").size());
    }

    // ───────────────────────────── getSchools ───────────────────────────────
    @Test
    void getSchools() {
        when(studentAdmissionService.getSchoolsByNewDistrict(1, "Residential")).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getSchools(1, "Residential").size());
    }

    // ───────────────────────────── getColleges ──────────────────────────────
    @Test
    void getColleges() {
        when(studentAdmissionService.getColleges(1, 2)).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getColleges(1, 2).size());
    }

    // ───────────────────────────── getClgeTypes ─────────────────────────────
    @Test
    void getClgeTypes() {
        when(studentAdmissionService.getCollegeTypes()).thenReturn(List.of(dropdown));
        assertEquals(1, controller.getClgeTypes().size());
    }

    // ───────────────────────────── getBatchesByOrientationId ────────────────
    @Test
    void getBatchesByOrientationId() {
        BatchDTO b = new BatchDTO(1, "Batch A", null);
        when(studentAdmissionService.getBatchesByOrientationId(1, 2)).thenReturn(List.of(b));
        ResponseEntity<List<BatchDTO>> resp = controller.getBatchesByOrientationId(1, 2);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        List<BatchDTO> body = resp.getBody();
        assertNotNull(body);
        assertEquals(1, body.size());
    }
}
