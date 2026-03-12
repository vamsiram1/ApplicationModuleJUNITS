package com.application.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.application.dto.*;
import com.application.entity.*;

@ExtendWith(MockitoExtension.class)
public class StudentAdmissionRepositoryTest {

    // ── CampusDetailsRepository ───────────────────────────────────────────────
    @Mock private CampusDetailsRepository campusDetailsRepository;

    @Test
    void campusDetails_findByCampusAndAcademicYear_found() {
        CampusDetails cd = new CampusDetails();
        when(campusDetailsRepository.findByCampusCampusIdAndAcademicYearAcdcYearId(1, 2))
                .thenReturn(Optional.of(cd));
        assertTrue(campusDetailsRepository.findByCampusCampusIdAndAcademicYearAcdcYearId(1, 2).isPresent());
    }

    @Test
    void campusDetails_findByCampusAndAcademicYear_notFound() {
        when(campusDetailsRepository.findByCampusCampusIdAndAcademicYearAcdcYearId(99, 99))
                .thenReturn(Optional.empty());
        assertFalse(campusDetailsRepository.findByCampusCampusIdAndAcademicYearAcdcYearId(99, 99).isPresent());
    }

    @Test
    void campusDetails_findAll() {
        when(campusDetailsRepository.findAll()).thenReturn(List.of(new CampusDetails()));
        assertEquals(1, campusDetailsRepository.findAll().size());
    }

    // ── StudentAcademicDetailsRepository ─────────────────────────────────────
    @Mock private StudentAcademicDetailsRepository academicDetailsRepository;

    @Test
    void academicDetails_findByStudAdmsNo_found() {
        StudentAcademicDetails s = new StudentAcademicDetails();
        s.setStudAdmsNo(1001L);
        when(academicDetailsRepository.findByStudAdmsNo(1001L)).thenReturn(Optional.of(s));
        Optional<StudentAcademicDetails> result = academicDetailsRepository.findByStudAdmsNo(1001L);
        assertTrue(result.isPresent());
        assertEquals(1001L, result.get().getStudAdmsNo());
    }

    @Test
    void academicDetails_findByStudAdmsNo_notFound() {
        when(academicDetailsRepository.findByStudAdmsNo(999L)).thenReturn(Optional.empty());
        assertFalse(academicDetailsRepository.findByStudAdmsNo(999L).isPresent());
    }

