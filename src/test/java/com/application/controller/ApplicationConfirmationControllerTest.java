package com.application.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.application.dto.ApiResponse;
import com.application.dto.BatchDTO;
import com.application.dto.CampusDropdownDTO;
import com.application.dto.OccupationSectorDropdownDTO;
import com.application.dto.OrientationBatchDetailsDTO;
import com.application.dto.OrientationDropdownDTO;
import com.application.dto.OrientationFeeDTO;
import com.application.dto.StudentConfirmationDTO;
import com.application.entity.BloodGroup;
import com.application.entity.ConcessionReason;
import com.application.entity.District;
import com.application.entity.FoodType;
import com.application.entity.Gender;
import com.application.entity.State;
import com.application.entity.StudentAcademicDetails;
import com.application.entity.StudentClass;
import com.application.entity.StudentRelation;
import com.application.entity.StudentType;
import com.application.service.ApplicationNewConfirmationService;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class ApplicationConfirmationControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ApplicationNewConfirmationService confirmationService;

    @InjectMocks
    private ApplicationConfirmationController controller;

    private ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void testGetStudentRelations_Success() throws Exception {
        StudentRelation relation = new StudentRelation();
        relation.setRelationType("Father");
        when(confirmationService.getActiveStudentRelations()).thenReturn(Arrays.asList(relation));

        mockMvc.perform(get("/api/application-confirmation/dropdown/relation/type"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].relationType").value("Father"));
    }

    @Test
    void testGetStudentRelations_Exception() throws Exception {
        when(confirmationService.getActiveStudentRelations()).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/dropdown/relation/type"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetClasses_Success() throws Exception {
        StudentClass sClass = new StudentClass();
        sClass.setClassName("Class X");
        when(confirmationService.getActiveClasses()).thenReturn(Arrays.asList(sClass));

        mockMvc.perform(get("/api/application-confirmation/dropdown/classes"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetClasses_Exception() throws Exception {
        when(confirmationService.getActiveClasses()).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/dropdown/classes"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetGenders_Success() throws Exception {
        Gender gender = new Gender();
        gender.setGenderName("Male");
        when(confirmationService.getActiveGenders()).thenReturn(Arrays.asList(gender));

        mockMvc.perform(get("/api/application-confirmation/dropdown/genders"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetGenders_Exception() throws Exception {
        when(confirmationService.getActiveGenders()).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/dropdown/genders"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetOrientationBatches_Success() throws Exception {
        BatchDTO batch = new BatchDTO();
        when(confirmationService.getBatchesByOrientation(anyInt())).thenReturn(Arrays.asList(batch));

        mockMvc.perform(get("/api/application-confirmation/dropdown/batches").param("orientationId", "1"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetOrientationBatches_MissingParam() throws Exception {
        // Call method directly to hit the null check branch (line 88)
        ResponseEntity<ApiResponse<List<BatchDTO>>> response = controller.getOrientationBatches(null);
        assertEquals(400, response.getStatusCode().value());
        assertEquals("orientationId parameter is required.", response.getBody().getMessage());
    }

    @Test
    void testGetOrientationBatches_Exception() throws Exception {
        when(confirmationService.getBatchesByOrientation(anyInt())).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/dropdown/batches").param("orientationId", "1"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetStates_Success() throws Exception {
        State state = new State();
        when(confirmationService.getActiveStates()).thenReturn(Arrays.asList(state));

        mockMvc.perform(get("/api/application-confirmation/dropdown/states"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetStates_Exception() throws Exception {
        when(confirmationService.getActiveStates()).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/dropdown/states"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetDistricts_Success() throws Exception {
        District district = new District();
        when(confirmationService.getActiveDistrictsByState(anyInt())).thenReturn(Arrays.asList(district));

        mockMvc.perform(get("/api/application-confirmation/dropdown/districts").param("stateId", "1"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetDistricts_MissingParam() throws Exception {
        // Call method directly to hit the null check branch (line 119)
        ResponseEntity<ApiResponse<List<District>>> response = controller.getDistricts(null);
        assertEquals(400, response.getStatusCode().value());
        assertEquals("stateId parameter is required.", response.getBody().getMessage());
    }

    @Test
    void testGetDistricts_Exception() throws Exception {
        when(confirmationService.getActiveDistrictsByState(anyInt())).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/dropdown/districts").param("stateId", "1"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetStudyTypes_Success() throws Exception {
        StudentType studyType = new StudentType();
        when(confirmationService.getActiveStudyTypes()).thenReturn(Arrays.asList(studyType));

        mockMvc.perform(get("/api/application-confirmation/dropdown/studytypes"))
                .andExpect(status().isOk());
    }
    
    @Test
    void testGetStudyTypes_Exception() throws Exception {
        when(confirmationService.getActiveStudyTypes()).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/dropdown/studytypes"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetFoodTypes_Success() throws Exception {
        FoodType foodType = new FoodType();
        when(confirmationService.getFoodTypes()).thenReturn(Arrays.asList(foodType));

        mockMvc.perform(get("/api/application-confirmation/dropdown/foodtypes"))
                .andExpect(status().isOk());
    }
    
    @Test
    void testGetFoodTypes_Exception() throws Exception {
        when(confirmationService.getFoodTypes()).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/dropdown/foodtypes"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetBloodGroupTypes_Success() throws Exception {
        BloodGroup bloodGroup = new BloodGroup();
        when(confirmationService.getBloodGroupTypes()).thenReturn(Arrays.asList(bloodGroup));

        mockMvc.perform(get("/api/application-confirmation/dropdown/bloodGrouptypes"))
                .andExpect(status().isOk());
    }
    
    @Test
    void testGetBloodGroupTypes_Exception() throws Exception {
        when(confirmationService.getBloodGroupTypes()).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/dropdown/bloodGrouptypes"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetConcessionReasonTypes_Success() throws Exception {
        ConcessionReason reason = new ConcessionReason();
        when(confirmationService.getConcessionReasonTypes()).thenReturn(Arrays.asList(reason));

        mockMvc.perform(get("/api/application-confirmation/dropdown/concessionReasontypes"))
                .andExpect(status().isOk());
    }
    
    @Test
    void testGetConcessionReasonTypes_Exception() throws Exception {
        when(confirmationService.getConcessionReasonTypes()).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/dropdown/concessionReasontypes"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetOrientationBatchComboDetails_Success() throws Exception {
        OrientationBatchDetailsDTO dto = new OrientationBatchDetailsDTO();
        when(confirmationService.getDetailsByOrientationAndBatch(anyInt(), anyInt())).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/api/application-confirmation/orientation/batch/combo/details")
                .param("orientationId", "1")
                .param("batchId", "1"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetOrientationBatchComboDetails_NotFound() throws Exception {
        when(confirmationService.getDetailsByOrientationAndBatch(anyInt(), anyInt())).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/application-confirmation/orientation/batch/combo/details")
                .param("orientationId", "1")
                .param("batchId", "1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetOrientationBatchComboDetails_MissingParam() throws Exception {
        // Test orientationId null
        ResponseEntity<ApiResponse<OrientationBatchDetailsDTO>> response1 = controller.getOrientationBatchComboDetails(null, 1);
        assertEquals(400, response1.getStatusCode().value());

        // Test batchId null 
        ResponseEntity<ApiResponse<OrientationBatchDetailsDTO>> response2 = controller.getOrientationBatchComboDetails(1, null);
        assertEquals(400, response2.getStatusCode().value());
    }
    
    @Test
    void testGetOrientationBatchComboDetails_Exception() throws Exception {
        when(confirmationService.getDetailsByOrientationAndBatch(anyInt(), anyInt())).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/orientation/batch/combo/details")
                .param("orientationId", "1")
                .param("batchId", "1"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetOccupations_Success() throws Exception {
        OccupationSectorDropdownDTO dto = new OccupationSectorDropdownDTO(1, "Job");
        when(confirmationService.getUniqueOccupations()).thenReturn(Arrays.asList(dto));

        mockMvc.perform(get("/api/application-confirmation/dropdown/occupations"))
                .andExpect(status().isOk());
    }
    
    @Test
    void testGetOccupations_Exception() throws Exception {
        when(confirmationService.getUniqueOccupations()).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/dropdown/occupations"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetSectors_Success() throws Exception {
        OccupationSectorDropdownDTO dto = new OccupationSectorDropdownDTO(1, "Sector");
        when(confirmationService.getUniqueSectors()).thenReturn(Arrays.asList(dto));

        mockMvc.perform(get("/api/application-confirmation/dropdown/sectors"))
                .andExpect(status().isOk());
    }
    
    @Test
    void testGetSectors_Exception() throws Exception {
        when(confirmationService.getUniqueSectors()).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/dropdown/sectors"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetOrientations_Success() throws Exception {
        OrientationDropdownDTO dto = new OrientationDropdownDTO();
        when(confirmationService.getOrientationsByCampusAndClass(anyInt(), anyInt())).thenReturn(Arrays.asList(dto));

        mockMvc.perform(get("/api/application-confirmation/dropdown/orientations")
                .param("campusId", "1")
                .param("classId", "1"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetOrientations_MissingParam() throws Exception {
        // Test campusId null
        ResponseEntity<ApiResponse<List<OrientationDropdownDTO>>> response1 = controller.getOrientations(null, 1);
        assertEquals(400, response1.getStatusCode().value());

        // Test classId null
        ResponseEntity<ApiResponse<List<OrientationDropdownDTO>>> response2 = controller.getOrientations(1, null);
        assertEquals(400, response2.getStatusCode().value());
    }

    @Test
    void testGetOrientations_Exception() throws Exception {
        when(confirmationService.getOrientationsByCampusAndClass(anyInt(), anyInt())).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/dropdown/orientations")
                .param("campusId", "1")
                .param("classId", "1"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetCampusesByType_Success() throws Exception {
        CampusDropdownDTO dto = new CampusDropdownDTO(1, "Campus");
        when(confirmationService.getCampusesByBusinessType(anyString())).thenReturn(Arrays.asList(dto));

        mockMvc.perform(get("/api/application-confirmation/dropdown/campuses").param("businessType", "Type A"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetCampusesByType_MissingParam() throws Exception {
        // Test null directly
        ResponseEntity<ApiResponse<List<CampusDropdownDTO>>> response = controller.getCampusesByType(null);
        assertEquals(400, response.getStatusCode().value());

        // Test empty
        mockMvc.perform(get("/api/application-confirmation/dropdown/campuses").param("businessType", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("businessType parameter is required."));

        // Test blank
        mockMvc.perform(get("/api/application-confirmation/dropdown/campuses").param("businessType", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("businessType parameter is required."));
    }
    
    @Test
    void testGetCampusesByType_Exception() throws Exception {
        when(confirmationService.getCampusesByBusinessType(anyString())).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/dropdown/campuses").param("businessType", "Type A"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testSaveStudentConfirmation_Success() throws Exception {
        StudentConfirmationDTO dto = new StudentConfirmationDTO();
        when(confirmationService.saveOrUpdateConfirmation(any())).thenReturn(new StudentAcademicDetails());

        mockMvc.perform(post("/api/application-confirmation/confirm-school")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void testSaveStudentConfirmation_EntityNotFoundException() throws Exception {
        StudentConfirmationDTO dto = new StudentConfirmationDTO();
        when(confirmationService.saveOrUpdateConfirmation(any())).thenThrow(new EntityNotFoundException("Not found"));

        mockMvc.perform(post("/api/application-confirmation/confirm-school")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testSaveStudentConfirmation_DataIntegrityViolationException() throws Exception {
        StudentConfirmationDTO dto = new StudentConfirmationDTO();
        when(confirmationService.saveOrUpdateConfirmation(any())).thenThrow(new DataIntegrityViolationException("Violation", new Throwable("Cause")));

        mockMvc.perform(post("/api/application-confirmation/confirm-school")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testSaveStudentConfirmation_Exception() throws Exception {
        StudentConfirmationDTO dto = new StudentConfirmationDTO();
        when(confirmationService.saveOrUpdateConfirmation(any())).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(post("/api/application-confirmation/confirm-school")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetOrientationFee_Success() throws Exception {
        OrientationFeeDTO dto = new OrientationFeeDTO(100.0f);
        when(confirmationService.getOrientationFeeById(anyInt())).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/api/application-confirmation/orientation-fee").param("orientationId", "1"))
                .andExpect(status().isOk());
    }
    
    @Test
    void testGetOrientationFee_NotFound() throws Exception {
        when(confirmationService.getOrientationFeeById(anyInt())).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/application-confirmation/orientation-fee").param("orientationId", "1"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetOrientationFee_MissingParam() throws Exception {
        ResponseEntity<ApiResponse<OrientationFeeDTO>> response = controller.getOrientationFee(null);
        assertEquals(400, response.getStatusCode().value());
        assertEquals("orientationId parameter is required.", response.getBody().getMessage());
    }
    
    @Test
    void testGetOrientationFee_Exception() throws Exception {
        when(confirmationService.getOrientationFeeById(anyInt())).thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/application-confirmation/orientation-fee").param("orientationId", "1"))
                .andExpect(status().isInternalServerError());
    }
}
