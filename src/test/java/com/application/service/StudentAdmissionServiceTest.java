package com.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import com.application.dto.*;
import com.application.entity.*;
import com.application.repository.*;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class StudentAdmissionServiceTest {

    // ── Repositories ──────────────────────────────────────────────────────────
    @Mock private CampusDetailsRepository campusDetailsRepository;
    @Mock private StudentAcademicDetailsRepository academicDetailsRepo;
    @Mock private StudentPersonalDetailsRepository personalDetailsRepo;
    @Mock private StudentAddressRepository addressRepo;
    @Mock private AdmissionTypeRepository admissionTypeRepo;
    @Mock private StudentTypeRepository studentTypeRepo;
    @Mock private StudyTypeRepository studyTypeRepo;
    @Mock private GenderRepository genderRepo;
    @Mock private CampusRepository campusRepo;
    @Mock private StateRepository stateRepo;
    @Mock private DistrictRepository districtRepo;
    @Mock private QuotaRepository quotaRepo;
    @Mock private StudentRelationRepository relationTypeRepo;
    @Mock private StudentClassRepository classRepo;
    @Mock private OrientationRepository orientationRepo;
    @Mock private MandalRepository mandalRepo;
    @Mock private CityRepository cityRepo;
    @Mock private AcademicYearRepository academicYearRepository;
    @Mock private StatusRepository statusRepo;
    @Mock private EmployeeRepository employeeRepo;
    @Mock private PaymentDetailsRepository paymentDetailsRepo;
    @Mock private PaymentModeRepository paymentModeRepo;
    @Mock private ConcessionTypeRepository concessionTypeRepo;
    @Mock private ConcessionReasonRepository concessionReasonRepo;
    @Mock private OrgBankRepository orgBankRepo;
    @Mock private OrgBankBranchRepository orgBankBranchRepo;
    @Mock private ReligionRepository religionRepo;
    @Mock private CasteRepository casteRepo;
    @Mock private ParentDetailsRepository parentDetailsRepo;
    @Mock private StudentOrientationDetailsRepository studentOrientationDetailsRepo;
    @Mock private CmpsOrientationRepository cmpsOrientationRepo;
    @Mock private CmpsOrientationBatchFeeViewRepository cmpsOrientationBatchFeeViewRepo;
    @Mock private BloodGroupRepository bloodGroupRepository;
    @Mock private OrganizationRepository organizationRepo;
    @Mock private OrganizationBankDetailsRepository orgBankDetailsRepo;
    @Mock private CampusSchoolTypeRepository campusSchoolTypeReposirtory;
    @Mock private StudentRelationRepository studentRelationRepo;
    @Mock private DistributionRepository distributionRepo;
    @Mock private PinCodeRepository pinCodeRepository;
    @Mock private StudentOrientationDetailsRepository orientationDetailsRepo;
    @Mock private AppStatusTrackViewRepository appStatusTrackViewRepository;
    @Mock private ZoneRepository zonerepo;
    @Mock private BalanceTrackRepository balanceTrackRepository;
    @Mock private StudentApplicationTransactionRepository studentApplicationTransactionRepo;
    @Mock private MandalRepository mandalRepository;
    @Mock private AdminAppRepository adminAppRepository;
    @Mock private PreSchoolDetailsRepository preSchoolDetailsRepository;
    @Mock private CollegeMasterRepository collegeMasterRepository;
    @Mock private LanguageRepository languageRepository;
    @Mock private CollegeTypeRepo collegeTypeRepo;
    @Mock private StateAppRepository stateAppRepository;
    @Mock private CmpsOrientationStreamViewRepository cmpsOrientationStreamViewRepository;
    @Mock private CmpsOrientationProgramViewRepository cmpsOrientationProgramViewRepository;
    @Mock private ExamProgramRepository examProgramRepository;
    @Mock private SctOrientationRepository sctOrientationRepository;

    // ── Service under test (constructed manually to bypass package-private constructor) ──
    private StudentAdmissionService service;


    // ── Shared test data ───────────────────────────────────────────────────────
    private Campus campus;
    private StudentAcademicDetails student;
    private Distribution distribution;
    private Employee pro;
    private StudentClass studentClass;
    private StudyType studyType;
    private Status status;

    @BeforeEach
    void setUp() {
        // Construct service via the package-private constructor, then inject all @Autowired repos
        service = new StudentAdmissionService(campusDetailsRepository);
        ReflectionTestUtils.setField(service, "academicDetailsRepo", academicDetailsRepo);
        ReflectionTestUtils.setField(service, "personalDetailsRepo", personalDetailsRepo);
        ReflectionTestUtils.setField(service, "addressRepo", addressRepo);
        ReflectionTestUtils.setField(service, "admissionTypeRepo", admissionTypeRepo);
        ReflectionTestUtils.setField(service, "studentTypeRepo", studentTypeRepo);
        ReflectionTestUtils.setField(service, "studyTypeRepo", studyTypeRepo);
        ReflectionTestUtils.setField(service, "genderRepo", genderRepo);
        ReflectionTestUtils.setField(service, "campusRepo", campusRepo);
        ReflectionTestUtils.setField(service, "stateRepo", stateRepo);
        ReflectionTestUtils.setField(service, "districtRepo", districtRepo);
        ReflectionTestUtils.setField(service, "quotaRepo", quotaRepo);
        ReflectionTestUtils.setField(service, "relationTypeRepo", relationTypeRepo);
        ReflectionTestUtils.setField(service, "classRepo", classRepo);
        ReflectionTestUtils.setField(service, "orientationRepo", orientationRepo);
        ReflectionTestUtils.setField(service, "mandalRepo", mandalRepo);
        ReflectionTestUtils.setField(service, "cityRepo", cityRepo);
        ReflectionTestUtils.setField(service, "academicYearRepository", academicYearRepository);
        ReflectionTestUtils.setField(service, "statusRepo", statusRepo);
        ReflectionTestUtils.setField(service, "employeeRepo", employeeRepo);
        ReflectionTestUtils.setField(service, "paymentDetailsRepo", paymentDetailsRepo);
        ReflectionTestUtils.setField(service, "paymentModeRepo", paymentModeRepo);
        ReflectionTestUtils.setField(service, "concessionTypeRepo", concessionTypeRepo);
        ReflectionTestUtils.setField(service, "concessionReasonRepo", concessionReasonRepo);
        ReflectionTestUtils.setField(service, "orgBankRepo", orgBankRepo);
        ReflectionTestUtils.setField(service, "orgBankBranchRepo", orgBankBranchRepo);
        ReflectionTestUtils.setField(service, "religionRepo", religionRepo);
        ReflectionTestUtils.setField(service, "casteRepo", casteRepo);
        ReflectionTestUtils.setField(service, "parentDetailsRepo", parentDetailsRepo);
        ReflectionTestUtils.setField(service, "studentOrientationDetailsRepo", studentOrientationDetailsRepo);
        ReflectionTestUtils.setField(service, "cmpsOrientationRepo", cmpsOrientationRepo);
        ReflectionTestUtils.setField(service, "cmpsOrientationBatchFeeViewRepo", cmpsOrientationBatchFeeViewRepo);
        ReflectionTestUtils.setField(service, "bloodGroupRepository", bloodGroupRepository);
        ReflectionTestUtils.setField(service, "organizationRepo", organizationRepo);
        ReflectionTestUtils.setField(service, "orgBankDetailsRepo", orgBankDetailsRepo);
        ReflectionTestUtils.setField(service, "campusSchoolTypeReposirtory", campusSchoolTypeReposirtory);
        ReflectionTestUtils.setField(service, "studentRelationRepo", studentRelationRepo);
        ReflectionTestUtils.setField(service, "distributionRepo", distributionRepo);
        ReflectionTestUtils.setField(service, "pinCodeRepository", pinCodeRepository);
        ReflectionTestUtils.setField(service, "orientationDetailsRepo", orientationDetailsRepo);
        ReflectionTestUtils.setField(service, "appStatusTrackViewRepository", appStatusTrackViewRepository);
        ReflectionTestUtils.setField(service, "zonerepo", zonerepo);
        ReflectionTestUtils.setField(service, "balanceTrackRepository", balanceTrackRepository);
        ReflectionTestUtils.setField(service, "studentApplicationTransactionRepo", studentApplicationTransactionRepo);
        ReflectionTestUtils.setField(service, "mandalRepository", mandalRepository);
        ReflectionTestUtils.setField(service, "adminAppRepository", adminAppRepository);
        ReflectionTestUtils.setField(service, "preSchoolDetailsRepository", preSchoolDetailsRepository);
        ReflectionTestUtils.setField(service, "collegeMasterRepository", collegeMasterRepository);
        ReflectionTestUtils.setField(service, "languageRepository", languageRepository);
        ReflectionTestUtils.setField(service, "collegeTypeRepo", collegeTypeRepo);
        ReflectionTestUtils.setField(service, "stateAppRepository", stateAppRepository);
        ReflectionTestUtils.setField(service, "cmpsOrientationStreamViewRepository", cmpsOrientationStreamViewRepository);
        ReflectionTestUtils.setField(service, "cmpsOrientationProgramViewRepository", cmpsOrientationProgramViewRepository);
        ReflectionTestUtils.setField(service, "examProgramRepository", examProgramRepository);
        ReflectionTestUtils.setField(service, "sctOrientationRepository", sctOrientationRepository);

        // ── Build shared test data ──────────────────────────────────────────────
        campus = new Campus();
        campus.setCampusId(1);
        campus.setCampusName("Test Campus");
        campus.setCmps_type("RESIDENTIAL");

        City city = new City();
        city.setCityId(10);
        city.setCityName("Test City");
        campus.setCity(city);

        BusinessType bt = new BusinessType();
        bt.setBusinessTypeName("COLLEGE");
        campus.setBusinessType(bt);

        pro = new Employee();
        pro.setEmp_id(1);
        pro.setFirst_name("John");
        pro.setLast_name("Doe");
        pro.setIsActive(1);

        distribution = new Distribution();
        distribution.setIssuedToEmployee(pro);

        studentClass = new StudentClass();
        studentClass.setClassId(1);
        studentClass.setClassName("Class I");

        studyType = new StudyType();

        status = new Status();
        status.setStatus_id(2);

        student = new StudentAcademicDetails();
        student.setStudAdmsNo(1001L);
        student.setIs_active(1);
        student.setFirst_name("Alice");
        student.setLast_name("Smith");
        student.setCampus(campus);
        student.setStudentClass(studentClass);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getCampusesByCityId
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getCampusesByCityId_returnsList() {
        GenericDropdownDTO dto = new GenericDropdownDTO(1, "Campus A");
        when(campusRepo.findCampusesByCityId(5)).thenReturn(List.of(dto));
        List<GenericDropdownDTO> result = service.getCampusesByCityId(5);
        assertEquals(1, result.size());
    }

    @Test
    void getCampusesByCityId_returnsEmptyWhenNull() {
        when(campusRepo.findCampusesByCityId(5)).thenReturn(null);
        List<GenericDropdownDTO> result = service.getCampusesByCityId(5);
        assertTrue(result.isEmpty());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getCampusType
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getCampusType_returnsType() {
        when(cmpsOrientationBatchFeeViewRepo.findDistinctCmpsType(1, 2)).thenReturn(List.of("RESIDENTIAL"));
        assertEquals("RESIDENTIAL", service.getCampusType(1, 2));
    }

    @Test
    void getCampusType_returnsEmptyWhenNull() {
        when(cmpsOrientationBatchFeeViewRepo.findDistinctCmpsType(1, 2)).thenReturn(null);
        assertEquals("", service.getCampusType(1, 2));
    }

    @Test
    void getCampusType_returnsEmptyWhenEmpty() {
        when(cmpsOrientationBatchFeeViewRepo.findDistinctCmpsType(1, 2)).thenReturn(Collections.emptyList());
        assertEquals("", service.getCampusType(1, 2));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getFeeAndDates (single arg)
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getFeeAndDates_singleArg_success() {
        OrientationFeeAndDatesDTO dto = new OrientationFeeAndDatesDTO();
        when(cmpsOrientationBatchFeeViewRepo.getOrientationFeeAndDatesDistinct(1)).thenReturn(List.of(dto));
        assertNotNull(service.getFeeAndDates(1));
    }

    @Test
    void getFeeAndDates_singleArg_throwsIfEmpty() {
        when(cmpsOrientationBatchFeeViewRepo.getOrientationFeeAndDatesDistinct(1)).thenReturn(Collections.emptyList());
        assertThrows(RuntimeException.class, () -> service.getFeeAndDates(1));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getFeeAndDates (cmpsId null → delegates to single-arg)
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getFeeAndDates_cmpsIdNull_delegatesToSingleArg() {
        OrientationFeeAndDatesDTO dto = new OrientationFeeAndDatesDTO();
        when(cmpsOrientationBatchFeeViewRepo.getOrientationFeeAndDatesDistinct(1)).thenReturn(List.of(dto));
        assertNotNull(service.getFeeAndDates(1, null, null, null));
    }

    @Test
    void getFeeAndDates_withBatchId_success() {
        OrientationFeeAndDatesDTO dto = new OrientationFeeAndDatesDTO();
        when(cmpsOrientationBatchFeeViewRepo.getOrientationFeeAndDatesByOrientationCampusAndBatch(1, 2, 3))
                .thenReturn(List.of(dto));
        assertNotNull(service.getFeeAndDates(1, 2, 3, null));
    }

    @Test
    void getFeeAndDates_withBatchIdAndAcdcYear_overridesFee() {
        OrientationFeeAndDatesDTO dto = new OrientationFeeAndDatesDTO();
        CmpsOrientation cmpsOrientation = new CmpsOrientation();
        cmpsOrientation.setOrientation_fee(500f);
        when(cmpsOrientationBatchFeeViewRepo.getOrientationFeeAndDatesByOrientationCampusAndBatch(1, 2, 3))
                .thenReturn(List.of(dto));
        when(cmpsOrientationRepo
                .findByCmpsIdAndOrientationOrientationIdAndOrientationBatchOrientationBatchIdAndAcdcYearId(2, 1, 3, 4))
                .thenReturn(Optional.of(cmpsOrientation));
        OrientationFeeAndDatesDTO result = service.getFeeAndDates(1, 2, 3, 4);
        assertNotNull(result);
        assertEquals(500f, result.getFee());
    }

    @Test
    void getFeeAndDates_withoutBatchId_success() {
        OrientationFeeAndDatesDTO dto = new OrientationFeeAndDatesDTO();
        when(cmpsOrientationBatchFeeViewRepo.getOrientationFeeAndDatesByOrientationAndCampus(1, 2))
                .thenReturn(List.of(dto));
        assertNotNull(service.getFeeAndDates(1, 2, null, null));
    }

    @Test
    void getFeeAndDates_withoutBatchId_throwsIfEmpty() {
        when(cmpsOrientationBatchFeeViewRepo.getOrientationFeeAndDatesByOrientationAndCampus(1, 2))
                .thenReturn(Collections.emptyList());
        assertThrows(RuntimeException.class, () -> service.getFeeAndDates(1, 2, null, null));
    }

    @Test
    void getFeeAndDates_twoArgs() {
        OrientationFeeAndDatesDTO dto = new OrientationFeeAndDatesDTO();
        when(cmpsOrientationBatchFeeViewRepo.getOrientationFeeAndDatesByOrientationAndCampus(1, 2))
                .thenReturn(List.of(dto));
        assertNotNull(service.getFeeAndDates(1, 2));
    }

    @Test
    void getFeeAndDates_threeArgs() {
        OrientationFeeAndDatesDTO dto = new OrientationFeeAndDatesDTO();
        when(cmpsOrientationBatchFeeViewRepo.getOrientationFeeAndDatesByOrientationCampusAndBatch(1, 2, 3))
                .thenReturn(List.of(dto));
        assertNotNull(service.getFeeAndDates(1, 2, 3));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getByCategoryAndDistrict
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getByCategoryAndDistrict_school() {
        when(preSchoolDetailsRepository.getSchoolsByDistrict(1)).thenReturn(List.of(new GenericDropdownDTO(1, "S")));
        assertEquals(1, service.getByCategoryAndDistrict(1, "school").size());
    }

    @Test
    void getByCategoryAndDistrict_college() {
        when(collegeMasterRepository.getCollegesByNewDistrict(1)).thenReturn(List.of(new GenericDropdownDTO(1, "C")));
        assertEquals(1, service.getByCategoryAndDistrict(1, "college").size());
    }

    @Test
    void getByCategoryAndDistrict_invalid_throws() {
        assertThrows(RuntimeException.class, () -> service.getByCategoryAndDistrict(1, "other"));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Simple dropdown getters
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getAllReligions() {
        Religion r = new Religion();
        r.setReligion_id(1);
        r.setReligion_type("Hindu");
        when(religionRepo.findAll()).thenReturn(List.of(r));
        assertEquals(1, service.getAllReligions().size());
    }

    @Test
    void getAllCastes() {
        Caste c = new Caste();
        c.setCaste_id(1);
        c.setCaste_type("General");
        when(casteRepo.findAll()).thenReturn(List.of(c));
        assertEquals(1, service.getAllCastes().size());
    }

    @Test
    void getAllAdmissionTypes() {
        AdmissionType a = new AdmissionType();
        a.setAdms_type_id(1);
        a.setAdms_type_name("Fresh");
        when(admissionTypeRepo.findAll()).thenReturn(List.of(a));
        assertEquals(1, service.getAllAdmissionTypes().size());
    }

    @Test
    void getAllLanguages() {
        Language l = new Language();
        l.setLang_id(1);
        l.setLang_name("Telugu");
        when(languageRepository.findAll()).thenReturn(List.of(l));
        assertEquals(1, service.getAllLanguages().size());
    }

    @Test
    void getAllGenders() {
        Gender g = new Gender();
        g.setGender_id(1);
        g.setGenderName("Male");
        when(genderRepo.findAll()).thenReturn(List.of(g));
        assertEquals(1, service.getAllGenders().size());
    }

    @Test
    void getAllCampuses() {
        when(campusRepo.findAll()).thenReturn(List.of(campus));
        assertEquals(1, service.getAllCampuses().size());
    }

    @Test
    void getAllStudentclass() {
        when(classRepo.findAll()).thenReturn(List.of(studentClass));
        assertEquals(1, service.getAllStudentclass().size());
    }

    @Test
    void getStudyTypeById_found() {
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        assertNotNull(service.getStudyTypeById(1));
    }

    @Test
    void getStudyTypeById_notFound() {
        when(studyTypeRepo.findById(99)).thenReturn(Optional.empty());
        assertNull(service.getStudyTypeById(99));
    }

    @Test
    void getAllQuotas() {
        Quota q = new Quota();
        q.setQuota_id(1);
        q.setQuota_name("General");
        when(quotaRepo.findAll()).thenReturn(List.of(q));
        assertEquals(1, service.getAllQuotas().size());
    }

    @Test
    void getAllEmployees() {
        when(employeeRepo.findByIsActive(1)).thenReturn(List.of(pro));
        assertEquals(1, service.getAllEmployees().size());
    }

    @Test
    void getAllSchoolTypes() {
        CampusSchoolType st = new CampusSchoolType();
        st.setSchool_type_id(1);
        st.setSchool_type_name("Residential");
        when(campusSchoolTypeReposirtory.findAll()).thenReturn(List.of(st));
        assertEquals(1, service.getAllSchoolTypes().size());
    }

    @Test
    void getAllConcessionReasons() {
        ConcessionReason cr = new ConcessionReason();
        cr.setConc_reason_id(1);
        cr.setConc_reason("Merit");
        when(concessionReasonRepo.findAll()).thenReturn(List.of(cr));
        assertEquals(1, service.getAllConcessionReasons().size());
    }

    @Test
    void getAllBloodGroups() {
        BloodGroup bg = new BloodGroup();
        bg.setBlood_group_id(1);
        bg.setBlood_group_name("O+");
        when(bloodGroupRepository.findAll()).thenReturn(List.of(bg));
        assertEquals(1, service.getAllBloodGroups().size());
    }

    @Test
    void getAllPaymentModes() {
        PaymentMode pm = new PaymentMode();
        pm.setPayment_mode_id(1);
        pm.setPayment_type("Cash");
        when(paymentModeRepo.findAll()).thenReturn(List.of(pm));
        assertEquals(1, service.getAllPaymentModes().size());
    }

    @Test
    void getAllStudentTypes() {
        StudentType st = new StudentType();
        st.setStud_type_id(1);
        st.setStud_type("Day Scholar");
        when(studentTypeRepo.findAll()).thenReturn(List.of(st));
        assertEquals(1, service.getAllStudentTypes().size());
    }

    @Test
    void getAllStudentRelations() {
        StudentRelation sr = new StudentRelation();
        sr.setRelationId(1);
        sr.setRelationType("Father");
        when(studentRelationRepo.findAll()).thenReturn(List.of(sr));
        assertEquals(1, service.getAllStudentRelations().size());
    }

    @Test
    void getAllOrganizations() {
        Organization org = new Organization();
        org.setOrgId(1);
        org.setOrg_name("SCE");
        when(organizationRepo.findAll()).thenReturn(List.of(org));
        assertEquals(1, service.getAllOrganizations().size());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getStudyTypesByCampusAndClass branches
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getStudyTypesByCampusAndClass_campusNotFound_throws() {
        when(campusRepo.findById(99)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.getStudyTypesByCampusAndClass(99, 1));
    }

    @Test
    void getStudyTypesByCampusAndClass_nullCmpsType_returnsEmpty() {
        campus.setCmps_type(null);
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        assertTrue(service.getStudyTypesByCampusAndClass(1, 1).isEmpty());
    }

    @Test
    void getStudyTypesByCampusAndClass_dsAndRes_returnsAll() {
        campus.setCmps_type("DS AND RES");
        StudentType st = new StudentType();
        st.setStud_type_id(1);
        st.setStud_type("Day Scholar");
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studentTypeRepo.findAll()).thenReturn(List.of(st));
        assertEquals(1, service.getStudyTypesByCampusAndClass(1, 1).size());
    }

    @Test
    void getStudyTypesByCampusAndClass_residential_returnsResOnly() {
        campus.setCmps_type("RESIDENTIAL");
        StudentType st = new StudentType();
        st.setStud_type_id(1);
        st.setStud_type("RESIDENTIAL");
        StudentType st2 = new StudentType();
        st2.setStud_type_id(2);
        st2.setStud_type("Day Scholar");
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studentTypeRepo.findAll()).thenReturn(List.of(st, st2));
        List<GenericDropdownDTO> result = service.getStudyTypesByCampusAndClass(1, 1);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getId());
    }

    @Test
    void getStudyTypesByCampusAndClass_semiResidential_filtersCorrectly() {
        campus.setCmps_type("SEMI RESIDENTIAL");
        StudentType st1 = new StudentType();
        st1.setStud_type_id(1);
        st1.setStud_type("SEMI RESIDENTIAL");
        StudentType st2 = new StudentType();
        st2.setStud_type_id(2);
        st2.setStud_type("Day Scholar");
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studentTypeRepo.findAll()).thenReturn(List.of(st1, st2));
        assertEquals(1, service.getStudyTypesByCampusAndClass(1, 1).size());
    }

    @Test
    void getStudyTypesByCampusAndClass_dayScholar_returnsDayOnly() {
        campus.setCmps_type("DAY SCHOLAR");
        StudentType st = new StudentType();
        st.setStud_type_id(1);
        st.setStud_type("DAY SCHOLAR");
        StudentType st2 = new StudentType();
        st2.setStud_type_id(2);
        st2.setStud_type("RESIDENTIAL");
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studentTypeRepo.findAll()).thenReturn(List.of(st, st2));
        assertEquals(1, service.getStudyTypesByCampusAndClass(1, 1).size());
    }

    @Test
    void getStudyTypesByCampusAndClass_dsType_returnsDayOnly() {
        campus.setCmps_type("DS");
        StudentType st = new StudentType();
        st.setStud_type_id(1);
        st.setStud_type("DAY SCHOLAR");
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studentTypeRepo.findAll()).thenReturn(List.of(st));
        assertEquals(1, service.getStudyTypesByCampusAndClass(1, 1).size());
    }

    @Test
    void getStudyTypesByCampusAndClass_unknownType_returnsEmpty() {
        campus.setCmps_type("UNKNOWN");
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studentTypeRepo.findAll()).thenReturn(Collections.emptyList());
        assertTrue(service.getStudyTypesByCampusAndClass(1, 1).isEmpty());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getOrientationsByCampus
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getOrientationsByCampus_mapsCorrectly() {
        CmpsOrientationBatchFeeView view = new CmpsOrientationBatchFeeView();
        view.setCmpsId(1);
        view.setCmpsName("Campus");
        view.setOrientationId(2);
        view.setOrientationName("Orientation");
        view.setOrientationBatchId(3);
        view.setOrientationBatchName("Batch");
        view.setOrientationFee(100f);
        when(cmpsOrientationBatchFeeViewRepo.findByCmpsId(1)).thenReturn(List.of(view));
        assertEquals(1, service.getOrientationsByCampus(1).size());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getOrientationFee
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getOrientationFee_success() {
        CmpsOrientation co = new CmpsOrientation();
        co.setOrientation_fee(200f);
        when(cmpsOrientationRepo.findByCmpsIdAndOrientationOrientationId(1, 2)).thenReturn(List.of(co));
        assertEquals(200f, service.getOrientationFee(1, 2).getFee());
    }

    @Test
    void getOrientationFee_notFound_throws() {
        when(cmpsOrientationRepo.findByCmpsIdAndOrientationOrientationId(1, 2)).thenReturn(Collections.emptyList());
        assertThrows(EntityNotFoundException.class, () -> service.getOrientationFee(1, 2));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getBankDetails
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getBankDetails_success() {
        OrganizationBankDetails obd = new OrganizationBankDetails();
        obd.setIfsc_code("IFSC0001");
        when(orgBankDetailsRepo.findDetailsByAllIds(1, 2, 3)).thenReturn(List.of(obd));
        assertEquals("IFSC0001", service.getBankDetails(1, 2, 3).getIfscCode());
    }

    @Test
    void getBankDetails_notFound_throws() {
        when(orgBankDetailsRepo.findDetailsByAllIds(1, 2, 3)).thenReturn(Collections.emptyList());
        assertThrows(EntityNotFoundException.class, () -> service.getBankDetails(1, 2, 3));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getLocationByPinCode
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getLocationByPinCode_success() {
        PinCodeLocationDTO dto = new PinCodeLocationDTO(1, "AP", 2, "Dist");
        when(pinCodeRepository.findStateAndDistrictByPinCode(500001)).thenReturn(Optional.of(dto));
        assertNotNull(service.getLocationByPinCode(500001));
    }

    @Test
    void getLocationByPinCode_notFound_throws() {
        when(pinCodeRepository.findStateAndDistrictByPinCode(0)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.getLocationByPinCode(0));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getCampusDetails
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getCampusDetails_success() {
        CampusDetailsDTO dto = new CampusDetailsDTO("RESIDENTIAL", 1, "CityName");
        when(campusRepo.findCampusDetailsById(1)).thenReturn(Optional.of(dto));
        assertNotNull(service.getCampusDetails(1));
    }

    @Test
    void getCampusDetails_notFound_throws() {
        when(campusRepo.findCampusDetailsById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.getCampusDetails(99));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getZoneIdByName
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getZoneIdByName_nullName_returnsNull() {
        assertNull(service.getZoneIdByName(null));
    }

    @Test
    void getZoneIdByName_blankName_returnsNull() {
        assertNull(service.getZoneIdByName("   "));
    }

    @Test
    void getZoneIdByName_found() {
        Zone zone = new Zone();
        zone.setZoneId(5);
        when(zonerepo.findByZoneNameIgnoreCase("North")).thenReturn(Optional.of(zone));
        assertEquals(5, service.getZoneIdByName("North"));
    }

    @Test
    void getZoneIdByName_notFound_returnsNull() {
        when(zonerepo.findByZoneNameIgnoreCase("Unknown")).thenReturn(Optional.empty());
        assertNull(service.getZoneIdByName("Unknown"));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getConcessionTypesByNames
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getConcessionTypesByNames() {
        List<String> names = List.of("Merit");
        List<ConcessionTypeDTO> dtos = List.of(new ConcessionTypeDTO());
        when(concessionTypeRepo.findConcessionTypesByNames(names)).thenReturn(dtos);
        assertEquals(1, service.getConcessionTypesByNames(names).size());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getDistinctActiveOrientationsByClassIdAndCmpsId
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getDistinctActiveOrientations_withDistrictId() {
        when(cmpsOrientationBatchFeeViewRepo
                .findDistinctOrientationsByClassIdAndCmpsIdAndDistrictId(1, 2, 3))
                .thenReturn(Collections.emptyList());
        assertTrue(service.getDistinctActiveOrientationsByClassIdAndCmpsId(1, 2, 3).isEmpty());
    }

    @Test
    void getDistinctActiveOrientations_withoutDistrictId() {
        when(cmpsOrientationBatchFeeViewRepo
                .findDistinctOrientationsByClassIdAndCmpsId(1, 2))
                .thenReturn(Collections.emptyList());
        assertTrue(service.getDistinctActiveOrientationsByClassIdAndCmpsId(1, 2, null).isEmpty());
    }

    @Test
    void getDistinctActiveOrientations_zeroDistrictId() {
        when(cmpsOrientationBatchFeeViewRepo
                .findDistinctOrientationsByClassIdAndCmpsId(1, 2))
                .thenReturn(Collections.emptyList());
        assertTrue(service.getDistinctActiveOrientationsByClassIdAndCmpsId(1, 2, 0).isEmpty());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getFeeAndDatesByCampusClassAndOrientation
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getFeeAndDatesByCampusClassAndOrientation_success() {
        OrientationFeeAndDatesDTO dto = new OrientationFeeAndDatesDTO();
        when(cmpsOrientationBatchFeeViewRepo
                .getOrientationFeeAndDatesByCampusClassAndOrientation(1, 2, 3))
                .thenReturn(List.of(dto));
        assertNotNull(service.getFeeAndDatesByCampusClassAndOrientation(1, 2, 3));
    }

    @Test
    void getFeeAndDatesByCampusClassAndOrientation_throwsIfEmpty() {
        when(cmpsOrientationBatchFeeViewRepo
                .getOrientationFeeAndDatesByCampusClassAndOrientation(1, 2, 3))
                .thenReturn(Collections.emptyList());
        assertThrows(RuntimeException.class,
                () -> service.getFeeAndDatesByCampusClassAndOrientation(1, 2, 3));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getSectionsByOrientationId
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getSectionsByOrientationId_emptyCmpsOrientations() {
        when(cmpsOrientationRepo.findByCmpsIdAndOrientationOrientationId(1, 2)).thenReturn(Collections.emptyList());
        assertTrue(service.getSectionsByOrientationId(1, 2).isEmpty());
    }

    @Test
    void getSectionsByOrientationId_noActiveOrientation() {
        CmpsOrientation co = new CmpsOrientation();
        co.setIs_active(0);
        when(cmpsOrientationRepo.findByCmpsIdAndOrientationOrientationId(1, 2)).thenReturn(List.of(co));
        assertTrue(service.getSectionsByOrientationId(1, 2).isEmpty());
    }

    @Test
    void getSectionsByOrientationId_withSections() {
        CmpsOrientation co = new CmpsOrientation();
        co.setIs_active(1);
        co.setCmps_orientation_id(10);

        Section sec = new Section();
        sec.setSection_id(1);
        sec.setSectionName("A");

        SctOrientation sct = new SctOrientation();
        sct.setSection(sec);

        when(cmpsOrientationRepo.findByCmpsIdAndOrientationOrientationId(1, 2)).thenReturn(List.of(co));
        when(sctOrientationRepository.findByCmpsOrientationId(10)).thenReturn(List.of(sct));

        List<GenericDropdownDTO> result = service.getSectionsByOrientationId(1, 2);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getId());
    }

    @Test
    void getSectionsByOrientationId_sectionNull_filtered() {
        CmpsOrientation co = new CmpsOrientation();
        co.setIs_active(1);
        co.setCmps_orientation_id(10);

        SctOrientation sct = new SctOrientation();
        sct.setSection(null);

        when(cmpsOrientationRepo.findByCmpsIdAndOrientationOrientationId(1, 2)).thenReturn(List.of(co));
        when(sctOrientationRepository.findByCmpsOrientationId(10)).thenReturn(List.of(sct));

        assertTrue(service.getSectionsByOrientationId(1, 2).isEmpty());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getSectionsByCmpsOrientationId
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getSectionsByCmpsOrientationId_withSection() {
        Section sec = new Section();
        sec.setSection_id(2);
        sec.setSectionName("B");
        SctOrientation sct = new SctOrientation();
        sct.setSection(sec);
        when(sctOrientationRepository.findByCmpsOrientationId(5)).thenReturn(List.of(sct));
        assertEquals(1, service.getSectionsByCmpsOrientationId(5).size());
    }

    @Test
    void getSectionsByCmpsOrientationId_nullSection_filtered() {
        SctOrientation sct = new SctOrientation();
        sct.setSection(null);
        when(sctOrientationRepository.findByCmpsOrientationId(5)).thenReturn(List.of(sct));
        assertTrue(service.getSectionsByCmpsOrientationId(5).isEmpty());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getColleges / getCollegeTypes / getBatchesByOrientationId
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getColleges() {
        when(collegeMasterRepository.findByDistrictAndType(1, 2)).thenReturn(List.of(new GenericDropdownDTO(1, "C")));
        assertEquals(1, service.getColleges(1, 2).size());
    }

    @Test
    void getCollegeTypes() {
        when(collegeTypeRepo.getActiveCollegeTypes()).thenReturn(List.of(new GenericDropdownDTO(1, "Degree")));
        assertEquals(1, service.getCollegeTypes().size());
    }

    @Test
    void getBatchesByOrientationId() {
        BatchDTO b = new BatchDTO(1, "Batch A", null);
        when(cmpsOrientationBatchFeeViewRepo.findDistinctBatchesByOrientationIdAndCmpsId(1, 2)).thenReturn(List.of(b));
        assertEquals(1, service.getBatchesByOrientationId(1, 2).size());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getSchoolsByNewDistrict
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getSchoolsByNewDistrict() {
        PreSchoolDetails psd = new PreSchoolDetails();
        psd.setSchool_id(1);
        psd.setSchool_name("ABC School");
        when(preSchoolDetailsRepository.findSchoolsByDistrictAndTypeIgnoreCase(1, "Residential"))
                .thenReturn(List.of(psd));
        assertEquals(1, service.getSchoolsByNewDistrict(1, "Residential").size());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getBanksByOrganization / getBranchesByOrganizationAndBank
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getBanksByOrganization() {
        OrgBank bank = new OrgBank();
        bank.setOrg_bank_id(1);
        bank.setBank_name("SBI");
        when(orgBankDetailsRepo.findDistinctBanksByOrganizationId(1)).thenReturn(List.of(bank));
        assertEquals(1, service.getBanksByOrganization(1).size());
    }

    @Test
    void getBranchesByOrganizationAndBank() {
        OrgBankBranch branch = new OrgBankBranch();
        branch.setOrg_bank_branch_id(1);
        branch.setBranch_name("Main");
        when(orgBankDetailsRepo.findDistinctBranchesByOrganizationAndBankId(1, 2)).thenReturn(List.of(branch));
        assertEquals(1, service.getBranchesByOrganizationAndBank(1, 2).size());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getDistrictsByState / getMandalsByDistrict / getCitiesByDistrict
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getDistrictsByState() {
        District d = new District();
        d.setDistrictId(1);
        d.setDistrictName("Dist");
        when(districtRepo.findByStateStateId(1)).thenReturn(List.of(d));
        assertEquals(1, service.getDistrictsByState(1).size());
    }

    @Test
    void getMandalsByDistrict() {
        Mandal m = new Mandal();
        m.setMandal_id(1);
        m.setMandal_name("Mandal");
        when(mandalRepo.findByDistrictDistrictId(1)).thenReturn(List.of(m));
        assertEquals(1, service.getMandalsByDistrict(1).size());
    }

    @Test
    void getCitiesByDistrict() {
        City c = new City();
        c.setCityId(1);
        c.setCityName("City");
        when(cityRepo.findByDistrictDistrictIdAndStatus(1, 1)).thenReturn(List.of(c));
        assertEquals(1, service.getCitiesByDistrict(1).size());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getProgramsByOrientationId / getSubProgramsByOrientationId
    // getStreamsByOrientationId / getSubStreamsByOrientationId
    // getExamProgramsByStreamId
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getProgramsByOrientationId() {
        CmpsOrientationProgramView v = new CmpsOrientationProgramView();
        v.setProgramId(1);
        v.setProgramName("B.Tech");
        when(cmpsOrientationProgramViewRepository.findByOrientationId(1)).thenReturn(List.of(v));
        assertEquals(1, service.getProgramsByOrientationId(1).size());
    }

    @Test
    void getSubProgramsByOrientationId() {
        CmpsOrientationProgramView v = new CmpsOrientationProgramView();
        v.setSubProgramId(1);
        v.setSubProgramName("CSE");
        when(cmpsOrientationProgramViewRepository.findByOrientationIdAndProgramId(1, 2)).thenReturn(List.of(v));
        assertEquals(1, service.getSubProgramsByOrientationId(1, 2).size());
    }

    @Test
    void getStreamsByOrientationId() {
        CmpsOrientationStreamView sv = new CmpsOrientationStreamView();
        sv.setStreamId(1);
        sv.setStreamName("Science");
        when(cmpsOrientationStreamViewRepository.findByOrientationId(1)).thenReturn(List.of(sv));
        assertEquals(1, service.getStreamsByOrientationId(1).size());
    }

    @Test
    void getSubStreamsByOrientationId() {
        CmpsOrientationStreamView sv = new CmpsOrientationStreamView();
        sv.setSubStreamId(1);
        sv.setSubStreamName("Physics");
        when(cmpsOrientationStreamViewRepository.findByOrientationIdAndStreamId(1, 2)).thenReturn(List.of(sv));
        assertEquals(1, service.getSubStreamsByOrientationId(1, 2).size());
    }

    @Test
    void getExamProgramsByStreamId() {
        ExamProgram ep = new ExamProgram();
        ep.setExam_program_id(1);
        ep.setExamProgramName("JEE");
        when(examProgramRepository.findByStream_id(1)).thenReturn(List.of(ep));
        assertEquals(1, service.getExamProgramsByStreamId(1).size());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getOrientationsByClassId / getClassesByCampusId / getOrientationsByCampusClassAndStudyType
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getOrientationsByClassId() {
        when(cmpsOrientationBatchFeeViewRepo.findOrientationsByClassId(1)).thenReturn(Collections.emptyList());
        assertNotNull(service.getOrientationsByClassId(1));
    }

    @Test
    void getClassesByCampusId() {
        when(cmpsOrientationBatchFeeViewRepo.findClassesByCampusId(1)).thenReturn(Collections.emptyList());
        assertNotNull(service.getClassesByCampusId(1));
    }

    @Test
    void getOrientationsByCampusClassAndStudyType() {
        when(cmpsOrientationBatchFeeViewRepo
                .findDistinctOrientationsByCmpsIdAndClassIdAndStudyTypeId(1, 2, 3))
                .thenReturn(Collections.emptyList());
        assertTrue(service.getOrientationsByCampusClassAndStudyType(1, 2, 3).isEmpty());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getApplicationDetailsByAdmissionNo
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getApplicationDetailsByAdmissionNo_notFound_throws() {
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(999L, 1)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class,
                () -> service.getApplicationDetailsByAdmissionNo(999L));
    }

    @Test
    void getApplicationDetailsByAdmissionNo_minimalStudent() {
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(orientationDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1))
                .thenReturn(Optional.empty());
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());

        ApplicationDetailsDTO result = service.getApplicationDetailsByAdmissionNo(1001L);
        assertNotNull(result);
        assertEquals("Alice", result.getFirstName());
    }

    @Test
    void getApplicationDetailsByAdmissionNo_withAllRelated() {
        // Gender
        Gender g = new Gender();
        g.setGender_id(1);
        g.setGenderName("Male");
        student.setGender(g);
        // Quota
        Quota q = new Quota();
        q.setQuota_id(1);
        q.setQuota_name("General");
        student.setQuota(q);
        // Academic Year
        AcademicYear ay = new AcademicYear();
        ay.setAcdcYearId(1);
        ay.setAcademicYear("2024-25");
        student.setAcademicYear(ay);
        // Student Type
        StudentType st = new StudentType();
        st.setStud_type_id(1);
        st.setStud_type("Day Scholar");
        student.setStudentType(st);
        // Admission Type
        AdmissionType at = new AdmissionType();
        at.setAdms_type_id(1);
        at.setAdms_type_name("Fresh");
        student.setAdmissionType(at);
        // Referred By as integer string
        student.setAdmission_referred_by("1");
        student.setPro_receipt_no(12345L);

        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(employeeRepo.findById(1)).thenReturn(Optional.of(pro));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(orientationDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1))
                .thenReturn(Optional.empty());
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());

        ApplicationDetailsDTO result = service.getApplicationDetailsByAdmissionNo(1001L);
        assertNotNull(result);
        assertEquals(1, result.getGenderId());
    }

    @Test
    void getApplicationDetailsByAdmissionNo_referredByNonNumeric() {
        student.setAdmission_referred_by("not-a-number");
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(orientationDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1))
                .thenReturn(Optional.empty());
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());

        ApplicationDetailsDTO result = service.getApplicationDetailsByAdmissionNo(1001L);
        assertNotNull(result);
        assertNull(result.getAdmissionReferredById());
    }

    @Test
    void getApplicationDetailsByAdmissionNo_referredByEmployeeNotFound() {
        student.setAdmission_referred_by("99");
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(employeeRepo.findById(99)).thenReturn(Optional.empty());
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(orientationDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1))
                .thenReturn(Optional.empty());
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());

        ApplicationDetailsDTO result = service.getApplicationDetailsByAdmissionNo(1001L);
        assertNotNull(result);
        assertEquals("99", result.getAdmissionReferredByName());
    }

    @Test
    void getApplicationDetailsByAdmissionNo_withOrientationAndAddress() {
        Orientation orientation = new Orientation();
        orientation.setOrientationId(5);
        orientation.setOrientation_name("ORI-A");

        StudentOrientationDetails sod = new StudentOrientationDetails();
        sod.setOrientation(orientation);

        District dist = new District();
        dist.setDistrictId(1);
        dist.setDistrictName("Dist");
        State state = new State();
        state.setStateId(1);
        state.setStateName("AP");
        dist.setState(state);

        Mandal mandal = new Mandal();
        mandal.setMandal_id(1);
        mandal.setMandal_name("Mandal");

        City c = new City();
        c.setCityId(1);
        c.setCityName("City");

        StudentAddress address = new StudentAddress();
        address.setDistrict(dist);
        address.setMandal(mandal);
        address.setCity(c);

        ParentDetails father = new ParentDetails();
        father.setName("Father Name");
        father.setMobileNo(9876543210L);

        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(orientationDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.of(sod));
        when(cmpsOrientationBatchFeeViewRepo.findSingleBestBatchDetails(5, 1, 1)).thenReturn(Optional.empty());
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1))
                .thenReturn(Optional.of(father));
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.of(address));

        ApplicationDetailsDTO result = service.getApplicationDetailsByAdmissionNo(1001L);
        assertNotNull(result);
        assertEquals(5, result.getOrientationId());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // createAdmissionAndSale
    // ═══════════════════════════════════════════════════════════════════════════

    private StudentAdmissionDTO buildAdmissionDTO(Long admNo) {
        StudentAdmissionDTO dto = new StudentAdmissionDTO();
        dto.setStudAdmsNo(admNo);
        dto.setFirstName("Test");
        dto.setLastName("Student");
        dto.setClassId(1);
        dto.setBranchId(1);
        dto.setCreatedBy(1);
        return dto;
    }

    @Test
    void createAdmissionAndSale_nullAdmissionNo_throws() {
        StudentAdmissionDTO dto = new StudentAdmissionDTO();
        dto.setStudAdmsNo(null);
        assertThrows(IllegalArgumentException.class, () -> service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_noDistribution_throws() {
        StudentAdmissionDTO dto = buildAdmissionDTO(2001L);
        when(distributionRepo.findProDistributionForAdmissionNumber(2001L)).thenReturn(Collections.emptyList());
        assertThrows(EntityNotFoundException.class, () -> service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_distributionNoPro_throws() {
        StudentAdmissionDTO dto = buildAdmissionDTO(2001L);
        Distribution dist = new Distribution();
        dist.setIssuedToEmployee(null);
        when(distributionRepo.findProDistributionForAdmissionNumber(2001L)).thenReturn(List.of(dist));
        assertThrows(EntityNotFoundException.class, () -> service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_alreadyExists_throws() {
        StudentAdmissionDTO dto = buildAdmissionDTO(2001L);
        when(distributionRepo.findProDistributionForAdmissionNumber(2001L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(2001L, 1)).thenReturn(Optional.of(student));
        assertThrows(RuntimeException.class, () -> service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_success_minimalData() {
        StudentAdmissionDTO dto = buildAdmissionDTO(2001L);
        when(distributionRepo.findProDistributionForAdmissionNumber(2001L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(2001L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(2)).thenReturn(Optional.of(status));
        when(studentOrientationDetailsRepo.findByStudentAcademicDetailsAndIsActive(any())).thenReturn(Optional.empty());
        when(academicDetailsRepo.save(any())).thenReturn(student);

        StudentAcademicDetails result = service.createAdmissionAndSale(dto);
        assertNotNull(result);
    }

    @Test
    void createAdmissionAndSale_withPaymentCash() {
        StudentAdmissionDTO dto = buildAdmissionDTO(2001L);
        PaymentDetailsDTO payment = new PaymentDetailsDTO();
        payment.setAmount(500f);
        payment.setPaymentModeId(1); // Cash
        payment.setCreatedBy(1);
        dto.setPaymentDetails(payment);

        when(distributionRepo.findProDistributionForAdmissionNumber(2001L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(2001L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(2)).thenReturn(Optional.of(status));
        when(studentOrientationDetailsRepo.findByStudentAcademicDetailsAndIsActive(any())).thenReturn(Optional.empty());
        when(academicDetailsRepo.save(any())).thenReturn(student);
        when(paymentDetailsRepo.save(any())).thenReturn(new PaymentDetails());

        assertNotNull(service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_withPaymentDD() {
        StudentAdmissionDTO dto = buildAdmissionDTO(2001L);
        PaymentDetailsDTO payment = new PaymentDetailsDTO();
        payment.setAmount(500f);
        payment.setPaymentModeId(2); // DD
        payment.setCreatedBy(1);
        payment.setOrganisationId(1);
        payment.setCity("Hyd");
        payment.setBank("SBI");
        payment.setBranch("Main");
        payment.setIfscCode("SBI0001");
        dto.setPaymentDetails(payment);

        when(distributionRepo.findProDistributionForAdmissionNumber(2001L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(2001L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(2)).thenReturn(Optional.of(status));
        when(studentOrientationDetailsRepo.findByStudentAcademicDetailsAndIsActive(any())).thenReturn(Optional.empty());
        when(academicDetailsRepo.save(any())).thenReturn(student);
        when(paymentDetailsRepo.save(any())).thenReturn(new PaymentDetails());

        assertNotNull(service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_withPaymentCheque() {
        StudentAdmissionDTO dto = buildAdmissionDTO(2001L);
        PaymentDetailsDTO payment = new PaymentDetailsDTO();
        payment.setAmount(500f);
        payment.setPaymentModeId(3); // Cheque
        payment.setCreatedBy(1);
        payment.setIfscCode("HDFC0001");
        payment.setBank("HDFC");
        payment.setBranch("Banjara");
        payment.setCity("Hyd");
        dto.setPaymentDetails(payment);

        when(distributionRepo.findProDistributionForAdmissionNumber(2001L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(2001L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(2)).thenReturn(Optional.of(status));
        when(studentOrientationDetailsRepo.findByStudentAcademicDetailsAndIsActive(any())).thenReturn(Optional.empty());
        when(academicDetailsRepo.save(any())).thenReturn(student);
        when(paymentDetailsRepo.save(any())).thenReturn(new PaymentDetails());

        assertNotNull(service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_withAllOptionals() {
        StudentAdmissionDTO dto = buildAdmissionDTO(2001L);
        dto.setGenderId(1);
        dto.setAppTypeId(1);
        dto.setStudentTypeId(1);
        dto.setQuotaId(1);
        dto.setOrientationId(1);
        dto.setAcademicYearId(1);
        dto.setFatherName("Father");
        dto.setFatherMobileNo(9876543210L);
        dto.setProReceiptNo(12345L);
        dto.setAppSaleDate(new java.util.Date());

        AddressDetailsDTO addr = new AddressDetailsDTO();
        addr.setStateId(1);
        addr.setCityId(1);
        addr.setMandalId(1);
        addr.setDistrictId(1);
        addr.setPincode(500001);
        dto.setAddressDetails(addr);

        StudentRelation fatherRelation = new StudentRelation();
        fatherRelation.setRelationId(1);

        when(distributionRepo.findProDistributionForAdmissionNumber(2001L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(2001L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(2)).thenReturn(Optional.of(status));
        when(genderRepo.findById(1)).thenReturn(Optional.of(new Gender()));
        when(admissionTypeRepo.findById(1)).thenReturn(Optional.of(new AdmissionType()));
        when(studentTypeRepo.findById(1)).thenReturn(Optional.of(new StudentType()));
        when(quotaRepo.findById(1)).thenReturn(Optional.of(new Quota()));
        when(orientationRepo.findById(1)).thenReturn(Optional.of(new com.application.entity.Orientation()));
        when(academicYearRepository.findById(1)).thenReturn(Optional.of(new AcademicYear()));
        when(relationTypeRepo.findById(1)).thenReturn(Optional.of(fatherRelation));
        when(studentOrientationDetailsRepo.findByStudentAcademicDetailsAndIsActive(any())).thenReturn(Optional.empty());
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.createAdmissionAndSale(dto));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // createAdmission (StudentSaleDTO)
    // ═══════════════════════════════════════════════════════════════════════════

    private StudentSaleDTO buildSaleDTO(Long admNo) {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(admNo);
        dto.setFirstName("Sale");
        dto.setLastName("Student");
        dto.setClassId(1);
        dto.setBranchId(1);
        dto.setCreatedBy(1);
        return dto;
    }

    @Test
    void createAdmission_nullAdmissionNo_throws() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(null);
        assertThrows(IllegalArgumentException.class, () -> service.createAdmission(dto));
    }

    @Test
    void createAdmission_noDistribution_throws() {
        StudentSaleDTO dto = buildSaleDTO(3001L);
        when(distributionRepo.findProDistributionForAdmissionNumber(3001L)).thenReturn(Collections.emptyList());
        assertThrows(EntityNotFoundException.class, () -> service.createAdmission(dto));
    }

    @Test
    void createAdmission_noPro_throws() {
        StudentSaleDTO dto = buildSaleDTO(3001L);
        Distribution dist = new Distribution();
        dist.setIssuedToEmployee(null);
        when(distributionRepo.findProDistributionForAdmissionNumber(3001L)).thenReturn(List.of(dist));
        assertThrows(EntityNotFoundException.class, () -> service.createAdmission(dto));
    }

    @Test
    void createAdmission_newStudent_success() {
        StudentSaleDTO dto = buildSaleDTO(3001L);
        when(distributionRepo.findProDistributionForAdmissionNumber(3001L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(3001L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(8)).thenReturn(Optional.of(status));
        when(personalDetailsRepo.findByStudentAcademicDetails(any())).thenReturn(Optional.empty());
        when(studentOrientationDetailsRepo.findByStudentAcademicDetailsAndIsActive(any())).thenReturn(Optional.empty());
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.createAdmission(dto));
    }

    @Test
    void createAdmission_existingStudent_updatesAndSaves() {
        StudentSaleDTO dto = buildSaleDTO(3001L);
        when(distributionRepo.findProDistributionForAdmissionNumber(3001L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(3001L, 1)).thenReturn(Optional.of(student));
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        // existing student already has status
        student.setStatus(status);
        when(personalDetailsRepo.findByStudentAcademicDetails(any())).thenReturn(Optional.empty());
        when(studentOrientationDetailsRepo.findByStudentAcademicDetailsAndIsActive(any())).thenReturn(Optional.empty());
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.createAdmission(dto));
    }

    @Test
    void createAdmission_withAllOptionals() {
        StudentSaleDTO dto = buildSaleDTO(3001L);
        dto.setGenderId(1);
        dto.setAppTypeId(1);
        dto.setStudentTypeId(1);
        dto.setQuotaId(1);
        dto.setOrientationId(1);
        dto.setAcademicYearId(1);
        dto.setFatherName("Dad");
        dto.setFatherMobileNo(9876543210L);
        dto.setAppSaleDate(new java.util.Date());

        AddressDetailsDTO addr = new AddressDetailsDTO();
        addr.setStateId(1);
        addr.setCityId(1);
        addr.setMandalId(1);
        addr.setDistrictId(1);
        addr.setPincode(500001);
        dto.setAddressDetails(addr);

        StudentRelation fatherRelation = new StudentRelation();
        fatherRelation.setRelationId(1);

        when(distributionRepo.findProDistributionForAdmissionNumber(3001L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(3001L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(8)).thenReturn(Optional.of(status));
        when(genderRepo.findById(1)).thenReturn(Optional.of(new Gender()));
        when(admissionTypeRepo.findById(1)).thenReturn(Optional.of(new AdmissionType()));
        when(studentTypeRepo.findById(1)).thenReturn(Optional.of(new StudentType()));
        when(quotaRepo.findById(1)).thenReturn(Optional.of(new Quota()));
        when(orientationRepo.findById(1)).thenReturn(Optional.of(new com.application.entity.Orientation()));
        when(academicYearRepository.findById(1)).thenReturn(Optional.of(new AcademicYear()));
        when(relationTypeRepo.findById(1)).thenReturn(Optional.of(fatherRelation));
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(any(), eq(1)))
                .thenReturn(Optional.empty());
        when(addressRepo.findByStudentAcademicDetails(any())).thenReturn(Optional.empty());
        when(personalDetailsRepo.findByStudentAcademicDetails(any())).thenReturn(Optional.empty());
        when(studentOrientationDetailsRepo.findByStudentAcademicDetailsAndIsActive(any())).thenReturn(Optional.empty());
        when(academicDetailsRepo.save(any())).thenReturn(student);
        when(districtRepo.findById(1)).thenReturn(Optional.of(new District()));
        when(mandalRepo.findById(1)).thenReturn(Optional.of(new Mandal()));
        when(cityRepo.findById(1)).thenReturn(Optional.of(new City()));

        assertNotNull(service.createAdmission(dto));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // MISSING BRANCH TESTS (to reach >80%)
    // ═══════════════════════════════════════════════════════════════════════════

    @Test
    void createAdmissionAndSale_orientationIdNotFound_success() {
        StudentAdmissionDTO dto = buildAdmissionDTO(2001L);
        dto.setOrientationId(99);
        when(distributionRepo.findProDistributionForAdmissionNumber(2001L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(2001L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(2)).thenReturn(Optional.of(status));
        when(orientationRepo.findById(99)).thenReturn(Optional.empty());
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_existingOrientationDetails_success() {
        StudentAdmissionDTO dto = buildAdmissionDTO(2001L);
        StudentOrientationDetails existingSod = new StudentOrientationDetails();
        when(distributionRepo.findProDistributionForAdmissionNumber(2001L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(2001L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(2)).thenReturn(Optional.of(status));
        when(studentOrientationDetailsRepo.findByStudentAcademicDetailsAndIsActive(any())).thenReturn(Optional.of(existingSod));
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.createAdmissionAndSale(dto));
    }

    @Test
    void updateApplicationDetails_allFieldsNull_success() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        dto.setAppTypeId(1); // Admission type is always fetched

        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1)).thenReturn(Optional.empty());
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(admissionTypeRepo.findById(any())).thenReturn(Optional.of(new AdmissionType()));
        when(studentOrientationDetailsRepo.findByStudentAcademicDetailsAndIsActive(student)).thenReturn(Optional.empty());
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.updateApplicationDetails(dto));
    }

    @Test
    void updateApplicationDetails_existingRelatedRecords_success() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        dto.setAppTypeId(1);
        dto.setOrientationId(1);

        StudentPersonalDetails personal = new StudentPersonalDetails();
        ParentDetails father = new ParentDetails();
        StudentAddress addr = new StudentAddress();
        StudentOrientationDetails sod = new StudentOrientationDetails();

        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.of(personal));
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1)).thenReturn(Optional.of(father));
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.of(addr));
        when(admissionTypeRepo.findById(any())).thenReturn(Optional.of(new AdmissionType()));
        when(orientationRepo.findById(1)).thenReturn(Optional.of(new com.application.entity.Orientation()));
        when(studentOrientationDetailsRepo.findByStudentAcademicDetailsAndIsActive(student)).thenReturn(Optional.of(sod));
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.updateApplicationDetails(dto));
    }



    // ═══════════════════════════════════════════════════════════════════════════
    // getApplicationDetailsWithFee
    // ═══════════════════════════════════════════════════════════════════════════

    @Test
    void getApplicationDetailsWithFee_notFound_throws() {
        when(appStatusTrackViewRepository.findByNum(999L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.getApplicationDetailsWithFee(999L));
    }

    @Test
    void getApplicationDetailsWithFee_nullCampusId_throws() {
        AppStatusTrackView view = new AppStatusTrackView();
        view.setCmps_id(null);
        when(appStatusTrackViewRepository.findByNum(100L)).thenReturn(Optional.of(view));
        assertThrows(EntityNotFoundException.class, () -> service.getApplicationDetailsWithFee(100L));
    }

    @Test
    void getApplicationDetailsWithFee_campusNotFound_throws() {
        AppStatusTrackView view = new AppStatusTrackView();
        view.setCmps_id(1);
        view.setZone_name("North");
        when(appStatusTrackViewRepository.findByNum(100L)).thenReturn(Optional.of(view));
        when(zonerepo.findByZoneNameIgnoreCase("North")).thenReturn(Optional.empty());
        when(campusRepo.findById(1)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.getApplicationDetailsWithFee(100L));
    }

    @Test
    void getApplicationDetailsWithFee_noBusinessType_throws() {
        AppStatusTrackView view = new AppStatusTrackView();
        view.setCmps_id(1);
        view.setZone_name("North");
        Campus cam = new Campus();
        cam.setCampusId(1);
        cam.setBusinessType(null);
        when(appStatusTrackViewRepository.findByNum(100L)).thenReturn(Optional.of(view));
        when(zonerepo.findByZoneNameIgnoreCase("North")).thenReturn(Optional.empty());
        when(campusRepo.findById(1)).thenReturn(Optional.of(cam));
        assertThrows(EntityNotFoundException.class, () -> service.getApplicationDetailsWithFee(100L));
    }

    @Test
    void getApplicationDetailsWithFee_noBalanceTrack_throws() {
        AppStatusTrackView view = new AppStatusTrackView();
        view.setCmps_id(1);
        view.setZone_name(null);
        view.setCmps_name("Campus");
        when(appStatusTrackViewRepository.findByNum(100L)).thenReturn(Optional.of(view));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(balanceTrackRepository.findActiveBalanceTrackByAppNoRange(100L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.getApplicationDetailsWithFee(100L));
    }

    @Test
    void getApplicationDetailsWithFee_noAcademicYear_throws() {
        AppStatusTrackView view = new AppStatusTrackView();
        view.setCmps_id(1);
        BalanceTrack bt = new BalanceTrack();
        bt.setAcademicYear(null);
        when(appStatusTrackViewRepository.findByNum(100L)).thenReturn(Optional.of(view));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(balanceTrackRepository.findActiveBalanceTrackByAppNoRange(100L)).thenReturn(Optional.of(bt));
        assertThrows(EntityNotFoundException.class, () -> service.getApplicationDetailsWithFee(100L));
    }

    @Test
    void getApplicationDetailsWithFee_college_success() {
        AppStatusTrackView view = new AppStatusTrackView();
        view.setCmps_id(1);
        view.setCmps_name("Test Campus");
        view.setZone_name("North");

        AcademicYear ay = new AcademicYear();
        ay.setAcdcYearId(1);
        ay.setAcademicYear("2024-25");

        BalanceTrack bt = new BalanceTrack();
        bt.setAcademicYear(ay);

        AdminApp adminApp = new AdminApp();
        adminApp.setApp_fee(500);
        adminApp.setApp_amount(1000.0);

        when(appStatusTrackViewRepository.findByNum(100L)).thenReturn(Optional.of(view));
        when(zonerepo.findByZoneNameIgnoreCase("North")).thenReturn(Optional.empty());
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus)); // campus has COLLEGE businessType
        when(balanceTrackRepository.findActiveBalanceTrackByAppNoRange(100L)).thenReturn(Optional.of(bt));
        when(adminAppRepository.findActiveAdminAppByAppNoAndAcademicYear(100L, 1)).thenReturn(Optional.of(adminApp));

        assertNotNull(service.getApplicationDetailsWithFee(100L));
    }

    @Test
    void getApplicationDetailsWithFee_school_withCampusDetails() {
        AppStatusTrackView view = new AppStatusTrackView();
        view.setCmps_id(1);
        view.setCmps_name("School Campus");

        BusinessType schoolType = new BusinessType();
        schoolType.setBusinessTypeName("SCHOOL");

        Campus schoolCampus = new Campus();
        schoolCampus.setCampusId(1);
        schoolCampus.setBusinessType(schoolType);
        City c = new City();
        c.setCityId(10);
        c.setCityName("City");
        schoolCampus.setCity(c);

        AcademicYear ay = new AcademicYear();
        ay.setAcdcYearId(1);
        ay.setAcademicYear("2024-25");

        BalanceTrack bt = new BalanceTrack();
        bt.setAcademicYear(ay);

        AdminApp adminApp = new AdminApp();
        adminApp.setApp_fee(500);
        adminApp.setApp_amount(1000.0);

        CampusDetails campusDetails = new CampusDetails();
        campusDetails.setApp_fee(300f);

        when(appStatusTrackViewRepository.findByNum(200L)).thenReturn(Optional.of(view));
        when(campusRepo.findById(1)).thenReturn(Optional.of(schoolCampus));
        when(balanceTrackRepository.findActiveBalanceTrackByAppNoRange(200L)).thenReturn(Optional.of(bt));
        when(adminAppRepository.findActiveAdminAppByAppNoAndAcademicYear(200L, 1)).thenReturn(Optional.of(adminApp));
        when(campusDetailsRepository.findByCampusCampusIdAndAcademicYearAcdcYearId(1, 1))
                .thenReturn(Optional.of(campusDetails));

        assertNotNull(service.getApplicationDetailsWithFee(200L));
    }

    @Test
    void getApplicationDetailsWithFee_noCampusCity_succeeds() {
        AppStatusTrackView view = new AppStatusTrackView();
        view.setCmps_id(1);

        Campus campusNoCity = new Campus();
        campusNoCity.setCampusId(1);
        campusNoCity.setBusinessType(new BusinessType());
        campusNoCity.setCity(null);

        AcademicYear ay = new AcademicYear();
        ay.setAcdcYearId(1);

        BalanceTrack bt = new BalanceTrack();
        bt.setAcademicYear(ay);

        when(appStatusTrackViewRepository.findByNum(300L)).thenReturn(Optional.of(view));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campusNoCity));
        when(balanceTrackRepository.findActiveBalanceTrackByAppNoRange(300L)).thenReturn(Optional.of(bt));
        when(adminAppRepository.findActiveAdminAppByAppNoAndAcademicYear(300L, 1)).thenReturn(Optional.empty());

        assertNotNull(service.getApplicationDetailsWithFee(300L));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // updateApplicationDetails
    // ═══════════════════════════════════════════════════════════════════════════

    @Test
    void updateApplicationDetails_notFound_throws() {
        StudentSaleDTO dto = buildSaleDTO(9999L);
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(9999L, 1)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.updateApplicationDetails(dto));
    }

    @Test
    void updateApplicationDetails_minimalFields_success() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        dto.setAppTypeId(1);

        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1))
                .thenReturn(Optional.empty());
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(admissionTypeRepo.findById(1)).thenReturn(Optional.of(new AdmissionType()));
        when(studentOrientationDetailsRepo.findByStudentAcademicDetailsAndIsActive(any())).thenReturn(Optional.empty());
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.updateApplicationDetails(dto));
    }

    @Test
    void updateApplicationDetails_withAllFields_success() {
        StudentSaleDTO dto = buildSaleDTO(1001L);
        dto.setGenderId(1);
        dto.setQuotaId(1);
        dto.setAcademicYearId(1);
        dto.setStudentTypeId(1);
        dto.setOrientationId(1);
        dto.setAppTypeId(1);
        dto.setUpdatedBy(5);
        dto.setFirstName("Updated");
        dto.setLastName("Name");
        dto.setApaarNo("APAAR123");
        dto.setProReceiptNo(99999L);
        dto.setFatherName("Father");
        dto.setFatherMobileNo(9876543210L);

        AddressDetailsDTO addr = new AddressDetailsDTO();
        addr.setDoorNo("12-3");
        addr.setStreet("Main St");
        addr.setDistrictId(1);
        addr.setMandalId(1);
        addr.setCityId(1);
        addr.setPincode(500001);
        dto.setAddressDetails(addr);

        District district = new District();
        district.setDistrictId(1);
        Mandal mandal = new Mandal();
        mandal.setMandal_id(1);
        City city = new City();
        city.setCityId(1);

        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1))
                .thenReturn(Optional.empty());
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(genderRepo.findById(1)).thenReturn(Optional.of(new Gender()));
        when(quotaRepo.findById(1)).thenReturn(Optional.of(new Quota()));
        when(academicYearRepository.findById(1)).thenReturn(Optional.of(new AcademicYear()));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studentTypeRepo.findById(1)).thenReturn(Optional.of(new StudentType()));
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(admissionTypeRepo.findById(1)).thenReturn(Optional.of(new AdmissionType()));
        when(orientationRepo.findById(1)).thenReturn(Optional.of(new com.application.entity.Orientation()));
        when(districtRepo.findById(1)).thenReturn(Optional.of(district));
        when(mandalRepository.findById(1)).thenReturn(Optional.of(mandal));
        when(cityRepo.findById(1)).thenReturn(Optional.of(city));
        when(studentOrientationDetailsRepo.findByStudentAcademicDetailsAndIsActive(any())).thenReturn(Optional.empty());
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.updateApplicationDetails(dto));
    }


    // ═══════════════════════════════════════════════════════════════════════════
    // getDistinctActiveOrientationsByClassIdAndCmpsId branches
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getDistinctActiveOrientationsByClassIdAndCmpsId_withDistrict() {
        OrientationDTO dto = new OrientationDTO();
        when(cmpsOrientationBatchFeeViewRepo.findDistinctOrientationsByClassIdAndCmpsIdAndDistrictId(1, 2, 10))
                .thenReturn(List.of(dto));
        assertNotNull(service.getDistinctActiveOrientationsByClassIdAndCmpsId(1, 2, 10));
    }

    @Test
    void getDistinctActiveOrientationsByClassIdAndCmpsId_withoutDistrict() {
        OrientationDTO dto = new OrientationDTO();
        when(cmpsOrientationBatchFeeViewRepo.findDistinctOrientationsByClassIdAndCmpsId(1, 2))
                .thenReturn(List.of(dto));
        assertNotNull(service.getDistinctActiveOrientationsByClassIdAndCmpsId(1, 2, null));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getApplicationDetailsByAdmissionNo branches
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getApplicationDetailsByAdmissionNo_referredByValidId() {
        student.setAdmission_referred_by("123");
        Employee emp = new Employee();
        emp.setFirst_name("John");
        emp.setLast_name("Doe");
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(orientationDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1)).thenReturn(Optional.empty());
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(employeeRepo.findById(123)).thenReturn(Optional.of(emp));
        
        ApplicationDetailsDTO result = service.getApplicationDetailsByAdmissionNo(1001L);
        assertEquals("John Doe", result.getAdmissionReferredByName());
        assertEquals(123, result.getAdmissionReferredById());
    }

    @Test
    void getApplicationDetailsByAdmissionNo_referredByValidId_empNotFound() {
        student.setAdmission_referred_by("123");
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(orientationDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1)).thenReturn(Optional.empty());
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(employeeRepo.findById(123)).thenReturn(Optional.empty());
        
        ApplicationDetailsDTO result = service.getApplicationDetailsByAdmissionNo(1001L);
        assertEquals("123", result.getAdmissionReferredByName());
        assertEquals(123, result.getAdmissionReferredById());
    }

    @Test
    void getApplicationDetailsByAdmissionNo_referredByInvalidId() {
        student.setAdmission_referred_by("ABC");
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(orientationDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1)).thenReturn(Optional.empty());
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        
        ApplicationDetailsDTO result = service.getApplicationDetailsByAdmissionNo(1001L);
        assertEquals("ABC", result.getAdmissionReferredByName());
        assertNull(result.getAdmissionReferredById());
    }

    @Test
    void getApplicationDetailsByAdmissionNo_referredByBlank() {
        student.setAdmission_referred_by(" ");
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(orientationDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1)).thenReturn(Optional.empty());
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        
        ApplicationDetailsDTO result = service.getApplicationDetailsByAdmissionNo(1001L);
        assertNull(result.getAdmissionReferredByName());
    }

    @Test
    void getApplicationDetailsByAdmissionNo_orientationPresentButNullFields() {
        StudentOrientationDetails sod = new StudentOrientationDetails();
        sod.setOrientation(null);
        sod.setStudentClass(null);

        student.setStudentClass(null);
        student.setOrientation(null);

        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());
        when(orientationDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.of(sod));
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1)).thenReturn(Optional.empty());
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.empty());

        ApplicationDetailsDTO result = service.getApplicationDetailsByAdmissionNo(1001L);
        assertNull(result.getOrientationId());
        assertNull(result.getJoiningClassId());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // updateApplicationDetails exception branches
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void updateApplicationDetails_genderNotFound_throws() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        dto.setGenderId(99);
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(genderRepo.findById(99)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.updateApplicationDetails(dto));
    }

    @Test
    void updateApplicationDetails_quotaNotFound_throws() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        dto.setQuotaId(99);
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(quotaRepo.findById(99)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.updateApplicationDetails(dto));
    }

    @Test
    void updateApplicationDetails_acdcYearNotFound_throws() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        dto.setAcademicYearId(99);
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(academicYearRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.updateApplicationDetails(dto));
    }

    @Test
    void updateApplicationDetails_campusNotFound_throws() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        dto.setBranchId(99);
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(campusRepo.findById(99)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.updateApplicationDetails(dto));
    }

    @Test
    void updateApplicationDetails_studentTypeNotFound_throws() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        dto.setStudentTypeId(99);
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(studentTypeRepo.findById(99)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.updateApplicationDetails(dto));
    }

    @Test
    void updateApplicationDetails_classNotFound_throws() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        dto.setClassId(99);
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(classRepo.findById(99)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.updateApplicationDetails(dto));
    }

    @Test
    void updateApplicationDetails_admissionTypeNotFound_throws() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        dto.setAppTypeId(99);
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(admissionTypeRepo.findById(99)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.updateApplicationDetails(dto));
    }

    @Test
    void updateApplicationDetails_orientationNotFound_throws() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        dto.setOrientationId(99);
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(orientationRepo.findById(99)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.updateApplicationDetails(dto));
    }

    @Test
    void updateApplicationDetails_districtNotFound_throws() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        AddressDetailsDTO addr = new AddressDetailsDTO();
        addr.setDistrictId(99);
        dto.setAddressDetails(addr);
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(districtRepo.findById(99)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.updateApplicationDetails(dto));
    }

    @Test
    void updateApplicationDetails_mandalNotFound_throws() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        AddressDetailsDTO addr = new AddressDetailsDTO();
        addr.setMandalId(99);
        dto.setAddressDetails(addr);
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(mandalRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.updateApplicationDetails(dto));
    }

    @Test
    void updateApplicationDetails_cityNotFound_throws() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        AddressDetailsDTO addr = new AddressDetailsDTO();
        addr.setCityId(99);
        dto.setAddressDetails(addr);
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(cityRepo.findById(99)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.updateApplicationDetails(dto));
    }

    @Test
    void getSectionsByOrientationId_isActiveNull_returnsEmpty() {
        CmpsOrientation co = new CmpsOrientation();
        co.setIs_active(null);
        when(cmpsOrientationRepo.findByCmpsIdAndOrientationOrientationId(1, 2)).thenReturn(List.of(co));
        assertTrue(service.getSectionsByOrientationId(1, 2).isEmpty());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // createAdmissionAndSale Additional Branches
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void createAdmissionAndSale_appSaleDateNull_success() {
        StudentAdmissionDTO dto = buildAdmissionDTO(2002L);
        dto.setAppSaleDate(null);
        when(distributionRepo.findProDistributionForAdmissionNumber(2002L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(2002L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(2)).thenReturn(Optional.of(status));
        when(academicDetailsRepo.save(any())).thenReturn(student);
        assertNotNull(service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_ifPresentBranches_empty() {
        StudentAdmissionDTO dto = buildAdmissionDTO(2003L);
        dto.setAcademicYearId(99);
        dto.setGenderId(99);
        dto.setAppTypeId(99);
        dto.setStudentTypeId(99);
        dto.setQuotaId(99);
        dto.setOrientationId(99);

        when(distributionRepo.findProDistributionForAdmissionNumber(2003L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(2003L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(2)).thenReturn(Optional.of(status));
        
        when(academicYearRepository.findById(99)).thenReturn(Optional.empty());
        when(genderRepo.findById(99)).thenReturn(Optional.empty());
        when(admissionTypeRepo.findById(99)).thenReturn(Optional.empty());
        when(studentTypeRepo.findById(99)).thenReturn(Optional.empty());
        when(quotaRepo.findById(99)).thenReturn(Optional.empty());
        when(orientationRepo.findById(99)).thenReturn(Optional.empty());
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.createAdmissionAndSale(dto));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // updateApplicationDetails Additional Branches
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void updateApplicationDetails_addressAndOptionalsNull() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        dto.setAppTypeId(1); // Required as no null check
        dto.setAddressDetails(null);
        
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.of(new StudentPersonalDetails()));
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1)).thenReturn(Optional.of(new ParentDetails()));
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.of(new StudentAddress()));
        when(admissionTypeRepo.findById(1)).thenReturn(Optional.of(new AdmissionType()));
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.updateApplicationDetails(dto));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // getApplicationDetailsByAdmissionNo lambda branches
    // ═══════════════════════════════════════════════════════════════════════════
    @Test
    void getApplicationDetailsByAdmissionNo_withFullData() {
        StudentOrientationDetails sod = new StudentOrientationDetails();
        com.application.entity.Orientation orient = new com.application.entity.Orientation();
        orient.setOrientationId(50);
        orient.setOrientation_name("Test Orient");
        sod.setOrientation(orient);
        sod.setStudentClass(studentClass);

        StudentPersonalDetails personal = new StudentPersonalDetails();
        personal.setStud_aadhaar_no(123412341234L);
        personal.setDob(new java.util.Date());

        ParentDetails parent = new ParentDetails();
        parent.setName("Parent Name");
        parent.setMobileNo(9876543210L);

        StudentAddress addr = new StudentAddress();
        addr.setHouse_no("1-2-3");
        addr.setStreet("Main St");
        addr.setArea("Banjara");
        addr.setDistrict(new District());
        addr.setMandal(new Mandal());
        addr.setCity(new City());

        CmpsOrientationBatchFeeView feeView = new CmpsOrientationBatchFeeView();
        feeView.setOrientationFee(1500f);

        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.of(personal));
        when(orientationDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.of(sod));
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1)).thenReturn(Optional.of(parent));
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.of(addr));
        when(cmpsOrientationBatchFeeViewRepo.findSingleBestBatchDetails(50, 1, 1)).thenReturn(Optional.of(feeView));

        ApplicationDetailsDTO result = service.getApplicationDetailsByAdmissionNo(1001L);
        assertEquals(1500f, result.getOrientationFee());
        assertNotNull(result.getParentInfo());
        assertEquals("Parent Name", result.getParentInfo().getFatherName());
        assertEquals(123412341234L, result.getAadharCardNo());
    }

    @Test
    void createAdmission_existingStudent_success() {
        StudentSaleDTO dto = buildSaleDTO(3001L);
        dto.setFatherName("Dad");
        dto.setAddressDetails(new AddressDetailsDTO());

        StudentAcademicDetails existing = new StudentAcademicDetails();
        existing.setStud_adms_id(100);
        existing.setCreated_date(LocalDateTime.now());
        existing.setStatus(new Status());

        when(distributionRepo.findProDistributionForAdmissionNumber(3001L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(3001L, 1)).thenReturn(Optional.of(existing));
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(8)).thenReturn(Optional.of(status));
        when(academicDetailsRepo.save(any())).thenReturn(existing);
        when(personalDetailsRepo.findByStudentAcademicDetails(any())).thenReturn(Optional.empty());
        when(studentOrientationDetailsRepo.findByStudentAcademicDetailsAndIsActive(any())).thenReturn(Optional.empty());
        when(relationTypeRepo.findById(1)).thenReturn(Optional.of(new StudentRelation()));
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(any(), anyInt())).thenReturn(Optional.empty());
        when(addressRepo.findByStudentAcademicDetails(any())).thenReturn(Optional.empty());

        assertNotNull(service.createAdmission(dto));
    }

    @Test
    void createAdmission_noParentNoAddress() {
        StudentSaleDTO dto = buildSaleDTO(3002L);
        dto.setFatherName(null);
        dto.setFatherMobileNo(null);
        dto.setAddressDetails(null);

        when(distributionRepo.findProDistributionForAdmissionNumber(3002L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(3002L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(8)).thenReturn(Optional.of(status));
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.createAdmission(dto));
    }

    @Test
    void createAdmissionAndSale_admissionNumberNull_throws() {
        StudentAdmissionDTO dto = new StudentAdmissionDTO();
        dto.setStudAdmsNo(null);
        assertThrows(IllegalArgumentException.class, () -> service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_distributionEmpty_throws() {
        StudentAdmissionDTO dto = buildAdmissionDTO(4001L);
        when(distributionRepo.findProDistributionForAdmissionNumber(4001L)).thenReturn(new java.util.ArrayList<>());
        assertThrows(EntityNotFoundException.class, () -> service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_proNull_throws() {
        StudentAdmissionDTO dto = buildAdmissionDTO(4002L);
        Distribution dist = new Distribution();
        dist.setIssuedToEmployee(null);
        when(distributionRepo.findProDistributionForAdmissionNumber(4002L)).thenReturn(List.of(dist));
        assertThrows(EntityNotFoundException.class, () -> service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_existingStudent_throws() {
        StudentAdmissionDTO dto = buildAdmissionDTO(4003L);
        when(distributionRepo.findProDistributionForAdmissionNumber(4003L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(4003L, 1)).thenReturn(Optional.of(new StudentAcademicDetails()));
        assertThrows(RuntimeException.class, () -> service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmission_optionalReposEmpty() {
        StudentSaleDTO dto = buildSaleDTO(3003L);
        dto.setGenderId(1);
        dto.setAppTypeId(1);
        dto.setStudentTypeId(1);
        dto.setQuotaId(1);
        
        when(distributionRepo.findProDistributionForAdmissionNumber(3003L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(3003L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(8)).thenReturn(Optional.of(status));
        
        when(genderRepo.findById(1)).thenReturn(Optional.empty());
        when(admissionTypeRepo.findById(1)).thenReturn(Optional.empty());
        when(studentTypeRepo.findById(1)).thenReturn(Optional.empty());
        when(quotaRepo.findById(1)).thenReturn(Optional.empty());
        
        when(academicDetailsRepo.save(any())).thenReturn(student);
        assertNotNull(service.createAdmission(dto));
    }

    @Test
    void getApplicationDetailsWithFee_college_noAdminApp() {
        AppStatusTrackView view = new AppStatusTrackView();
        view.setCmps_id(1);
        view.setCmps_name("Test Campus");
        
        AcademicYear ay = new AcademicYear();
        ay.setAcdcYearId(1);
        
        BalanceTrack bt = new BalanceTrack();
        bt.setAcademicYear(ay);
        
        when(appStatusTrackViewRepository.findByNum(101L)).thenReturn(Optional.of(view));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus)); // COLLEGE
        when(balanceTrackRepository.findActiveBalanceTrackByAppNoRange(101L)).thenReturn(Optional.of(bt));
        when(adminAppRepository.findActiveAdminAppByAppNoAndAcademicYear(101L, 1)).thenReturn(Optional.empty());
        
        assertNotNull(service.getApplicationDetailsWithFee(101L));
    }

    @Test
    void createAdmissionAndSale_withDDAndCheque_success() {
        StudentAdmissionDTO dto = buildAdmissionDTO(5001L);
        PaymentDetailsDTO payment = new PaymentDetailsDTO();
        payment.setAmount(100.0f);
        payment.setCreatedBy(1);
        payment.setPaymentModeId(2); // DD
        payment.setOrganisationId(1);
        payment.setCity("City");
        payment.setBank("Bank");
        payment.setBranch("Branch");
        dto.setPaymentDetails(payment);
        dto.setAddressDetails(new AddressDetailsDTO());
        dto.getAddressDetails().setPincode(500001);
        dto.getAddressDetails().setStateId(1);
        dto.getAddressDetails().setCityId(1);
        dto.getAddressDetails().setMandalId(1);
        dto.getAddressDetails().setDistrictId(1);

        when(distributionRepo.findProDistributionForAdmissionNumber(5001L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(5001L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(2)).thenReturn(Optional.of(status));
        when(academicDetailsRepo.save(any())).thenReturn(student);
        when(paymentModeRepo.findById(2)).thenReturn(Optional.of(new PaymentMode()));
        when(paymentDetailsRepo.save(any())).thenReturn(new PaymentDetails());
        when(stateRepo.findById(1)).thenReturn(Optional.of(new State()));
        when(cityRepo.findById(1)).thenReturn(Optional.of(new City()));
        when(mandalRepo.findById(1)).thenReturn(Optional.of(new Mandal()));
        when(districtRepo.findById(1)).thenReturn(Optional.of(new District()));

        assertNotNull(service.createAdmissionAndSale(dto));

        // Now test Cheque
        dto.getPaymentDetails().setPaymentModeId(3); // Cheque
        when(paymentModeRepo.findById(3)).thenReturn(Optional.of(new PaymentMode()));
        assertNotNull(service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_nullPayment_success() {
        StudentAdmissionDTO dto = buildAdmissionDTO(5002L);
        dto.setPaymentDetails(null);
        when(distributionRepo.findProDistributionForAdmissionNumber(5002L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(5002L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(2)).thenReturn(Optional.of(status));
        when(academicDetailsRepo.save(any())).thenReturn(student);
        assertNotNull(service.createAdmissionAndSale(dto));
    }

    @Test
    void updateApplicationDetails_allFields_success() {
        StudentSaleDTO dto = new StudentSaleDTO();
        dto.setStudAdmsNo(1001L);
        dto.setFirstName("New");
        dto.setLastName("Name");
        dto.setApaarNo("123");
        dto.setProReceiptNo(456L);
        dto.setGenderId(1);
        dto.setQuotaId(1);
        dto.setAcademicYearId(1);
        dto.setBranchId(1);
        dto.setStudentTypeId(1);
        dto.setClassId(1);
        dto.setAppTypeId(1);
        dto.setOrientationId(1);
        dto.setUpdatedBy(1);
        dto.setDob(new java.util.Date());
        dto.setAadharCardNo(123456789L);
        dto.setFatherName("Dad");
        dto.setFatherMobileNo(9876543210L);
        AddressDetailsDTO addr = new AddressDetailsDTO();
        addr.setDoorNo("1");
        addr.setStreet("S");
        addr.setLandmark("L");
        addr.setArea("A");
        addr.setPincode(123);
        addr.setDistrictId(1);
        addr.setMandalId(1);
        addr.setCityId(1);
        dto.setAddressDetails(addr);

        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(student));
        when(personalDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.of(new StudentPersonalDetails()));
        when(parentDetailsRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(student, 1)).thenReturn(Optional.of(new ParentDetails()));
        when(addressRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.of(new StudentAddress()));
        
        when(genderRepo.findById(1)).thenReturn(Optional.of(new Gender()));
        when(quotaRepo.findById(1)).thenReturn(Optional.of(new Quota()));
        when(academicYearRepository.findById(1)).thenReturn(Optional.of(new AcademicYear()));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studentTypeRepo.findById(1)).thenReturn(Optional.of(new StudentType()));
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(admissionTypeRepo.findById(1)).thenReturn(Optional.of(new AdmissionType()));
        when(orientationRepo.findById(1)).thenReturn(Optional.of(new com.application.entity.Orientation()));
        when(districtRepo.findById(1)).thenReturn(Optional.of(new District()));
        when(mandalRepository.findById(1)).thenReturn(Optional.of(new Mandal()));
        when(cityRepo.findById(1)).thenReturn(Optional.of(new City()));
        when(orientationDetailsRepo.findByStudentAcademicDetails(student)).thenReturn(Optional.of(new StudentOrientationDetails()));
        when(studentOrientationDetailsRepo.findByStudentAcademicDetailsAndIsActive(student)).thenReturn(Optional.of(new StudentOrientationDetails()));
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.updateApplicationDetails(dto));
    }

    @Test
    void createAdmissionAndSale_minimalFields_success() {
        StudentAdmissionDTO dto = new StudentAdmissionDTO();
        dto.setStudAdmsNo(6001L);
        dto.setFirstName("Min");
        dto.setClassId(1);
        dto.setBranchId(1);
        dto.setCreatedBy(1);

        when(distributionRepo.findProDistributionForAdmissionNumber(6001L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(6001L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(2)).thenReturn(Optional.of(status));
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_fatherOnly_success() {
        StudentAdmissionDTO dto = buildAdmissionDTO(6002L);
        dto.setFatherName("Only Dad");
        dto.setFatherMobileNo(null);
        
        when(distributionRepo.findProDistributionForAdmissionNumber(6002L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(6002L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(2)).thenReturn(Optional.of(status));
        when(relationTypeRepo.findById(1)).thenReturn(Optional.of(new StudentRelation()));
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.createAdmissionAndSale(dto));
        
        // Mobile only
        dto.setStudAdmsNo(6003L);
        dto.setFatherName(null);
        dto.setFatherMobileNo(9998887776L);
        when(distributionRepo.findProDistributionForAdmissionNumber(6003L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(6003L, 1)).thenReturn(Optional.empty());
        assertNotNull(service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_partialAddress_success() {
        StudentAdmissionDTO dto = buildAdmissionDTO(6004L);
        dto.setCreatedBy(1);
        AddressDetailsDTO addr = new AddressDetailsDTO();
        addr.setCreatedBy(1);
        addr.setPincode(123);
        // rest null
        dto.setAddressDetails(addr);

        when(distributionRepo.findProDistributionForAdmissionNumber(6004L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(6004L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(2)).thenReturn(Optional.of(status));
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.createAdmissionAndSale(dto));
    }

    @Test
    void createAdmissionAndSale_partialPayment_success() {
        StudentAdmissionDTO dto = buildAdmissionDTO(6005L);
        PaymentDetailsDTO pay = new PaymentDetailsDTO();
        pay.setAmount(50.0f);
        pay.setCreatedBy(1);
        pay.setPaymentModeId(null); // mode null
        dto.setPaymentDetails(pay);

        when(distributionRepo.findProDistributionForAdmissionNumber(6005L)).thenReturn(List.of(distribution));
        when(academicDetailsRepo.findByStudAdmsNoAndIs_active(6005L, 1)).thenReturn(Optional.empty());
        when(classRepo.findById(1)).thenReturn(Optional.of(studentClass));
        when(campusRepo.findById(1)).thenReturn(Optional.of(campus));
        when(studyTypeRepo.findById(1)).thenReturn(Optional.of(studyType));
        when(statusRepo.findById(2)).thenReturn(Optional.of(status));
        when(academicDetailsRepo.save(any())).thenReturn(student);

        assertNotNull(service.createAdmissionAndSale(dto));
    }
}
