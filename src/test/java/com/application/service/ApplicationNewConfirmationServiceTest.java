package com.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.application.dto.BatchDTO;
import com.application.dto.CampusDropdownDTO;
import com.application.dto.ConcessionConfirmationDTO;
import com.application.dto.LanguageDTO;
import com.application.dto.OccupationSectorDropdownDTO;
import com.application.dto.OrientationBatchDetailsDTO;
import com.application.dto.OrientationDropdownDTO;
import com.application.dto.OrientationFeeDTO;
import com.application.dto.ParentDetailsDTO;
import com.application.dto.PaymentDetailsDTO;
import com.application.dto.SiblingDTO;
import com.application.dto.StudentConfirmationDTO;
import com.application.entity.AcademicYear;
import com.application.entity.BloodGroup;
import com.application.entity.CampusSchoolType;
import com.application.entity.Caste;
import com.application.entity.City;
import com.application.entity.CmpsOrientationBatchFeeView;
import com.application.entity.ConcessionReason;
import com.application.entity.ConcessionType;
import com.application.entity.District;
import com.application.entity.FoodType;
import com.application.entity.Gender;
import com.application.entity.OrgBank;
import com.application.entity.OrgBankBranch;
import com.application.entity.Orientation;
import com.application.entity.OrientationBatch;
import com.application.entity.ParentDetails;
import com.application.entity.ParentOccupationView;
import com.application.entity.ParentOccupationViewId;
import com.application.entity.PaymentDetails;
import com.application.entity.PaymentMode;
import com.application.entity.Religion;
import com.application.entity.Sector;
import com.application.entity.Sibling;
import com.application.entity.State;
import com.application.entity.Status;
import com.application.entity.StudentAcademicDetails;
import com.application.entity.StudentApplicationTransaction;
import com.application.entity.StudentClass;
import com.application.entity.StudentConcessionType;
import com.application.entity.StudentOrientationDetails;
import com.application.entity.StudentPersonalDetails;
import com.application.entity.StudentRelation;
import com.application.entity.StudentType;
import com.application.repository.AcademicYearRepository;
import com.application.repository.BloodGroupRepository;
import com.application.repository.CampusRepository;
import com.application.repository.CampusSchoolTypeRepository;
import com.application.repository.CasteRepository;
import com.application.repository.CityRepository;
import com.application.repository.CmpsOrientationBatchFeeViewRepository;
import com.application.repository.ConcessionReasonRepository;
import com.application.repository.ConcessionTypeRepository;
import com.application.repository.DistrictRepository;
import com.application.repository.FoodTypeRepository;
import com.application.repository.GenderRepository;
import com.application.repository.OrgBankBranchRepository;
import com.application.repository.OrgBankRepository;
import com.application.repository.OrientationBatchRepository;
import com.application.repository.OrientationRepository;
import com.application.repository.ParentDetailsRepository;
import com.application.repository.ParentOccupationViewRepository;
import com.application.repository.PaymentDetailsRepository;
import com.application.repository.PaymentModeRepository;
import com.application.repository.ReligionRepository;
import com.application.repository.SectorRepository;
import com.application.repository.SiblingRepository;
import com.application.repository.StateRepository;
import com.application.repository.StatusRepository;
import com.application.repository.StudentAcademicDetailsRepository;
import com.application.repository.StudentApplicationTransactionRepository;
import com.application.repository.StudentClassRepository;
import com.application.repository.StudentConcessionTypeRepository;
import com.application.repository.StudentOrientationDetailsRepository;
import com.application.repository.StudentPersonalDetailsRepository;
import com.application.repository.StudentRelationRepository;
import com.application.repository.StudentTypeRepository;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class ApplicationNewConfirmationServiceTest {

    @InjectMocks
    private ApplicationNewConfirmationService service;

    @Mock private StudentAcademicDetailsRepository academicRepo;
    @Mock private StudentPersonalDetailsRepository personalRepo;
    @Mock private StudentOrientationDetailsRepository orientationRepo;
    @Mock private ParentDetailsRepository parentRepo;
    @Mock private SiblingRepository siblingRepo;
    @Mock private StudentConcessionTypeRepository concessionRepo;
    @Mock private StatusRepository statusRepo;
    @Mock private AcademicYearRepository academicYearRepo;
    @Mock private FoodTypeRepository foodTypeRepo;
    @Mock private BloodGroupRepository bloodGroupRepo;
    @Mock private OrientationBatchRepository orientationBatchRepo;
    @Mock private StateRepository stateRepo;
    @Mock private DistrictRepository districtRepo;
    @Mock private CampusSchoolTypeRepository schoolTypeRepo;
    @Mock private StudentRelationRepository relationRepo;
    @Mock private StudentClassRepository classRepo;
    @Mock private GenderRepository genderRepo;
    @Mock private ConcessionTypeRepository concessionTypeRepo;
    @Mock private ConcessionReasonRepository concessionReasonRepo;
    @Mock private StudentRelationRepository studentRelationRepo;
    @Mock private CmpsOrientationBatchFeeViewRepository cmpsOrientationBatchFeeViewRepo;
    @Mock private StudentTypeRepository studyTypeRepo;
    @Mock private ParentOccupationViewRepository parentOccupationViewRepo;
    @Mock private OrientationRepository orientationMasterRepo;
    @Mock private PaymentDetailsRepository paymentDetailsRepo;
    @Mock private PaymentModeRepository paymentModeRepo;
    @Mock private CampusRepository campusRepo;
    @Mock private OrgBankRepository orgBankRepo;
    @Mock private OrgBankBranchRepository orgBankBranchRepo;
    @Mock private CityRepository cityRepo;
    @Mock private StudentApplicationTransactionRepository studentApplicationTransactionRepo;
    @Mock private CasteRepository casteRepository;
    @Mock private ReligionRepository religionRepository;
    @Mock private SectorRepository sectorRepository;

    @Test
    void testGetActiveStudentRelations() {
        StudentRelation relation = new StudentRelation();
        when(studentRelationRepo.findByIsActive(1)).thenReturn(Arrays.asList(relation));
        List<StudentRelation> result = service.getActiveStudentRelations();
        assertEquals(1, result.size());
    }

    @Test
    void testGetActiveClasses() {
        StudentClass sc = new StudentClass();
        when(classRepo.findByIsActive(1)).thenReturn(Arrays.asList(sc));
        List<StudentClass> result = service.getActiveClasses();
        assertEquals(1, result.size());
    }

    @Test
    void testGetActiveGenders() {
        Gender g = new Gender();
        when(genderRepo.findByIsActive(1)).thenReturn(Arrays.asList(g));
        List<Gender> result = service.getActiveGenders();
        assertEquals(1, result.size());
    }

    @Test
    void testGetBatchesByOrientation() {
        BatchDTO b = new BatchDTO();
        when(cmpsOrientationBatchFeeViewRepo.findDistinctBatchesByOrientationId(1)).thenReturn(Arrays.asList(b));
        List<BatchDTO> result = service.getBatchesByOrientation(1);
        assertEquals(1, result.size());
    }

    @Test
    void testGetActiveStates() {
        State s = new State();
        when(stateRepo.findAll()).thenReturn(Arrays.asList(s));
        List<State> result = service.getActiveStates();
        assertEquals(1, result.size());
    }

    @Test
    void testGetActiveDistrictsByState() {
        District d = new District();
        when(districtRepo.findByStateStateId(1)).thenReturn(Arrays.asList(d));
        List<District> result = service.getActiveDistrictsByState(1);
        assertEquals(1, result.size());
    }

    @Test
    void testGetActiveStudyTypes() {
        StudentType st = new StudentType();
        when(studyTypeRepo.findAll()).thenReturn(Arrays.asList(st));
        List<StudentType> result = service.getActiveStudyTypes();
        assertEquals(1, result.size());
    }

    @Test
    void testGetFoodTypes() {
        FoodType ft = new FoodType();
        when(foodTypeRepo.findAll()).thenReturn(Arrays.asList(ft));
        List<FoodType> result = service.getFoodTypes();
        assertEquals(1, result.size());
    }

    @Test
    void testGetBloodGroupTypes() {
        BloodGroup bg = new BloodGroup();
        when(bloodGroupRepo.findAll()).thenReturn(Arrays.asList(bg));
        List<BloodGroup> result = service.getBloodGroupTypes();
        assertEquals(1, result.size());
    }

    @Test
    void testGetConcessionReasonTypes() {
        ConcessionReason cr = new ConcessionReason();
        when(concessionReasonRepo.findAll()).thenReturn(Arrays.asList(cr));
        List<ConcessionReason> result = service.getConcessionReasonTypes();
        assertEquals(1, result.size());
    }

    @Test
    void testGetCampusesByBusinessType() {
        CampusDropdownDTO dto = new CampusDropdownDTO(1, "Name");
        when(campusRepo.findActiveCampusesByBusinessTypeName("Type")).thenReturn(Arrays.asList(dto));
        List<CampusDropdownDTO> result = service.getCampusesByBusinessType("Type");
        assertEquals(1, result.size());
    }

    @Test
    void testGetDetailsByOrientationAndBatch() {
        OrientationBatchDetailsDTO dto = new OrientationBatchDetailsDTO();
        when(cmpsOrientationBatchFeeViewRepo.findDetailsByOrientationAndBatchId(1, 1)).thenReturn(Arrays.asList(dto));
        Optional<OrientationBatchDetailsDTO> result = service.getDetailsByOrientationAndBatch(1, 1);
        assertTrue(result.isPresent());
    }

    @Test
    void testGetDetailsByOrientationAndBatch_Empty() {
        when(cmpsOrientationBatchFeeViewRepo.findDetailsByOrientationAndBatchId(1, 1)).thenReturn(new ArrayList<>());
        Optional<OrientationBatchDetailsDTO> result = service.getDetailsByOrientationAndBatch(1, 1);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetUniqueOccupations() {
        ParentOccupationView v1 = new ParentOccupationView();
        ParentOccupationViewId id1 = new ParentOccupationViewId();
        id1.setOccupationId(1);
        v1.setId(id1);
        v1.setOccupationName("Job A");

        ParentOccupationView v2 = new ParentOccupationView();
        ParentOccupationViewId id2 = new ParentOccupationViewId();
        id2.setOccupationId(2);
        v2.setId(id2);
        v2.setOccupationName("Job A");

        when(parentOccupationViewRepo.findAll()).thenReturn(Arrays.asList(v1, v2));

        List<OccupationSectorDropdownDTO> result = service.getUniqueOccupations();
        assertEquals(1, result.size());
        assertEquals("Job A", result.get(0).getName());
    }

    @Test
    void testGetUniqueSectors() {
        ParentOccupationView v1 = new ParentOccupationView();
        ParentOccupationViewId id1 = new ParentOccupationViewId();
        id1.setOccupationSectorId(1);
        v1.setId(id1);
        v1.setSectorName("Sector A");

        when(parentOccupationViewRepo.findAll()).thenReturn(Arrays.asList(v1));

        List<OccupationSectorDropdownDTO> result = service.getUniqueSectors();
        assertEquals(1, result.size());
        assertEquals("Sector A", result.get(0).getName());
    }

    @Test
    void testGetOrientationsByCampusAndClass() {
        OrientationDropdownDTO dto = new OrientationDropdownDTO();
        when(cmpsOrientationBatchFeeViewRepo.findDistinctOrientationsByCampusAndClass(1, 1)).thenReturn(Arrays.asList(dto));

        List<OrientationDropdownDTO> result = service.getOrientationsByCampusAndClass(1, 1);
        assertEquals(1, result.size());
    }

    @Test
    void testGetOrientationFeeById() {
        CmpsOrientationBatchFeeView view = new CmpsOrientationBatchFeeView();
        view.setOrientationFee(100.0f);
        when(cmpsOrientationBatchFeeViewRepo.findByOrientationId(1)).thenReturn(Arrays.asList(view));

        Optional<OrientationFeeDTO> result = service.getOrientationFeeById(1);
        assertTrue(result.isPresent());
        assertEquals(100.0f, result.get().getOrientationFee());
    }

    @Test
    void testSaveOrUpdateConfirmation_StudentNotFound() {
        StudentConfirmationDTO dto = new StudentConfirmationDTO();
        dto.setStudAdmsNo(123L);
        when(academicRepo.findByStudAdmsNoAndIs_active(123L, 1)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.saveOrUpdateConfirmation(dto));
    }

    @Test
    void testSaveOrUpdateConfirmation_Success() {
        StudentConfirmationDTO dto = new StudentConfirmationDTO();
        dto.setStudAdmsNo(123L);
        dto.setAppConfDate(new Date());
        dto.setMarks(90);
        dto.setSchoolStateId(1);
        dto.setSchoolDistrictId(1);
        dto.setSchoolTypeId(1);
        LanguageDTO lang = new LanguageDTO();
        lang.setLangId(1);
        dto.setLanguages(Arrays.asList(lang));
        dto.setFoodTypeId(1);
        dto.setBloodGroupId(1);
        dto.setCasteId(1);
        dto.setReligionId(1);
        dto.setOrientationId(1);
        dto.setOrientationBatchId(1);
        
        ParentDetailsDTO parentDto = new ParentDetailsDTO();
        parentDto.setRelationTypeId(1);
        parentDto.setSectorId(1);
        parentDto.setOccupation("OTHERS");
        parentDto.setOtherOccupation("Custom Job");
        parentDto.setCreatedBy(1);
        dto.setParents(Arrays.asList(parentDto));
        
        SiblingDTO siblingDto = new SiblingDTO();
        siblingDto.setFullName("Sib");
        siblingDto.setRelationTypeId(3); // Brother
        siblingDto.setClassId(1);
        siblingDto.setCreatedBy(1);
        dto.setSiblings(Arrays.asList(siblingDto));
        
        ConcessionConfirmationDTO concDto = new ConcessionConfirmationDTO();
        concDto.setConcessionTypeId(1);
        concDto.setReasonId(1);
        concDto.setAuthorizedById(1);
        concDto.setCreatedBy(1);
        concDto.setConcessionAmount(50.0f);
        concDto.setGivenById(1);
        concDto.setConcReferedBy(1);
        concDto.setProConcessionAmount(10);
        concDto.setProConcessionGivenBy(1);
        dto.setConcessions(Arrays.asList(concDto));
        
        PaymentDetailsDTO paymentDto = new PaymentDetailsDTO();
        paymentDto.setAmount(100.0f);
        paymentDto.setPaymentModeId(2); // DD
        paymentDto.setOrganisationId(1);
        paymentDto.setBank("Bank");
        paymentDto.setBranch("Branch");
        paymentDto.setCreatedBy(1);
        dto.setPaymentDetails(paymentDto);

        StudentAcademicDetails student = new StudentAcademicDetails();
        student.setStud_adms_id(1);
        AcademicYear ay = new AcademicYear();
        ay.setAcdcYearId(1);
        student.setAcademicYear(ay);
        
        System.out.println("Starting Setup");

        when(academicRepo.findByStudAdmsNoAndIs_active(anyLong(), anyInt())).thenReturn(Optional.of(student));
        when(statusRepo.findById(1)).thenReturn(Optional.of(new Status()));
        
        when(stateRepo.findById(1)).thenReturn(Optional.of(new State()));
        when(districtRepo.findById(1)).thenReturn(Optional.of(new District()));
        when(schoolTypeRepo.findById(1)).thenReturn(Optional.of(new CampusSchoolType()));
        when(foodTypeRepo.findById(1)).thenReturn(Optional.of(new FoodType()));
        when(bloodGroupRepo.findById(1)).thenReturn(Optional.of(new BloodGroup()));
        when(casteRepository.findById(1)).thenReturn(Optional.of(new Caste()));
        when(religionRepository.findById(1)).thenReturn(Optional.of(new Religion()));
        
        when(personalRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(orientationRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        
        when(orientationMasterRepo.findById(1)).thenReturn(Optional.of(new Orientation()));
        when(orientationBatchRepo.findById(1)).thenReturn(Optional.of(new OrientationBatch()));
        
        when(parentRepo.findByStudentAcademicDetails(student)).thenReturn(new ArrayList<>());
        System.out.println("relationRepo setup!");
        when(relationRepo.findById(anyInt())).thenReturn(Optional.of(new StudentRelation()));
        when(sectorRepository.findById(1)).thenReturn(Optional.of(new Sector()));
        
        when(siblingRepo.findByStudentAcademicDetails(student)).thenReturn(new ArrayList<>());
        when(classRepo.findById(1)).thenReturn(Optional.of(new StudentClass()));
        when(genderRepo.findById(1)).thenReturn(Optional.of(new Gender()));
        
        when(concessionRepo.findByStudAdmsId(1)).thenReturn(new ArrayList<>());
        when(academicYearRepo.findById(1)).thenReturn(Optional.of(new AcademicYear()));
        when(concessionTypeRepo.findById(1)).thenReturn(Optional.of(new ConcessionType()));
        when(concessionReasonRepo.findById(1)).thenReturn(Optional.of(new ConcessionReason()));
        
        when(paymentModeRepo.findById(2)).thenReturn(Optional.of(new PaymentMode()));
        when(paymentDetailsRepo.save(any(PaymentDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        
        System.out.println("Starting execution");
        StudentAcademicDetails result = service.saveOrUpdateConfirmation(dto);
        
        assertNotNull(result);
        verify(academicRepo).save(student);
        verify(personalRepo).save(any(StudentPersonalDetails.class));
        verify(orientationRepo).save(any(StudentOrientationDetails.class));
        verify(parentRepo).save(any(ParentDetails.class));
        verify(siblingRepo).save(any(Sibling.class));
        verify(concessionRepo).save(any(StudentConcessionType.class));
        verify(paymentDetailsRepo).save(any(PaymentDetails.class));
        verify(studentApplicationTransactionRepo).save(any(StudentApplicationTransaction.class));
    }

    @Test
    void testSaveOrUpdateConfirmation_WithNullOptionalFieldsAndExistingEntities() {
        StudentConfirmationDTO dto = new StudentConfirmationDTO();
        dto.setStudAdmsNo(123L);

        ParentDetailsDTO parentDto = new ParentDetailsDTO();
        parentDto.setRelationTypeId(1);
        parentDto.setOccupation("SALARIED");
        parentDto.setCreatedBy(1);
        dto.setParents(Arrays.asList(parentDto));

        SiblingDTO siblingDto = new SiblingDTO();
        siblingDto.setFullName("Sib");
        siblingDto.setRelationTypeId(4); // Sister
        siblingDto.setCreatedBy(1);
        dto.setSiblings(Arrays.asList(siblingDto));

        ConcessionConfirmationDTO concDto = new ConcessionConfirmationDTO();
        concDto.setConcessionTypeId(1);
        concDto.setCreatedBy(1);
        concDto.setConcessionAmount(50.0f);
        concDto.setGivenById(1);
        concDto.setConcReferedBy(1);
        concDto.setProConcessionAmount(10);
        concDto.setProConcessionGivenBy(1);
        dto.setConcessions(Arrays.asList(concDto));

        StudentAcademicDetails student = new StudentAcademicDetails();
        student.setStud_adms_id(1);
        AcademicYear ay = new AcademicYear();
        ay.setAcdcYearId(1);
        student.setAcademicYear(ay);

        when(academicRepo.findByStudAdmsNoAndIs_active(123L, 1)).thenReturn(Optional.of(student));
        when(statusRepo.findById(1)).thenReturn(Optional.of(new Status()));

        when(personalRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.of(new StudentPersonalDetails()));
        when(orientationRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.of(new StudentOrientationDetails()));

        ParentDetails existingParent = new ParentDetails();
        StudentRelation existingRel = new StudentRelation();
        existingRel.setRelationId(1);
        existingParent.setStudentRelation(existingRel);
        when(parentRepo.findByStudentAcademicDetails(student)).thenReturn(Arrays.asList(existingParent));

        Sibling existingSibling = new Sibling();
        existingSibling.setSibling_name("Sib");
        when(siblingRepo.findByStudentAcademicDetails(student)).thenReturn(Arrays.asList(existingSibling));
        when(genderRepo.findById(2)).thenReturn(Optional.of(new Gender())); // Female

        StudentConcessionType existingConcession = new StudentConcessionType();
        ConcessionType existingCType = new ConcessionType();
        existingCType.setConcTypeId(1);
        existingConcession.setConcessionType(existingCType);
        when(concessionRepo.findByStudAdmsId(1)).thenReturn(Arrays.asList(existingConcession));
        when(academicYearRepo.findById(1)).thenReturn(Optional.of(new AcademicYear()));

        StudentAcademicDetails result = service.saveOrUpdateConfirmation(dto);

        assertNotNull(result);
        verify(academicRepo).save(student);
        verify(personalRepo).save(any(StudentPersonalDetails.class));
        verify(orientationRepo).save(any(StudentOrientationDetails.class));
    }

    @Test
    void testSaveOrUpdateConfirmation_WithChequePaymentAndOtherSibling() {
        StudentConfirmationDTO dto = new StudentConfirmationDTO();
        dto.setStudAdmsNo(123L);

        SiblingDTO siblingDto = new SiblingDTO();
        siblingDto.setFullName("Bro2");
        siblingDto.setRelationTypeId(99); // Other relation
        siblingDto.setCreatedBy(1);
        dto.setSiblings(Arrays.asList(siblingDto));

        PaymentDetailsDTO paymentDto = new PaymentDetailsDTO();
        paymentDto.setAmount(100.0f);
        paymentDto.setPaymentModeId(3); // Cheque
        paymentDto.setIfscCode("IFSC123");
        paymentDto.setBank("Bank");
        paymentDto.setBranch("Branch");
        paymentDto.setCity("City");
        paymentDto.setCreatedBy(1);
        dto.setPaymentDetails(paymentDto);

        StudentAcademicDetails student = new StudentAcademicDetails();
        student.setStud_adms_id(1);
        when(academicRepo.findByStudAdmsNoAndIs_active(123L, 1)).thenReturn(Optional.of(student));
        when(statusRepo.findById(1)).thenReturn(Optional.of(new Status()));

        when(paymentModeRepo.findById(3)).thenReturn(Optional.of(new PaymentMode()));
        when(paymentDetailsRepo.save(any(PaymentDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        StudentAcademicDetails result = service.saveOrUpdateConfirmation(dto);

        assertNotNull(result);
        verify(studentApplicationTransactionRepo).save(any(StudentApplicationTransaction.class));
    }

    @Test
    void testSaveOrUpdateConfirmation_WithNullNestedListsAndEmptyPayment() {
        StudentConfirmationDTO dto = new StudentConfirmationDTO();
        dto.setStudAdmsNo(123L);
        dto.setParents(null);
        dto.setSiblings(null);
        dto.setConcessions(null);

        PaymentDetailsDTO paymentDto = new PaymentDetailsDTO();
        paymentDto.setAmount(null); // Will skip payment saving logic
        dto.setPaymentDetails(paymentDto);

        StudentAcademicDetails student = new StudentAcademicDetails();
        student.setStud_adms_id(1);
        when(academicRepo.findByStudAdmsNoAndIs_active(123L, 1)).thenReturn(Optional.of(student));
        when(statusRepo.findById(1)).thenReturn(Optional.of(new Status()));

        StudentAcademicDetails result = service.saveOrUpdateConfirmation(dto);

        assertNotNull(result);
        verify(academicRepo).save(student);
        // Payment details should not be saved
        verify(paymentDetailsRepo, times(0)).save(any());
    }

    @Test
    void testGetUniqueOccupations_WithNullAndBlankNames() {
        ParentOccupationView v1 = new ParentOccupationView();
        // Null name
        v1.setOccupationName(null);

        ParentOccupationView v2 = new ParentOccupationView();
        // Blank name
        v2.setOccupationName("   ");

        when(parentOccupationViewRepo.findAll()).thenReturn(Arrays.asList(v1, v2));

        List<OccupationSectorDropdownDTO> result = service.getUniqueOccupations();
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetUniqueSectors_WithNullAndBlankNames() {
        ParentOccupationView v1 = new ParentOccupationView();
        // Null name
        v1.setSectorName(null);

        ParentOccupationView v2 = new ParentOccupationView();
        // Blank name
        v2.setSectorName("   ");

        when(parentOccupationViewRepo.findAll()).thenReturn(Arrays.asList(v1, v2));

        List<OccupationSectorDropdownDTO> result = service.getUniqueSectors();
        assertTrue(result.isEmpty());
    }
}