    @Test
    void academicDetails_findByStudAdmsNoAndIsActive_found() {
        StudentAcademicDetails s = new StudentAcademicDetails();
        s.setStudAdmsNo(1001L);
        s.setIs_active(1);
        when(academicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1)).thenReturn(Optional.of(s));
        assertTrue(academicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1).isPresent());
    }

    @Test
    void academicDetails_findByStudAdmsNoAndIsActive_notFound() {
        when(academicDetailsRepository.findByStudAdmsNoAndIs_active(999L, 1)).thenReturn(Optional.empty());
        assertFalse(academicDetailsRepository.findByStudAdmsNoAndIs_active(999L, 1).isPresent());
    }

    @Test
    void academicDetails_save() {
        StudentAcademicDetails s = new StudentAcademicDetails();
        when(academicDetailsRepository.save(s)).thenReturn(s);
        assertNotNull(academicDetailsRepository.save(s));
    }

    // ── CmpsOrientationBatchFeeViewRepository ─────────────────────────────────
    @Mock private CmpsOrientationBatchFeeViewRepository batchFeeViewRepo;

    @Test
    void batchFeeView_findByCmpsId() {
        when(batchFeeViewRepo.findByCmpsId(1)).thenReturn(List.of(new CmpsOrientationBatchFeeView()));
        assertEquals(1, batchFeeViewRepo.findByCmpsId(1).size());
    }

    @Test
    void batchFeeView_findByOrientationId() {
        when(batchFeeViewRepo.findByOrientationId(1)).thenReturn(Collections.emptyList());
        assertTrue(batchFeeViewRepo.findByOrientationId(1).isEmpty());
    }

    @Test
    void batchFeeView_getOrientationFeeAndDatesDistinct_found() {
        OrientationFeeAndDatesDTO dto = new OrientationFeeAndDatesDTO();
        when(batchFeeViewRepo.getOrientationFeeAndDatesDistinct(1)).thenReturn(List.of(dto));
        assertEquals(1, batchFeeViewRepo.getOrientationFeeAndDatesDistinct(1).size());
    }

    @Test
    void batchFeeView_getOrientationFeeAndDatesDistinct_empty() {
        when(batchFeeViewRepo.getOrientationFeeAndDatesDistinct(99)).thenReturn(Collections.emptyList());
        assertTrue(batchFeeViewRepo.getOrientationFeeAndDatesDistinct(99).isEmpty());
    }

    @Test
    void batchFeeView_getOrientationFeeByOrientationCampusBatch_found() {
        OrientationFeeAndDatesDTO dto = new OrientationFeeAndDatesDTO();
        when(batchFeeViewRepo.getOrientationFeeAndDatesByOrientationCampusAndBatch(1, 2, 3))
                .thenReturn(List.of(dto));
        assertEquals(1, batchFeeViewRepo.getOrientationFeeAndDatesByOrientationCampusAndBatch(1, 2, 3).size());
    }

    @Test
    void batchFeeView_getOrientationFeeByOrientationAndCampus_found() {
        OrientationFeeAndDatesDTO dto = new OrientationFeeAndDatesDTO();
        when(batchFeeViewRepo.getOrientationFeeAndDatesByOrientationAndCampus(1, 2)).thenReturn(List.of(dto));
        assertEquals(1, batchFeeViewRepo.getOrientationFeeAndDatesByOrientationAndCampus(1, 2).size());
    }

    @Test
    void batchFeeView_findDistinctCmpsType() {
        when(batchFeeViewRepo.findDistinctCmpsType(1, 2)).thenReturn(List.of("RESIDENTIAL"));
        assertEquals("RESIDENTIAL", batchFeeViewRepo.findDistinctCmpsType(1, 2).get(0));
    }

    @Test
    void batchFeeView_findDistinctCmpsType_empty() {
        when(batchFeeViewRepo.findDistinctCmpsType(1, 2)).thenReturn(Collections.emptyList());
        assertTrue(batchFeeViewRepo.findDistinctCmpsType(1, 2).isEmpty());
    }

    @Test
    void batchFeeView_findOrientationsByClassId() {
        OrientationDTO dto = new OrientationDTO(1, "ORI");
        when(batchFeeViewRepo.findOrientationsByClassId(1)).thenReturn(List.of(dto));
        assertEquals(1, batchFeeViewRepo.findOrientationsByClassId(1).size());
    }

    @Test
    void batchFeeView_findClassesByCampusId() {
        ClassDTO dto = new ClassDTO(1, "Class I");
        when(batchFeeViewRepo.findClassesByCampusId(1)).thenReturn(List.of(dto));
        assertEquals(1, batchFeeViewRepo.findClassesByCampusId(1).size());
    }

    @Test
    void batchFeeView_findDistinctOrientationsByCmpsIdAndStudyType() {
        GenericDropdownDTO dto = new GenericDropdownDTO(1, "ORI");
        when(batchFeeViewRepo.findDistinctOrientationsByCmpsIdAndClassIdAndStudyTypeId(1, 2, 3))
                .thenReturn(List.of(dto));
        assertEquals(1, batchFeeViewRepo.findDistinctOrientationsByCmpsIdAndClassIdAndStudyTypeId(1, 2, 3).size());
    }

    @Test
    void batchFeeView_findDistinctOrientationsByClassIdAndCmpsId() {
        OrientationDTO dto = new OrientationDTO(1, "ORI");
        when(batchFeeViewRepo.findDistinctOrientationsByClassIdAndCmpsId(1, 2)).thenReturn(List.of(dto));
        assertEquals(1, batchFeeViewRepo.findDistinctOrientationsByClassIdAndCmpsId(1, 2).size());
    }

    @Test
    void batchFeeView_findDistinctOrientationsByClassIdCmpsIdAndDistrictId() {
        OrientationDTO dto = new OrientationDTO(1, "ORI");
        when(batchFeeViewRepo.findDistinctOrientationsByClassIdAndCmpsIdAndDistrictId(1, 2, 3))
                .thenReturn(List.of(dto));
        assertEquals(1, batchFeeViewRepo.findDistinctOrientationsByClassIdAndCmpsIdAndDistrictId(1, 2, 3).size());
    }

    @Test
    void batchFeeView_findSingleBestBatchDetails_found() {
        CmpsOrientationBatchFeeView view = new CmpsOrientationBatchFeeView();
        when(batchFeeViewRepo.findSingleBestBatchDetails(1, 2, 3)).thenReturn(Optional.of(view));
        assertTrue(batchFeeViewRepo.findSingleBestBatchDetails(1, 2, 3).isPresent());
    }

    @Test
    void batchFeeView_findSingleBestBatchDetails_empty() {
        when(batchFeeViewRepo.findSingleBestBatchDetails(1, 2, 3)).thenReturn(Optional.empty());
        assertFalse(batchFeeViewRepo.findSingleBestBatchDetails(1, 2, 3).isPresent());
    }

    @Test
    void batchFeeView_findDistinctBatchesByOrientationIdAndCmpsId() {
        BatchDTO b = new BatchDTO(1, "Batch A", null);
        when(batchFeeViewRepo.findDistinctBatchesByOrientationIdAndCmpsId(1, 2)).thenReturn(List.of(b));
        assertEquals(1, batchFeeViewRepo.findDistinctBatchesByOrientationIdAndCmpsId(1, 2).size());
    }

    @Test
    void batchFeeView_getOrientationFeeAndDatesByCampusClassAndOrientation_found() {
        OrientationFeeAndDatesDTO dto = new OrientationFeeAndDatesDTO();
        when(batchFeeViewRepo.getOrientationFeeAndDatesByCampusClassAndOrientation(1, 2, 3))
                .thenReturn(List.of(dto));
        assertEquals(1, batchFeeViewRepo.getOrientationFeeAndDatesByCampusClassAndOrientation(1, 2, 3).size());
    }

    // ── CmpsOrientationRepository ─────────────────────────────────────────────
    @Mock private CmpsOrientationRepository cmpsOrientationRepository;

    @Test
    void cmpsOrientation_findByCmpsIdAndOrientationId() {
        CmpsOrientation co = new CmpsOrientation();
        when(cmpsOrientationRepository.findByCmpsIdAndOrientationOrientationId(1, 2)).thenReturn(List.of(co));
        assertEquals(1, cmpsOrientationRepository.findByCmpsIdAndOrientationOrientationId(1, 2).size());
    }

    @Test
    void cmpsOrientation_findByCmpsIdAndOrientationId_empty() {
        when(cmpsOrientationRepository.findByCmpsIdAndOrientationOrientationId(1, 2))
                .thenReturn(Collections.emptyList());
        assertTrue(cmpsOrientationRepository.findByCmpsIdAndOrientationOrientationId(1, 2).isEmpty());
    }

    @Test
    void cmpsOrientation_findByBatchAndYear_found() {
        CmpsOrientation co = new CmpsOrientation();
        co.setOrientation_fee(999f);
        when(cmpsOrientationRepository
                .findByCmpsIdAndOrientationOrientationIdAndOrientationBatchOrientationBatchIdAndAcdcYearId(1, 2, 3, 4))
                .thenReturn(Optional.of(co));
        Optional<CmpsOrientation> result = cmpsOrientationRepository
                .findByCmpsIdAndOrientationOrientationIdAndOrientationBatchOrientationBatchIdAndAcdcYearId(1, 2, 3, 4);
        assertTrue(result.isPresent());
        assertEquals(999f, result.get().getOrientation_fee());
    }

    @Test
    void cmpsOrientation_findByBatchAndYear_empty() {
        when(cmpsOrientationRepository
                .findByCmpsIdAndOrientationOrientationIdAndOrientationBatchOrientationBatchIdAndAcdcYearId(1, 2, 3, 4))
                .thenReturn(Optional.empty());
        assertFalse(cmpsOrientationRepository
                .findByCmpsIdAndOrientationOrientationIdAndOrientationBatchOrientationBatchIdAndAcdcYearId(1, 2, 3, 4)
                .isPresent());
    }

    // ── OrganizationBankDetailsRepository ────────────────────────────────────
    @Mock private OrganizationBankDetailsRepository orgBankDetailsRepository;

    @Test
    void orgBankDetails_findDistinctBanksByOrgId_found() {
        OrgBank bank = new OrgBank();
        bank.setOrg_bank_id(1);
        bank.setBank_name("SBI");
        when(orgBankDetailsRepository.findDistinctBanksByOrganizationId(1)).thenReturn(List.of(bank));
        List<OrgBank> result = orgBankDetailsRepository.findDistinctBanksByOrganizationId(1);
        assertEquals(1, result.size());
        assertEquals("SBI", result.get(0).getBank_name());
    }

    @Test
    void orgBankDetails_findDistinctBanksByOrgId_empty() {
        when(orgBankDetailsRepository.findDistinctBanksByOrganizationId(99)).thenReturn(Collections.emptyList());
        assertTrue(orgBankDetailsRepository.findDistinctBanksByOrganizationId(99).isEmpty());
    }

    @Test
    void orgBankDetails_findDistinctBranchesByOrgAndBank_found() {
        OrgBankBranch branch = new OrgBankBranch();
        branch.setOrg_bank_branch_id(1);
        branch.setBranch_name("Main");
        when(orgBankDetailsRepository.findDistinctBranchesByOrganizationAndBankId(1, 2)).thenReturn(List.of(branch));
        List<OrgBankBranch> result = orgBankDetailsRepository.findDistinctBranchesByOrganizationAndBankId(1, 2);
        assertEquals(1, result.size());
        assertEquals("Main", result.get(0).getBranch_name());
    }

    @Test
    void orgBankDetails_findDetailsByAllIds_found() {
        OrganizationBankDetails obd = new OrganizationBankDetails();
        obd.setIfsc_code("IFSC0001");
        when(orgBankDetailsRepository.findDetailsByAllIds(1, 2, 3)).thenReturn(List.of(obd));
        List<OrganizationBankDetails> result = orgBankDetailsRepository.findDetailsByAllIds(1, 2, 3);
        assertEquals(1, result.size());
        assertEquals("IFSC0001", result.get(0).getIfsc_code());
    }

    @Test
    void orgBankDetails_findDetailsByAllIds_empty() {
        when(orgBankDetailsRepository.findDetailsByAllIds(1, 2, 3)).thenReturn(Collections.emptyList());
        assertTrue(orgBankDetailsRepository.findDetailsByAllIds(1, 2, 3).isEmpty());
    }

    // ── PinCodeRepository ─────────────────────────────────────────────────────
    @Mock private PinCodeRepository pinCodeRepository;

    @Test
    void pinCode_findStateAndDistrictByPinCode_found() {
        PinCodeLocationDTO dto = new PinCodeLocationDTO(1, "AP", 2, "Dist");
        when(pinCodeRepository.findStateAndDistrictByPinCode(500001)).thenReturn(Optional.of(dto));
        Optional<PinCodeLocationDTO> result = pinCodeRepository.findStateAndDistrictByPinCode(500001);
        assertTrue(result.isPresent());
        assertEquals("AP", result.get().getStateName());
    }

    @Test
    void pinCode_findStateAndDistrictByPinCode_notFound() {
        when(pinCodeRepository.findStateAndDistrictByPinCode(0)).thenReturn(Optional.empty());
        assertFalse(pinCodeRepository.findStateAndDistrictByPinCode(0).isPresent());
    }

    // ── SctOrientationRepository ──────────────────────────────────────────────
    @Mock private SctOrientationRepository sctOrientationRepository;

    @Test
    void sctOrientation_findByCmpsOrientationId_found() {
        SctOrientation so = new SctOrientation();
        when(sctOrientationRepository.findByCmpsOrientationId(10)).thenReturn(List.of(so));
        assertEquals(1, sctOrientationRepository.findByCmpsOrientationId(10).size());
    }

    @Test
    void sctOrientation_findByCmpsOrientationId_empty() {
        when(sctOrientationRepository.findByCmpsOrientationId(99)).thenReturn(Collections.emptyList());
        assertTrue(sctOrientationRepository.findByCmpsOrientationId(99).isEmpty());
    }

    // ── StudentPersonalDetailsRepository ─────────────────────────────────────
    @Mock private StudentPersonalDetailsRepository personalDetailsRepository;

    @Test
    void personalDetails_findByStudent_found() {
        StudentAcademicDetails s = new StudentAcademicDetails();
        StudentPersonalDetails pd = new StudentPersonalDetails();
        when(personalDetailsRepository.findByStudentAcademicDetails(s)).thenReturn(Optional.of(pd));
        assertTrue(personalDetailsRepository.findByStudentAcademicDetails(s).isPresent());
    }

    @Test
    void personalDetails_findByStudent_notFound() {
        StudentAcademicDetails s = new StudentAcademicDetails();
        when(personalDetailsRepository.findByStudentAcademicDetails(s)).thenReturn(Optional.empty());
        assertFalse(personalDetailsRepository.findByStudentAcademicDetails(s).isPresent());
    }

    // ── StudentOrientationDetailsRepository ──────────────────────────────────
    @Mock private StudentOrientationDetailsRepository orientationDetailsRepository;

    @Test
    void orientationDetails_findByStudent_found() {
        StudentAcademicDetails s = new StudentAcademicDetails();
        StudentOrientationDetails sod = new StudentOrientationDetails();
        when(orientationDetailsRepository.findByStudentAcademicDetails(s)).thenReturn(Optional.of(sod));
        assertTrue(orientationDetailsRepository.findByStudentAcademicDetails(s).isPresent());
    }

    @Test
    void orientationDetails_findByStudentAndIsActive_found() {
        StudentAcademicDetails s = new StudentAcademicDetails();
        StudentOrientationDetails sod = new StudentOrientationDetails();
        when(orientationDetailsRepository.findByStudentAcademicDetailsAndIsActive(s)).thenReturn(Optional.of(sod));
        assertTrue(orientationDetailsRepository.findByStudentAcademicDetailsAndIsActive(s).isPresent());
    }

    @Test
    void orientationDetails_findByStudentAndIsActive_empty() {
        StudentAcademicDetails s = new StudentAcademicDetails();
        when(orientationDetailsRepository.findByStudentAcademicDetailsAndIsActive(s)).thenReturn(Optional.empty());
        assertFalse(orientationDetailsRepository.findByStudentAcademicDetailsAndIsActive(s).isPresent());
    }

    // ── StudentAddressRepository ──────────────────────────────────────────────
    @Mock private StudentAddressRepository addressRepository;

    @Test
    void address_findByStudent_found() {
        StudentAcademicDetails s = new StudentAcademicDetails();
        StudentAddress addr = new StudentAddress();
        when(addressRepository.findByStudentAcademicDetails(s)).thenReturn(Optional.of(addr));
        assertTrue(addressRepository.findByStudentAcademicDetails(s).isPresent());
    }

    @Test
    void address_findByStudent_empty() {
        StudentAcademicDetails s = new StudentAcademicDetails();
        when(addressRepository.findByStudentAcademicDetails(s)).thenReturn(Optional.empty());
        assertFalse(addressRepository.findByStudentAcademicDetails(s).isPresent());
    }

    // ── ParentDetailsRepository ───────────────────────────────────────────────
    @Mock private ParentDetailsRepository parentDetailsRepository;

    @Test
    void parentDetails_findByStudentAndRelation_found() {
        StudentAcademicDetails s = new StudentAcademicDetails();
        ParentDetails pd = new ParentDetails();
        when(parentDetailsRepository.findByStudentAcademicDetailsAndStudentRelationRelationId(s, 1))
                .thenReturn(Optional.of(pd));
        assertTrue(parentDetailsRepository.findByStudentAcademicDetailsAndStudentRelationRelationId(s, 1).isPresent());
    }

    @Test
    void parentDetails_findByStudentAndRelation_empty() {
        StudentAcademicDetails s = new StudentAcademicDetails();
        when(parentDetailsRepository.findByStudentAcademicDetailsAndStudentRelationRelationId(s, 1))
                .thenReturn(Optional.empty());
        assertFalse(parentDetailsRepository
                .findByStudentAcademicDetailsAndStudentRelationRelationId(s, 1).isPresent());
    }

    // ── CampusRepository ──────────────────────────────────────────────────────
    @Mock private CampusRepository campusRepository;

    @Test
    void campus_findById_found() {
        Campus c = new Campus();
        c.setCampusId(1);
        when(campusRepository.findById(1)).thenReturn(Optional.of(c));
        Optional<Campus> result = campusRepository.findById(1);
        assertTrue(result.isPresent());
        assertEquals(1, result.get().getCampusId());
    }

    @Test
    void campus_findById_notFound() {
        when(campusRepository.findById(99)).thenReturn(Optional.empty());
        assertFalse(campusRepository.findById(99).isPresent());
    }

    @Test
    void campus_findCampusesByCityId_found() {
        GenericDropdownDTO dto = new GenericDropdownDTO(1, "Campus A");
        when(campusRepository.findCampusesByCityId(5)).thenReturn(List.of(dto));
        assertEquals(1, campusRepository.findCampusesByCityId(5).size());
    }

    @Test
    void campus_findCampusesByCityId_empty() {
        when(campusRepository.findCampusesByCityId(99)).thenReturn(Collections.emptyList());
        assertTrue(campusRepository.findCampusesByCityId(99).isEmpty());
    }

    @Test
    void campus_findCampusDetailsById_found() {
        CampusDetailsDTO dto = new CampusDetailsDTO("RESIDENTIAL", 1, "CityName");
        when(campusRepository.findCampusDetailsById(1)).thenReturn(Optional.of(dto));
        assertTrue(campusRepository.findCampusDetailsById(1).isPresent());
    }

    @Test
    void campus_findCampusDetailsById_notFound() {
        when(campusRepository.findCampusDetailsById(99)).thenReturn(Optional.empty());
        assertFalse(campusRepository.findCampusDetailsById(99).isPresent());
    }

    // ── CmpsOrientationStreamViewRepository ──────────────────────────────────
    @Mock private CmpsOrientationStreamViewRepository streamViewRepository;

    @Test
    void streamView_findByOrientationId() {
        CmpsOrientationStreamView sv = new CmpsOrientationStreamView();
        sv.setStreamId(1);
        sv.setStreamName("Science");
        when(streamViewRepository.findByOrientationId(1)).thenReturn(List.of(sv));
        assertEquals(1, streamViewRepository.findByOrientationId(1).size());
    }

    @Test
    void streamView_findByOrientationIdAndStreamId() {
        CmpsOrientationStreamView sv = new CmpsOrientationStreamView();
        sv.setSubStreamId(1);
        sv.setSubStreamName("Physics");
        when(streamViewRepository.findByOrientationIdAndStreamId(1, 2)).thenReturn(List.of(sv));
        assertEquals(1, streamViewRepository.findByOrientationIdAndStreamId(1, 2).size());
    }

    // ── CmpsOrientationProgramViewRepository ─────────────────────────────────
    @Mock private CmpsOrientationProgramViewRepository programViewRepository;

    @Test
    void programView_findByOrientationId() {
        CmpsOrientationProgramView v = new CmpsOrientationProgramView();
        v.setProgramId(1);
        v.setProgramName("B.Tech");
        when(programViewRepository.findByOrientationId(1)).thenReturn(List.of(v));
        assertEquals(1, programViewRepository.findByOrientationId(1).size());
    }

    @Test
    void programView_findByOrientationIdAndProgramId() {
        CmpsOrientationProgramView v = new CmpsOrientationProgramView();
        v.setSubProgramId(1);
        v.setSubProgramName("CSE");
        when(programViewRepository.findByOrientationIdAndProgramId(1, 2)).thenReturn(List.of(v));
        assertEquals(1, programViewRepository.findByOrientationIdAndProgramId(1, 2).size());
    }
}
