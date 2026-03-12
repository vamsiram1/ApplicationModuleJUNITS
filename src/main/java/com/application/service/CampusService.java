package com.application.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.application.dto.AppNumberRangeDTO;
import com.application.dto.DgmToCampusFormDTO;
import com.application.dto.GenericDropdownDTO;
import com.application.entity.AdminApp;
import com.application.entity.BalanceTrack;
import com.application.entity.Campus;
import com.application.entity.CampusProView;
import com.application.entity.Distribution;
import com.application.entity.District;
import com.application.entity.UserAdminView;
import com.application.repository.AcademicYearRepository;
import com.application.repository.AdminAppRepository;
import com.application.repository.AppIssuedTypeRepository;
import com.application.repository.BalanceTrackRepository;
import com.application.repository.CampaignRepository;
import com.application.repository.CampusProViewRepository;
import com.application.repository.CampusRepository;
import com.application.repository.CityRepository;
import com.application.repository.DgmRepository;
import com.application.repository.DistributionRepository;
import com.application.repository.DistrictRepository;
import com.application.repository.EmployeeRepository;
import com.application.repository.StateRepository;
import com.application.repository.UserAdminViewRepository;
import com.application.repository.ZonalAccountantRepository;
import com.application.repository.AppStatusTrackViewRepository;
import com.application.entity.AppStatusTrackView;

import lombok.NonNull;

@Service
public class CampusService {

    private final AcademicYearRepository academicYearRepository;
    private final StateRepository stateRepository;
    private final DistrictRepository districtRepository;
    private final CityRepository cityRepository;
    private final CampusRepository campusRepository;
    private final CampaignRepository campaignRepository;
    private final AppIssuedTypeRepository appIssuedTypeRepository;
    private final DistributionRepository distributionRepository;
    private final EmployeeRepository employeeRepository;
    private final BalanceTrackRepository balanceTrackRepository;
    private final CampusProViewRepository campusProViewRepository;

    @Autowired
    UserAdminViewRepository userAdminViewRepository;

    @Autowired
    private AdminAppRepository adminAppRepository;

    @Autowired
    private ZonalAccountantRepository zonalAccountantRepository;

    @Autowired
    private DgmRepository dgmRepository;

    @Autowired
    private AppStatusTrackViewRepository appStatusTrackViewRepository;

    public CampusService(AcademicYearRepository academicYearRepository, StateRepository stateRepository,
            DistrictRepository districtRepository, CityRepository cityRepository, CampusRepository campusRepository,
            CampaignRepository campaignRepository, AppIssuedTypeRepository appIssuedTypeRepository,
            DistributionRepository distributionRepository, EmployeeRepository employeeRepository,
            BalanceTrackRepository balanceTrackRepository, CampusProViewRepository campusProViewRepository) {
        this.academicYearRepository = academicYearRepository;
        this.stateRepository = stateRepository;
        this.districtRepository = districtRepository;
        this.cityRepository = cityRepository;
        this.campusRepository = campusRepository;
        this.campaignRepository = campaignRepository;
        this.appIssuedTypeRepository = appIssuedTypeRepository;
        this.distributionRepository = distributionRepository;
        this.employeeRepository = employeeRepository;
        this.balanceTrackRepository = balanceTrackRepository;
        this.campusProViewRepository = campusProViewRepository;
    }

    // --- Dropdowns & Helpers with caching ---
    @Cacheable("academicYears")
    public List<GenericDropdownDTO> getAllAcademicYears() {
        return academicYearRepository.findAll().stream()
                .map(y -> new GenericDropdownDTO(y.getAcdcYearId(), y.getAcademicYear())).collect(Collectors.toList());
    }

    @Cacheable("states")
    public List<GenericDropdownDTO> getAllStates() {
        return stateRepository.findAll().stream().map(s -> new GenericDropdownDTO(s.getStateId(), s.getStateName()))
                .collect(Collectors.toList());
    }

    @Cacheable("districts")
    public List<District> getAllDistricts() {
        return districtRepository.findAll();
    }

    @Cacheable(cacheNames = "districtsByState", key = "#stateId")
    public List<GenericDropdownDTO> getDistrictsByStateId(int stateId) {
        return districtRepository.findByStateStateId(stateId).stream()
                .map(d -> new GenericDropdownDTO(d.getDistrictId(), d.getDistrictName())).collect(Collectors.toList());
    }

    @Cacheable(cacheNames = "citiesByDistrict", key = "#districtId")
    public List<GenericDropdownDTO> getCitiesByDistrictId(int districtId) {
        return getCitiesByDistrictId(districtId, null);
    }

    public List<GenericDropdownDTO> getCitiesByDistrictId(int districtId, String category) {
        final int ACTIVE_STATUS = 1;
        List<GenericDropdownDTO> cities = cityRepository.findByDistrictDistrictIdAndStatus(districtId, ACTIVE_STATUS)
                .stream()
                .map(c -> new GenericDropdownDTO(c.getCityId(), c.getCityName())).collect(Collectors.toList());

        // Apply category filter if provided (case-insensitive)
        if (category != null && !category.trim().isEmpty()) {
            String categoryLower = category.trim().toLowerCase();

            cities = cities.stream()
                    .filter(city -> {
                        // Get all active campuses for this city
                        List<Campus> campuses = campusRepository.findByCityCityId(city.getId());

                        // Check if any campus matches the category
                        return campuses.stream()
                                .anyMatch(campus -> {
                                    if (campus.getBusinessType() == null) {
                                        return false;
                                    }

                                    String businessTypeName = campus.getBusinessType()
                                            .getBusinessTypeName().toLowerCase();

                                    // Case-insensitive category matching
                                    if (categoryLower.equals("school")) {
                                        return businessTypeName.contains("school");
                                    } else if (categoryLower.equals("college")) {
                                        return businessTypeName.contains("college");
                                    }
                                    // If category doesn't match known types, return true (no filter)
                                    return true;
                                });
                    })
                    .collect(Collectors.toList());
        }

        return cities;
    }

    @Cacheable(cacheNames = "campusesByCity", key = "#cityId")
    public List<GenericDropdownDTO> getCampusesByCityId(int cityId) {
        return campusRepository.findByCityCityId(cityId).stream()
                .map(c -> new GenericDropdownDTO(c.getCampusId(), c.getCampusName())).collect(Collectors.toList());
    }

    @Cacheable("campaignAreas")
    public List<GenericDropdownDTO> getAllCampaignAreas() {
        return campaignRepository.findAll().stream()
                .map(c -> new GenericDropdownDTO(c.getCampaignId(), c.getAreaName())).collect(Collectors.toList());
    }

    @Cacheable(cacheNames = "prosByCampus", key = "#campusId")
    public List<GenericDropdownDTO> getProsByCampusId(int campusId) {
        List<Integer> employeeIds = campusProViewRepository.findByCampusId(campusId).stream()
                .map(CampusProView::getCmps_emp_id).toList();
        if (employeeIds.isEmpty())
            return List.of();
        return employeeRepository.findAllById(employeeIds).stream()
                .map(e -> new GenericDropdownDTO(e.getEmp_id(), e.getFirst_name() + " " + e.getLast_name()))
                .collect(Collectors.toList());
    }

    @Cacheable(cacheNames = "prosByCampus", key = "#campusId")
    public List<GenericDropdownDTO> getEmployeeDropdownByCampus(int campusId) {

        // Fetch from view (includes both our emp = 1 and external emp = 0) where active
        List<GenericDropdownDTO> dropdown = campusProViewRepository.findDropdownByCampusId(campusId);
        return dropdown == null ? List.of() : dropdown;
    }

    @Cacheable("issuedToTypes")
    public List<GenericDropdownDTO> getAllIssuedToTypes() {
        return appIssuedTypeRepository.findAll().stream()
                .map(t -> new GenericDropdownDTO(t.getAppIssuedId(), t.getTypeName())).collect(Collectors.toList());
    }

    // @Cacheable(cacheNames = "availableAppNumberRanges", key = "{#employeeId,
    // #academicYearId}")
    public List<AppNumberRangeDTO> getAvailableAppNumberRanges(int employeeId, int academicYearId) {
        return balanceTrackRepository.findAppNumberRanges(academicYearId, employeeId).stream()
                .map(r -> new AppNumberRangeDTO(r.getAppBalanceTrkId(), r.getAppFrom(), r.getAppTo()))
                .collect(Collectors.toList());
    }

    @Cacheable(cacheNames = "mobileNumberByEmpId", key = "#empId")
    public String getMobileNumberByEmpId(int empId) {
        return employeeRepository.findMobileNoByEmpId(empId);
    }

    @Cacheable(cacheNames = "campusByCampaign", key = "#campaignId")
    public List<GenericDropdownDTO> getCampusByCampaignId(int campaignId) {
        return campusRepository.findCampusByCampaignId(campaignId).stream()
                .map(c -> new GenericDropdownDTO(c.getCampusId(), c.getCampusName())).toList();
    }

    @Cacheable(cacheNames = "campaignsByCity", key = "#cityId")
    public List<GenericDropdownDTO> getCampaignsByCityId(int cityId) {
        return campaignRepository.findByCity_CityId(cityId).stream()
                .map(c -> new GenericDropdownDTO(c.getCampaignId(), c.getAreaName())).toList();
    }

    private int getDgmUserTypeId(int userId) {
        // 1. Fetch all roles for this user
        List<UserAdminView> userRoles = userAdminViewRepository.findRolesByEmpId(userId);

        if (userRoles.isEmpty()) {
            // Fallback: If no roles found (rare for internal staff), throw error or default
            throw new RuntimeException("No roles found for Employee ID: " + userId);
        }

        int highestPriorityTypeId = Integer.MAX_VALUE;

        // 2. Loop through roles to find the "Highest Rank" (Smallest ID number)
        for (UserAdminView userView : userRoles) {
            if (userView.getRole_name() == null)
                continue;

            String normalizedRoleName = userView.getRole_name().trim().toUpperCase();

            int currentTypeId = switch (normalizedRoleName) {
                case "ADMIN" -> 1;
                case "ZONAL ACCOUNTANT" -> 2;
                case "DGM" -> 3;
                // Add other roles here if needed
                default -> -1;
            };

            // Logic: If we found a valid role (not -1) AND it is higher rank (smaller
            // number)
            if (currentTypeId != -1 && currentTypeId < highestPriorityTypeId) {
                highestPriorityTypeId = currentTypeId;
            }
        }

        if (highestPriorityTypeId == Integer.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "User " + userId + " does not have a valid Issuer Role (Admin/Zone/DGM).");
        }

        return highestPriorityTypeId;
    }

    @Transactional
    public synchronized void submitDgmToCampusForm(@NonNull DgmToCampusFormDTO formDto) {
        int dgmUserId = formDto.getUserId();
        int dgmUserTypeId = getDgmUserTypeId(dgmUserId);

        // NEW VALIDATION: Check if sender actually owns the requested application range
        // and amount
        validateSenderHasAvailableRange(formDto);

        // -------------------------------------------------------
        // STEP 1: CHECK FOR OVERLAPS (This was missing!)
        // -------------------------------------------------------
        int startNo = Integer.parseInt(formDto.getApplicationNoFrom());
        int endNo = Integer.parseInt(formDto.getApplicationNoTo());

        // --- DUPLICATE CHECK START ---
        // Prevents double submission for EXACT range
        // List<Distribution> existing =
        // distributionRepository.findOverlappingDistributions(
        // formDto.getAcademicYearId(), startNo, endNo);
        // If overlapping dists exist, normally logic handles splits.
        // But strict duplicate check relying on synchronization + validation:

        // 1. Find conflicts
        List<Distribution> overlappingDists = distributionRepository.findOverlappingDistributions(
                formDto.getAcademicYearId(), startNo, endNo);

        // 2. Execute the Split/Recall Logic
        if (!overlappingDists.isEmpty()) {
            // This call removes the warning and fixes the logic!
            handleOverlappingDistributions(overlappingDists, formDto);
        }
        // -------------------------------------------------------

        // 2. Create and Map Basic Fields
        Distribution distribution = new Distribution();
        mapDtoToDistribution(distribution, formDto, dgmUserTypeId);

        // 3. Lookup Receiver
        CampusProView receiver = campusProViewRepository.findByEmp_id(formDto.getReceiverId())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        // Validate Receiver is Active
        if (receiver.getIs_active() != 1) {
            throw new RuntimeException("Transaction Failed: The selected Receiver is Inactive.");
        }

        // 4. Traffic Switch
        if (receiver.getIsOurEmp() == 1) {
            distribution.setIssued_to_emp_id(receiver.getCmps_emp_id());
            distribution.setIssued_to_pro_id(null);
        } else {
            distribution.setIssued_to_pro_id(receiver.getCmps_emp_id());
            distribution.setIssued_to_emp_id(null);
        }

        // --- CONSUMABLE STOCK LOGIC DISABLED ---
        // DISABLED: The consumable stock logic was modifying parent distribution
        // records
        // when DGM distributes to Campus. This caused parent records to be
        // overwritten/updated
        // when they should remain as static history.
        //
        // If consumable stock is needed in the future, it should only apply to specific
        // flows
        // and should not modify parent distributions during POST (create) operations.
        //
        // Original logic commented out:
        // int consumedCount = endNo - startNo + 1;
        // Optional<Distribution> parentOpt =
        // distributionRepository.findParentToConsume(
        // dgmUserId, formDto.getAcademicYearId(), formDto.getApplication_Amount(),
        // startNo);
        // if (parentOpt.isPresent()) {
        // Distribution parent = parentOpt.get();
        // parent.setAppStartNo(endNo + 1);
        // parent.setTotalAppCount(parent.getTotalAppCount() - consumedCount);
        // if (parent.getTotalAppCount() <= 0) {
        // parent.setIsActive(0);
        // } else {
        // distributionRepository.save(parent);
        // }
        // }
        // --- CONSUMABLE STOCK LOGIC DISABLED ---

        // 5. Save and Flush
        System.out.println("=== DISTRIBUTION SAVE (NEW) - CampusService ===");
        System.out.println("Operation: CREATE NEW DISTRIBUTION");
        System.out.println("Range: " + distribution.getAppStartNo() + " - " + distribution.getAppEndNo());
        System.out.println("Receiver EmpId: " + distribution.getIssued_to_emp_id());
        System.out.println("Receiver ProId: " + distribution.getIssued_to_pro_id());
        System.out.println("Amount: " + distribution.getAmount());
        System.out.println("Created By: " + distribution.getCreated_by());
        Distribution savedDist = distributionRepository.saveAndFlush(distribution);
        System.out.println("Saved Distribution ID: " + savedDist.getAppDistributionId());
        System.out.println("===============================================");

        // CRITICAL: Flush any pending remainders created in
        // handleOverlappingDistributions
        // This ensures they are visible when rebuilding the sender's balance
        distributionRepository.flush();

        // 5a. Update DGM's distribution record to show combined total (DGM direct +
        // Campus)
        Float amount = formDto.getApplication_Amount();
        updateDgmDistributionWithCombinedCount(dgmUserId, formDto.getAcademicYearId(), amount, savedDist);

        // 6. Recalculate Balances
        int stateId = savedDist.getState().getStateId();

        // A. Update Issuer (Sender) - CRITICAL: Always recalculate sender's balance
        System.out.println("DEBUG CAMPUS: Recalculating sender balance for issuer: " + dgmUserId);
        recalculateBalanceForEmployee(dgmUserId, formDto.getAcademicYearId(), stateId, dgmUserTypeId, dgmUserId,
                amount);

        // CRITICAL: Flush balance updates to ensure they're persisted
        balanceTrackRepository.flush();

        // B. Update Receiver
        addStockToReceiver(savedDist, formDto.getAcademicYearId(), formDto.getIssuedToTypeId(), dgmUserId, amount);
    }

    private Integer getIssuerZoneId(int issuerId, int issuerTypeId) {
        // If Issuer is Zonal Accountant (Type 2)
        if (issuerTypeId == 2) {
            // Use ZonalAccountantRepository to find the Zone
            return zonalAccountantRepository.findZoneIdByEmployeeId(issuerId).stream().findFirst()
                    .orElseThrow(() -> new RuntimeException("Issuer is a Zone Officer but not mapped to any Zone"));
        }

        // If Issuer is DGM (Type 3)
        if (issuerTypeId == 3) {
            // DGM -> Campus -> Zone
            // Assuming you have a method in DgmRepository or similar
            // OR we can check ZonalAccountant repo if DGMs are listed there too.
            // Let's assume DgmRepository has this:
            /*
             * return dgmRepository.findZoneIdByDgmEmpId(issuerId);
             */

            // WORKAROUND if you don't have that specific query yet:
            // We can use the 'branchId' from the form context IF the DGM is operating from
            // their own branch.
            // But safer to look up the DGM entity:
            // Dgm dgm = dgmRepository.findByEmpId(issuerId).get(0);
            // return dgm.getCampus().getZone().getZoneId();

            // Placeholder: You need to ensure you can get the Zone ID for the DGM
            return dgmRepository.findZoneIdByEmpId(issuerId)
                    .orElseThrow(() -> new RuntimeException("Issuer is a DGM but not mapped to any Zone"));
        }

        return null;
    }

    private void recalculateBalanceForPro(int proId, int academicYearId, int stateId, int typeId, int createdBy,
            Float amount) {

        // 1. Find existing PRO balance
        BalanceTrack balance = balanceTrackRepository.findActiveBalanceByProAndAmount(academicYearId, proId, amount)
                .orElseGet(() -> {
                    BalanceTrack nb = new BalanceTrack();
                    nb.setIssuedToProId(proId);
                    nb.setEmployee(null);
                    nb.setAcademicYear(academicYearRepository.findById(academicYearId).orElseThrow());
                    nb.setIssuedByType(appIssuedTypeRepository.findById(typeId).orElseThrow());
                    nb.setIsActive(1);
                    nb.setCreatedBy(createdBy);
                    nb.setAmount(amount);
                    return nb;
                });

        // 2. Calculate Totals from Distribution Table
        // This query returns '7' correctly
        Integer totalReceived = distributionRepository
                .sumTotalAppCountByIssuedToProIdAndAmount(proId, academicYearId, amount).orElse(0);

        // 3. Set Ranges AND Count
        if (totalReceived > 0) {
            // These two lines worked (that's why you see 111-117)
            balance.setAppFrom(
                    distributionRepository.findMinAppStartNoByIssuedToProId(proId, academicYearId).orElse(0));
            balance.setAppTo(
                    distributionRepository.findMaxAppEndNoByIssuedToProId(proId, academicYearId).orElse(0));

            // --- THIS IS THE MISSING LINE ---
            balance.setAppAvblCnt(totalReceived);
            // --------------------------------

        } else {
            balance.setAppFrom(0);
            balance.setAppTo(0);
            balance.setAppAvblCnt(0);
        }

        balanceTrackRepository.save(balance);
    }

    @Transactional
    public void updateDgmToCampusForm(@NonNull Integer distributionId, @NonNull DgmToCampusFormDTO formDto) {
        System.out.println("========================================");
        System.out.println("--- LOG: START updateDgmToCampusForm ---");
        System.out.println("--- LOG: Dist ID: " + distributionId + ", User ID: " + formDto.getUserId() +
                ", Target Range: " + formDto.getApplicationNoFrom() + "-" + formDto.getApplicationNoTo());
        System.out.println("--- LOG: CRITICAL - This method should create ONLY ONE new distribution record");
        System.out.println("========================================");

        // 1. Fetch Existing Record
        Distribution existingDistribution = distributionRepository.findById(distributionId)
                .orElseThrow(() -> new RuntimeException("Distribution record not found for ID: " + distributionId));

        // 2. Extract Critical Data
        Float originalAmount = existingDistribution.getAmount();
        int stateId = existingDistribution.getState().getStateId();
        int dgmUserId = formDto.getUserId();
        int academicYearId = formDto.getAcademicYearId();
        int dgmUserTypeId = getDgmUserTypeId(dgmUserId);

        // 3. Resolve New Receiver
        CampusProView newReceiver = campusProViewRepository.findByEmp_id(formDto.getReceiverId())
                .orElseThrow(() -> new RuntimeException("New Receiver not found"));

        // School Validation
        if (dgmUserTypeId != 1) {
            String category = formDto.getCategory();
            if (category != null && category.trim().equalsIgnoreCase("SCHOOL")) {
                Integer targetZoneId = newReceiver.getZoneId();
                Integer myZoneId = getIssuerZoneId(dgmUserId, dgmUserTypeId);
                if (targetZoneId != null && myZoneId != null && !targetZoneId.equals(myZoneId)) {
                    throw new RuntimeException(
                            "Update Denied: For SCHOOL category, cannot transfer to a different Zone.");
                }
            }
        }

        // Determine New IDs
        Integer newEmpId = (newReceiver.getIsOurEmp() == 1) ? newReceiver.getCmps_emp_id() : null;
        Integer newProId = (newReceiver.getIsOurEmp() == 0) ? newReceiver.getCmps_emp_id() : null;

        // Get campus IDs for validation
        Integer newCampusId = newReceiver.getCmps_id();
        Integer oldCampusId = existingDistribution.getCampus() != null ? existingDistribution.getCampus().getCampusId()
                : null;

        // Identify Changes
        Integer oldEmpId = existingDistribution.getIssued_to_emp_id();
        Integer oldProId = existingDistribution.getIssued_to_pro_id();
        boolean isRecipientChanging = !java.util.Objects.equals(oldEmpId, newEmpId)
                || !java.util.Objects.equals(oldProId, newProId);

        // 3a. CHECK FOR TAKE-BACK SCENARIO
        // Take-back happens in two cases:
        // 1. If new receiver matches the original issuer
        // (existingDistribution.getCreated_by())
        // 2. If new receiver matches the current holder AND same campus - return to
        // original creator
        Integer originalIssuerId = existingDistribution.getCreated_by();
        boolean isTakeBackToCreator = (newEmpId != null && newEmpId == originalIssuerId) ||
                (newProId != null && newProId == originalIssuerId);
        boolean isSameReceiverUpdate = (newCampusId != null && oldCampusId != null &&
                newCampusId.equals(oldCampusId) &&
                java.util.Objects.equals(oldEmpId, newEmpId) &&
                java.util.Objects.equals(oldProId, newProId));
        boolean isTakeBack = isTakeBackToCreator || isSameReceiverUpdate;

        if (isTakeBack) {
            System.out.println("=== TAKE-BACK SCENARIO DETECTED - CampusService ===");
            if (isTakeBackToCreator) {
                System.out.println("Type: TAKE-BACK TO ORIGINAL CREATOR");
                System.out.println("Original Issuer (taking back to): " + originalIssuerId);
            } else if (isSameReceiverUpdate) {
                System.out.println("Type: SAME RECEIVER UPDATE - RETURNING TO ORIGINAL CREATOR");
                System.out.println("Current Holder EmpId: " + oldEmpId + ", ProId: " + oldProId);
                System.out.println("Same Campus: " + oldCampusId);
                System.out.println("Returning to Original Creator: " + originalIssuerId);
            }
            System.out.println("Current Holder (giving back from) - EmpId: " + oldEmpId + ", ProId: " + oldProId);
            System.out.println(
                    "Range: " + existingDistribution.getAppStartNo() + " - " + existingDistribution.getAppEndNo());
            System.out.println("Amount: " + originalAmount);

            // Validate: Only the original issuer can take back (for both direct take-back
            // and same receiver update)
            if (isTakeBackToCreator && dgmUserId != originalIssuerId) {
                throw new RuntimeException("Take-back denied: Only the original issuer can take back applications. " +
                        "Original issuer ID: " + originalIssuerId + ", Current user ID: " + dgmUserId);
            }

            // For same receiver update, validate it's the same campus AND only creator can
            // do take-back
            if (isSameReceiverUpdate && dgmUserId != originalIssuerId) {
                throw new RuntimeException("Take-back denied: Only the original issuer can take back applications. " +
                        "Original issuer ID: " + originalIssuerId + ", Current user ID: " + dgmUserId);
            }

            // FIX: Auto-swap if frontend sends end < start (middleware validation)
            int rawRequestedStart = Integer.parseInt(formDto.getApplicationNoFrom());
            int rawRequestedEnd = Integer.parseInt(formDto.getApplicationNoTo());

            final int requestedStart;
            final int requestedEnd;
            if (rawRequestedStart > rawRequestedEnd) {
                System.out.println("⚠️ WARNING: Frontend sent invalid range (end < start). Auto-swapping...");
                System.out.println("  Original: " + rawRequestedStart + " - " + rawRequestedEnd);
                requestedStart = rawRequestedEnd;
                requestedEnd = rawRequestedStart;
                System.out.println("  Swapped: " + requestedStart + " - " + requestedEnd);
            } else {
                requestedStart = rawRequestedStart;
                requestedEnd = rawRequestedEnd;
            }

            int existingStart = (int) existingDistribution.getAppStartNo();
            int existingEnd = (int) existingDistribution.getAppEndNo();

            // CRITICAL: Save original range values BEFORE any updates to distribution
            int originalStart = existingStart;
            int originalEnd = existingEnd;

            if (requestedStart < existingStart || requestedEnd > existingEnd) {
                throw new RuntimeException(
                        "Take-back range invalid: Requested range (" + requestedStart + "-" + requestedEnd +
                                ") exceeds original distribution range (" + existingStart + "-" + existingEnd + ")");
            }

            // TAKE-BACK LOGIC: Inactivate the Campus distribution and return apps to DGM
            System.out.println("=== DISTRIBUTION TAKE-BACK (INACTIVATE) - CampusService ===");
            System.out.println("Operation: INACTIVATE DISTRIBUTION (TAKE-BACK)");
            System.out.println("Distribution ID: " + existingDistribution.getAppDistributionId());
            System.out.println(
                    "Range: " + existingDistribution.getAppStartNo() + " - " + existingDistribution.getAppEndNo());
            System.out.println("Returning to Original Issuer ID (DGM): " + originalIssuerId);
            existingDistribution.setIsActive(0);
            existingDistribution.setIssueDate(LocalDateTime.now());
            distributionRepository.saveAndFlush(existingDistribution);
            System.out.println("=====================================================");

            // Find the DGM distribution record that was issued to Campus (current holder)
            // and contains the Campus's distribution range
            Integer currentHolderId = oldEmpId != null ? oldEmpId : oldProId;
            int acYear = existingDistribution.getAcademicYear().getAcdcYearId();
            List<Distribution> dgmDistributions = distributionRepository.findByCreatedByAndYear(
                    originalIssuerId, acYear);

            Distribution originalDgmDist = null;
            System.out.println("DEBUG: Searching for DGM distribution - created_by=" + originalIssuerId +
                    ", issued_to_emp_id=" + currentHolderId + ", amount=" + originalAmount);
            System.out.println("DEBUG: Total DGM distributions found: " + dgmDistributions.size());
            for (Distribution dgmDist : dgmDistributions) {
                System.out.println("DEBUG: Checking DGM distribution ID=" + dgmDist.getAppDistributionId() +
                        ", issued_to=" + dgmDist.getIssued_to_emp_id() +
                        ", range=" + dgmDist.getAppStartNo() + "-" + dgmDist.getAppEndNo() +
                        ", amount=" + dgmDist.getAmount() + ", isActive=" + dgmDist.getIsActive());
                if (dgmDist.getIssued_to_emp_id() != null &&
                        dgmDist.getIssued_to_emp_id().equals(currentHolderId) &&
                        dgmDist.getAmount() != null &&
                        Math.abs(dgmDist.getAmount() - originalAmount) < 0.01 &&
                        dgmDist.getAppStartNo() <= originalStart &&
                        dgmDist.getAppEndNo() >= originalEnd) {
                    originalDgmDist = dgmDist;
                    System.out.println("DEBUG: ✅ Found matching DGM distribution ID=" + dgmDist.getAppDistributionId());
                    break;
                }
            }
            if (originalDgmDist == null) {
                System.out.println("DEBUG: ⚠️ No matching DGM distribution found");
            }

            // REVERT LOGIC: Revert ALL apps in the requested range, including WITH PRO apps
            // If app 7 is WITH PRO and is in the revert range, it will be reverted
            System.out.println("🔍 Reverting applications in range: " + requestedStart + " - " + requestedEnd);
            System.out.println("  ⚠️ Note: ALL apps in this range will be reverted, including WITH PRO apps");

            // Check PRO status for logging purposes only
            List<AppStatusTrackView> appsInRevertRange = appStatusTrackViewRepository
                    .findByApplicationNumberRange(requestedStart, requestedEnd);

            java.util.Set<Integer> withProNumbers = appsInRevertRange.stream()
                    .filter(app -> {
                        String status = app.getStatus();
                        if (status == null)
                            return false;
                        String normalizedStatus = status.trim().toLowerCase().replace("_", " ").replaceAll("\\s+", " ");
                        return normalizedStatus.equals("with pro");
                    })
                    .map(AppStatusTrackView::getNum)
                    .collect(java.util.stream.Collectors.toSet());

            System.out.println("📊 PRO Status Check (for info only):");
            System.out.println("  Total apps in revert range: " + appsInRevertRange.size());
            System.out.println("  Apps WITH PRO (will still be reverted): " + withProNumbers.size());
            for (Integer proApp : withProNumbers) {
                System.out.println("    - App " + proApp + " is WITH PRO but will be reverted");
            }

            // Revert the entire requested range (including WITH PRO apps)
            java.util.List<int[]> actualRevertRanges = new java.util.ArrayList<>();
            actualRevertRanges.add(new int[] { requestedStart, requestedEnd });
            System.out.println(
                    "  ✅ Revert range: " + requestedStart + " - " + requestedEnd + " (all apps, including WITH PRO)");

            // Calculate what DGM still holds after take-back
            // Subtract the entire revert range from the DGM's original range
            java.util.List<int[]> dgmRemainingRanges = new java.util.ArrayList<>();

            // Start with the original range
            int remainingStart = originalStart;
            int remainingEnd = originalEnd;

            // Subtract the revert range
            java.util.List<int[]> tempRanges = new java.util.ArrayList<>();
            tempRanges.add(new int[] { remainingStart, remainingEnd });

            for (int[] revertRange : actualRevertRanges) {
                int revertStart = revertRange[0];
                int revertEnd = revertRange[1];
                java.util.List<int[]> newTempRanges = new java.util.ArrayList<>();

                for (int[] tempRange : tempRanges) {
                    int tempStart = tempRange[0];
                    int tempEnd = tempRange[1];

                    if (revertStart <= tempEnd && revertEnd >= tempStart) {
                        // Revert range overlaps with temp range
                        if (tempStart < revertStart) {
                            // Portion before revert
                            newTempRanges.add(new int[] { tempStart, revertStart - 1 });
                        }
                        if (tempEnd > revertEnd) {
                            // Portion after revert
                            newTempRanges.add(new int[] { revertEnd + 1, tempEnd });
                        }
                        // The revert portion itself is removed
                    } else {
                        // No overlap, keep the entire temp range
                        newTempRanges.add(new int[] { tempStart, tempEnd });
                    }
                }

                tempRanges = newTempRanges;
            }

            dgmRemainingRanges = tempRanges;

            System.out.println("📊 DGM Remaining Ranges (after subtracting revert range):");
            for (int[] range : dgmRemainingRanges) {
                System.out.println("  - " + range[0] + " - " + range[1] + " (" + (range[1] - range[0] + 1) + " apps)");
            }

            // Update DGM distribution record if found
            if (originalDgmDist != null) {
                System.out.println("=== UPDATING ORIGINAL DGM DISTRIBUTION RECORD - CampusService ===");
                System.out.println("Original DGM Distribution ID: " + originalDgmDist.getAppDistributionId());
                System.out.println(
                        "Original Range: " + originalDgmDist.getAppStartNo() + " - " + originalDgmDist.getAppEndNo());
                System.out.println("Take-Back Range: " + requestedStart + " - " + requestedEnd);

                // Calculate new range: original DGM range MINUS what was taken back
                if (!dgmRemainingRanges.isEmpty()) {
                    // Merge all remaining ranges into one contiguous range if possible
                    int newDgmStart = dgmRemainingRanges.get(0)[0];
                    int newDgmEnd = dgmRemainingRanges.get(dgmRemainingRanges.size() - 1)[1];

                    // If ranges are contiguous, merge them
                    boolean isContiguous = true;
                    for (int i = 0; i < dgmRemainingRanges.size() - 1; i++) {
                        if (dgmRemainingRanges.get(i)[1] + 1 != dgmRemainingRanges.get(i + 1)[0]) {
                            isContiguous = false;
                            break;
                        }
                    }

                    if (isContiguous && dgmRemainingRanges.size() > 1) {
                        // Merge contiguous ranges
                        newDgmStart = dgmRemainingRanges.get(0)[0];
                        newDgmEnd = dgmRemainingRanges.get(dgmRemainingRanges.size() - 1)[1];
                    } else if (dgmRemainingRanges.size() == 1) {
                        // Single range
                        newDgmStart = dgmRemainingRanges.get(0)[0];
                        newDgmEnd = dgmRemainingRanges.get(0)[1];
                    }

                    originalDgmDist.setAppStartNo(newDgmStart);
                    originalDgmDist.setAppEndNo(newDgmEnd);
                    originalDgmDist.setTotalAppCount(newDgmEnd - newDgmStart + 1);
                    originalDgmDist.setIssueDate(java.time.LocalDateTime.now());
                    distributionRepository.saveAndFlush(originalDgmDist);
                    System.out.println("Updated DGM Distribution Range: " + newDgmStart + " - " + newDgmEnd);
                    System.out.println("Total Count: " + originalDgmDist.getTotalAppCount() + " apps");
                } else {
                    // No remaining range - inactivate the DGM distribution
                    originalDgmDist.setIsActive(0);
                    originalDgmDist.setIssueDate(java.time.LocalDateTime.now());
                    distributionRepository.saveAndFlush(originalDgmDist);
                    System.out.println("No remaining range - DGM Distribution inactivated");
                }
                System.out.println("============================================================");
            } else {
                System.out.println("=== DGM DISTRIBUTION UPDATE (TAKE-BACK) - CampusService ===");
                System.out.println("Original DGM distribution record not found");
                System.out.println("  Looking for: created_by=" + originalIssuerId +
                        ", issued_to_emp_id=" + currentHolderId +
                        ", range containing " + originalStart + "-" + originalEnd);
                System.out.println("Take-Back Range: " + requestedStart + " - " + requestedEnd);
                System.out.println("NOTE: Will create remainder distribution instead (if partial take-back).");
                System.out.println("============================================================");
            }

            // Handle partial take-back: If range is reduced, create remainder for the
            // portion not taken back
            // CRITICAL: Only create remainder if DGM distribution was NOT found
            // If DGM distribution was found and updated, we should NOT create remainder (to
            // avoid double-counting)
            // CRITICAL: Use original range values saved before distribution update
            // CRITICAL: Use swapped requestedStart/requestedEnd (not raw request values)
            // for complete take-back detection
            int oldStart = originalStart;
            int oldEnd = originalEnd;
            int newStart = requestedStart; // Use swapped value, not raw request value
            int newEnd = requestedEnd; // Use swapped value, not raw request value
            boolean isPartialTakeBack = (oldStart != newStart || oldEnd != newEnd);

            // For complete take-back, ensure DGM distribution is handled
            boolean isCompleteTakeBack = !isPartialTakeBack;

            if (isCompleteTakeBack) {
                System.out.println("=== COMPLETE TAKE-BACK DETECTED - CampusService ===");
                System.out.println("  Original Range: " + oldStart + " - " + oldEnd);
                System.out.println("  Take-Back Range: " + newStart + " - " + newEnd);
                System.out.println("  All apps are being taken back - no remainder needed");
                if (originalDgmDist != null) {
                    System.out.println("  DGM distribution was found and inactivated");
                } else {
                    System.out.println("  DGM distribution not found - balance recalculation will handle correctly");
                }
                System.out.println("============================================================");
            }

            // Declare remainder ranges outside the if block so they can be used later
            // actualRevertRanges is already calculated above (before DGM distribution
            // update)
            java.util.List<int[]> remainderRangesBefore = new java.util.ArrayList<>(); // Stays with current holder
            java.util.List<int[]> remainderRangesAfter = new java.util.ArrayList<>(); // Goes back to creator

            // Only create remainder if DGM distribution was NOT found
            if (isPartialTakeBack && originalDgmDist == null) {
                System.out.println("📊 Partial Take-Back: Checking for remainder creation");
                System.out.println("  Original Range: " + oldStart + " - " + oldEnd);
                System.out.println("  Take-Back Range (requested): " + newStart + " - " + newEnd);
                System.out.println("  Actual Revert Ranges: " + actualRevertRanges.size() + " range(s)");
                System.out.println("  Current Holder: " + currentHolderId);
                System.out.println("  ⚠️ Note: ALL apps in revert range will be reverted, including WITH PRO apps");

                // Use the full requested revert range (including WITH PRO apps)
                int effectiveRevertStart = newStart;
                int effectiveRevertEnd = newEnd;

                // Check for portion BEFORE the effective revert range
                // CRITICAL: Check PRO status and split into continuous series
                // Each continuous series with PRO status gets its own remainder record
                if (oldStart < effectiveRevertStart) {
                    int remainderStart = oldStart;
                    int remainderEnd = effectiveRevertStart - 1; // Exclude revert start from remainder

                    System.out.println("  🔍 Checking PRO status for apps before revert range: " + remainderStart
                            + " - " + remainderEnd);

                    // Check which apps in this range have statuses that should stay with PRO
                    List<AppStatusTrackView> appsBeforeRevert = appStatusTrackViewRepository
                            .findByApplicationNumberRange(remainderStart, remainderEnd);

                    // Build a map of app numbers to their statuses
                    java.util.Map<Integer, String> appStatusMapBefore = appsBeforeRevert.stream()
                            .collect(java.util.stream.Collectors.toMap(
                                    AppStatusTrackView::getNum,
                                    app -> app.getStatus() != null ? app.getStatus().trim().toLowerCase()
                                            .replace("_", " ").replaceAll("\\s+", " ") : "",
                                    (existing, replacement) -> existing));

                    // Apps that should stay with PRO: ANY app that has ANY status
                    // CRITICAL: Only PRO can update these statuses, so apps with these statuses
                    // must stay with PRO
                    // Statuses include: WITH PRO, not confirmed, confirmed, damaged, fast sale,
                    // unavailable, sold, etc.
                    // Only apps with NO status (null or empty) will go to creator
                    java.util.Set<Integer> appsToStayWithProBefore = new java.util.HashSet<>();
                    for (int appNo = remainderStart; appNo <= remainderEnd; appNo++) {
                        String status = appStatusMapBefore.get(appNo);
                        if (status != null && !status.trim().isEmpty()) {
                            // App has ANY status - must stay with PRO (only PRO can update statuses)
                            appsToStayWithProBefore.add(appNo);
                        }
                    }

                    System.out.println(
                            "  📊 Status Check for Before Range (" + remainderStart + " - " + remainderEnd + "):");
                    System.out.println("    Total apps found in AppStatusTrackView: " + appsBeforeRevert.size());
                    System.out.println("    Apps with status (will stay with PRO): " + appsToStayWithProBefore.size());
                    for (int appNo = remainderStart; appNo <= remainderEnd; appNo++) {
                        String status = appStatusMapBefore.get(appNo);
                        if (status != null && !status.trim().isEmpty()) {
                            System.out
                                    .println("      - App " + appNo + " has status: '" + status + "' → stays with PRO");
                        } else {
                            System.out.println("      - App " + appNo + " has NO status → goes to creator");
                        }
                    }

                    // Split into continuous series based on PRO status
                    java.util.List<int[]> stayWithProRangesBefore = new java.util.ArrayList<>();
                    int currentProStart = -1;
                    int currentProEnd = -1;

                    for (int appNo = remainderStart; appNo <= remainderEnd; appNo++) {
                        if (appsToStayWithProBefore.contains(appNo)) {
                            // Has status - stays with PRO
                            if (currentProStart == -1) {
                                currentProStart = appNo;
                                currentProEnd = appNo;
                            } else {
                                currentProEnd = appNo;
                            }
                        } else {
                            // No status - end current PRO series if exists
                            if (currentProStart != -1) {
                                stayWithProRangesBefore.add(new int[] { currentProStart, currentProEnd });
                                System.out.println("    ✅ Continuous PRO series (before): " + currentProStart + " - "
                                        + currentProEnd);
                                currentProStart = -1;
                                currentProEnd = -1;
                            }
                        }
                    }

                    // Add last PRO series if exists
                    if (currentProStart != -1) {
                        stayWithProRangesBefore.add(new int[] { currentProStart, currentProEnd });
                        System.out.println(
                                "    ✅ Continuous PRO series (before): " + currentProStart + " - " + currentProEnd);
                    }

                    // Add each continuous PRO series as a separate remainder record
                    for (int[] range : stayWithProRangesBefore) {
                        remainderRangesBefore.add(range);
                        System.out.println("  ✅ Adding remainder (before, continuous PRO series) - stays with PRO: "
                                + range[0] + " - " + range[1]);
                    }

                    // If no apps found in AppStatusTrackView, assume no PRO status
                    if (appsBeforeRevert.isEmpty()) {
                        System.out.println("  ⚠️ No apps found in AppStatusTrackView for before range " + remainderStart
                                + " - " + remainderEnd);
                        System.out.println("    No status found - will not create remainder (apps go to creator)");
                    }
                }

                // Check for portion AFTER the effective revert range
                // CRITICAL: Check PRO status - WITH PRO apps stay with PRO, non-PRO apps go to
                // creator
                if (oldEnd > effectiveRevertEnd) {
                    int remainderStart = effectiveRevertEnd + 1;
                    int remainderEnd = oldEnd;

                    System.out.println("  🔍 Checking PRO status for apps after revert range: " + remainderStart + " - "
                            + remainderEnd);

                    // Check which apps in this range have statuses that should stay with PRO
                    // Apps with ANY status (WITH PRO, damaged, unavailable, not confirmed, fast
                    // sale, etc.) should stay with PRO
                    // Only apps with no status or truly available should go to creator
                    List<AppStatusTrackView> appsAfterRevert = appStatusTrackViewRepository
                            .findByApplicationNumberRange(remainderStart, remainderEnd);

                    // Build a map of app numbers to their statuses
                    java.util.Map<Integer, String> appStatusMap = appsAfterRevert.stream()
                            .collect(java.util.stream.Collectors.toMap(
                                    AppStatusTrackView::getNum,
                                    app -> app.getStatus() != null ? app.getStatus().trim().toLowerCase()
                                            .replace("_", " ").replaceAll("\\s+", " ") : "",
                                    (existing, replacement) -> existing // If duplicate, keep existing
                            ));

                    // Apps that should stay with PRO: ANY app that has ANY status
                    // CRITICAL: Only PRO can update these statuses, so apps with these statuses
                    // must stay with PRO
                    // Statuses include: WITH PRO, not confirmed, confirmed, damaged, fast sale,
                    // unavailable, sold, etc.
                    // Only apps with NO status (null or empty) will go to creator
                    java.util.Set<Integer> appsToStayWithPro = new java.util.HashSet<>();
                    for (int appNo = remainderStart; appNo <= remainderEnd; appNo++) {
                        String status = appStatusMap.get(appNo);
                        if (status != null && !status.trim().isEmpty()) {
                            // App has ANY status - must stay with PRO (only PRO can update statuses)
                            appsToStayWithPro.add(appNo);
                            System.out
                                    .println("      - App " + appNo + " has status: '" + status + "' → stays with PRO");
                        } else {
                            // App has NO status - will go to creator
                            System.out.println("      - App " + appNo + " has NO status → goes to creator");
                        }
                    }

                    System.out.println(
                            "  📊 Status Check for After Range (" + remainderStart + " - " + remainderEnd + "):");
                    System.out.println("    Total apps found in AppStatusTrackView: " + appsAfterRevert.size());
                    System.out.println("    Apps with status (will stay with PRO): " + appsToStayWithPro.size());
                    for (Integer appNo : appsToStayWithPro) {
                        String status = appStatusMap.get(appNo);
                        System.out.println("      - App " + appNo + " has status: '" + status + "' → stays with PRO");
                    }

                    // Split the after range into apps that go to creator vs apps that stay with PRO
                    java.util.List<int[]> goToCreatorRanges = new java.util.ArrayList<>();
                    java.util.List<int[]> stayWithProRanges = new java.util.ArrayList<>();
                    int currentCreatorStart = -1;
                    int currentCreatorEnd = -1;
                    int currentProStart = -1;
                    int currentProEnd = -1;

                    for (int appNo = remainderStart; appNo <= remainderEnd; appNo++) {
                        if (appsToStayWithPro.contains(appNo)) {
                            // Has status (WITH PRO, damaged, unavailable, etc.) - stays with PRO
                            if (currentProStart == -1) {
                                currentProStart = appNo;
                                currentProEnd = appNo;
                            } else {
                                currentProEnd = appNo;
                            }
                            // End creator range if exists
                            if (currentCreatorStart != -1) {
                                goToCreatorRanges.add(new int[] { currentCreatorStart, currentCreatorEnd });
                                System.out.println("    ✅ Range going to creator: " + currentCreatorStart + " - "
                                        + currentCreatorEnd);
                                currentCreatorStart = -1;
                                currentCreatorEnd = -1;
                            }
                        } else {
                            // No status or available - goes to creator
                            if (currentCreatorStart == -1) {
                                currentCreatorStart = appNo;
                                currentCreatorEnd = appNo;
                            } else {
                                currentCreatorEnd = appNo;
                            }
                            // End PRO range if exists
                            if (currentProStart != -1) {
                                stayWithProRanges.add(new int[] { currentProStart, currentProEnd });
                                System.out.println(
                                        "    ✅ Range staying with PRO: " + currentProStart + " - " + currentProEnd);
                                currentProStart = -1;
                                currentProEnd = -1;
                            }
                        }
                    }

                    // Add last ranges if they exist
                    if (currentCreatorStart != -1) {
                        goToCreatorRanges.add(new int[] { currentCreatorStart, currentCreatorEnd });
                        System.out.println(
                                "    ✅ Range going to creator: " + currentCreatorStart + " - " + currentCreatorEnd);
                    }
                    if (currentProStart != -1) {
                        stayWithProRanges.add(new int[] { currentProStart, currentProEnd });
                        System.out.println("    ✅ Range staying with PRO: " + currentProStart + " - " + currentProEnd);
                    }

                    // Add ranges going to creator to remainderRangesAfter
                    if (!goToCreatorRanges.isEmpty()) {
                        remainderRangesAfter.addAll(goToCreatorRanges);
                        for (int[] range : goToCreatorRanges) {
                            System.out.println("  ✅ Adding remainder (after, no status) - returns to creator: "
                                    + range[0] + " - " + range[1]);
                        }
                    }

                    // Add ranges staying with PRO to remainderRangesBefore
                    if (!stayWithProRanges.isEmpty()) {
                        remainderRangesBefore.addAll(stayWithProRanges);
                        for (int[] range : stayWithProRanges) {
                            System.out.println("  ✅ Adding remainder (after, has status) - stays with PRO: " + range[0]
                                    + " - " + range[1]);
                        }
                    }

                    // If no apps found in AppStatusTrackView, they have no status - go to creator
                    if (appsAfterRevert.isEmpty()) {
                        System.out.println("  ⚠️ No apps found in AppStatusTrackView for range " + remainderStart
                                + " - " + remainderEnd);
                        System.out.println("    No status found - will go to creator");
                        remainderRangesAfter.add(new int[] { remainderStart, remainderEnd });
                        System.out.println("  ✅ Adding remainder (after, no status found) - returns to creator: "
                                + remainderStart + " - " + remainderEnd);
                    }
                }

                // Create remainder distribution(s) for the portion BEFORE take-back (stays with
                // current holder)
                if (!remainderRangesBefore.isEmpty()) {
                    for (int[] range : remainderRangesBefore) {
                        Distribution remainder = new Distribution();
                        remainder.setAcademicYear(existingDistribution.getAcademicYear());
                        remainder.setState(existingDistribution.getState());
                        remainder.setCity(existingDistribution.getCity());
                        remainder.setZone(existingDistribution.getZone());
                        remainder.setDistrict(existingDistribution.getDistrict());
                        remainder.setCampus(existingDistribution.getCampus());
                        remainder.setIssuedByType(existingDistribution.getIssuedByType());
                        remainder.setIssuedToType(existingDistribution.getIssuedToType());
                        remainder.setCreated_by(existingDistribution.getCreated_by());
                        remainder.setIssueDate(java.time.LocalDateTime.now());
                        remainder.setAmount(existingDistribution.getAmount());
                        remainder.setIssued_to_emp_id(existingDistribution.getIssued_to_emp_id()); // Current holder
                        remainder.setIssued_to_pro_id(existingDistribution.getIssued_to_pro_id());
                        remainder.setAppStartNo(range[0]);
                        remainder.setAppEndNo(range[1]);
                        remainder.setTotalAppCount(range[1] - range[0] + 1);
                        remainder.setIsActive(1);

                        System.out.println(
                                "=== DISTRIBUTION SAVE (REMAINDER FROM TAKE-BACK - STAYS WITH HOLDER) - CampusService ===");
                        System.out.println(
                                "Remainder Range: " + remainder.getAppStartNo() + " - " + remainder.getAppEndNo());
                        System.out.println("Total Count: " + remainder.getTotalAppCount() + " apps");
                        System.out.println("Receiver EmpId: " + remainder.getIssued_to_emp_id() + " (current holder)");
                        System.out.println("Receiver ProId: " + remainder.getIssued_to_pro_id());
                        distributionRepository.saveAndFlush(remainder);
                        System.out.println("Remainder Distribution ID: " + remainder.getAppDistributionId());
                        System.out.println("============================================================");
                    }
                }

                // Create remainder distribution(s) for the portion AFTER take-back (returns to
                // creator)
                // NOTE: Set created_by to current holder so it doesn't count as "distributed by
                // creator"
                // This way it exists in distribution table and is included in balance track,
                // but doesn't reduce creator's balance
                if (!remainderRangesAfter.isEmpty()) {
                    for (int[] range : remainderRangesAfter) {
                        Distribution remainder = new Distribution();
                        remainder.setAcademicYear(existingDistribution.getAcademicYear());
                        remainder.setState(existingDistribution.getState());
                        remainder.setCity(existingDistribution.getCity());
                        remainder.setZone(existingDistribution.getZone());
                        remainder.setDistrict(existingDistribution.getDistrict());
                        remainder.setCampus(existingDistribution.getCampus());
                        remainder.setIssuedByType(existingDistribution.getIssuedByType());
                        // For remainder after, issued to type should be the original issuer's type
                        remainder.setIssuedToType(existingDistribution.getIssuedByType()); // Creator's type
                        // Set created_by to current holder so it doesn't count as distributed by
                        // creator
                        // This prevents it from reducing creator's balance in totalDistributed
                        // calculation
                        remainder.setCreated_by(
                                currentHolderId != null ? currentHolderId : existingDistribution.getCreated_by());
                        remainder.setIssueDate(java.time.LocalDateTime.now());
                        remainder.setAmount(existingDistribution.getAmount());
                        remainder.setIssued_to_emp_id(originalIssuerId); // Creator (original issuer) - receives it
                        remainder.setIssued_to_pro_id(null);
                        remainder.setAppStartNo(range[0]);
                        remainder.setAppEndNo(range[1]);
                        remainder.setTotalAppCount(range[1] - range[0] + 1);
                        remainder.setIsActive(1); // Active - included in balance track for creator

                        System.out.println(
                                "=== DISTRIBUTION SAVE (REMAINDER FROM TAKE-BACK - RETURNS TO CREATOR) - CampusService ===");
                        System.out.println(
                                "Remainder Range: " + remainder.getAppStartNo() + " - " + remainder.getAppEndNo());
                        System.out.println("Total Count: " + remainder.getTotalAppCount() + " apps");
                        System.out.println(
                                "Receiver EmpId: " + remainder.getIssued_to_emp_id() + " (creator/original issuer)");
                        System.out.println("Created By: " + remainder.getCreated_by()
                                + " (current holder - so it doesn't reduce creator's balance)");
                        System.out.println("Amount: " + remainder.getAmount());
                        System.out.println("Issued By Type: " + remainder.getIssuedByType().getAppIssuedId());
                        System.out.println("Issued To Type: " + remainder.getIssuedToType().getAppIssuedId());
                        System.out.println(
                                "IsActive: 1 (included in balance track for creator, but doesn't count as distributed by creator)");
                        distributionRepository.saveAndFlush(remainder);
                        System.out.println("Remainder Distribution ID: " + remainder.getAppDistributionId());
                        System.out.println("============================================================");
                    }
                }
            }

            // CRITICAL: Flush distribution changes (including DGM distribution
            // update/creation)
            // BEFORE recalculating balance track
            distributionRepository.flush();

            // Recalculate balances for take-back
            // A. Original Issuer (gets apps back) - use their original type
            int originalIssuerTypeId = existingDistribution.getIssuedByType().getAppIssuedId();
            System.out.println("=== BALANCE TRACK RECALCULATION - TAKE-BACK ===");
            System.out.println("A. ORIGINAL ISSUER (DGM) - Receiving back apps");
            System.out.println("  Employee ID: " + originalIssuerId);
            System.out.println("  Take-back amount: " + originalAmount);
            System.out.println("  Take-back range: " + requestedStart + "-" + requestedEnd);
            System.out.println("  Expected: Should have more apps in balance track after take-back");

            // Recalculate balance - this will rebuild balance track from distributions
            // The recalculation automatically accounts for take-back because:
            // 1. Original distribution is inactivated (isActive = 0)
            // 2. For partial take-back: Remainder distribution is created (isActive = 1) OR
            // DGM distribution is updated
            // 3. For complete take-back: DGM distribution is inactivated (if found) OR no
            // remainder created
            // 4. sumTotalAppCountByCreatedByAndAmount only counts active distributions
            // 5. So totalDistributed reflects the correct count after take-back
            // NO NEED to manually add take-back count - it's already reflected in the
            // recalculation
            System.out
                    .println("DEBUG: Recalculating balance for ORIGINAL ISSUER (receiving back): " + originalIssuerId);
            System.out.println("  ⚠️ CRITICAL: originalIssuerId=" + originalIssuerId
                    + " is the DIRECT CREATOR of the distribution to the PRO");
            System.out.println(
                    "  ⚠️ This should be the employee who created the distribution (created_by), NOT the original source");
            System.out.println("  ⚠️ We will ONLY update balance tracks for employeeId=" + originalIssuerId);
            System.out.println(
                    "  ⚠️ We will NOT update balance tracks for any other employee (e.g., the original source/admin)");
            System.out.println("  Note: Balance track will be recalculated from distributions");
            boolean isCompleteTakeBackCheck = (originalStart == requestedStart && originalEnd == requestedEnd);
            if (isCompleteTakeBackCheck) {
                System.out.println(
                        "  Complete take-back: Original distribution inactivated, DGM distribution inactivated (if found)");
                System.out.println("  All apps returned - balance will reflect the full take-back");
            } else {
                System.out.println("  Partial take-back: Original distribution inactivated, remainder/update created");
            }
            System.out.println("  Recalculation will handle correctly based on active distributions");

            // CRITICAL: Check if original issuer is Admin/CO FIRST
            // For Admin/CO, we need to create separate records FIRST, then recalculate
            // For DGM/Zone, we can recalculate first, then create separate records
            Optional<AdminApp> adminApp = adminAppRepository.findByEmpAndYearAndAmount(
                    originalIssuerId, acYear, originalAmount);

            // For DGM/Zone, recalculate now (before creating separate records)
            // For Admin/CO, we'll recalculate AFTER creating separate records
            if (!adminApp.isPresent()) {
                recalculateBalanceForEmployee(originalIssuerId, acYear, stateId, originalIssuerTypeId,
                        dgmUserId, originalAmount);
            }

            if (adminApp.isPresent()) {
                // Admin/CO - Create separate balance track records for reverted apps
                // Then adjust the main balance track to exclude reverted apps from its count
                System.out.println(
                        "  📊 Original issuer is Admin/CO - Creating separate balance track records for reverted apps");

                // Collect all reverted ranges (including remainder ranges that go to creator)
                java.util.List<int[]> allRevertedRanges = new java.util.ArrayList<>();
                allRevertedRanges.add(new int[] { requestedStart, requestedEnd }); // Main revert range
                if (!remainderRangesAfter.isEmpty()) {
                    allRevertedRanges.addAll(remainderRangesAfter); // Remainder ranges that go to creator
                }

                // Sort ranges by start number
                allRevertedRanges.sort((a, b) -> Integer.compare(a[0], b[0]));

                // Merge contiguous ranges into single records
                java.util.List<int[]> mergedRevertedRanges = new java.util.ArrayList<>();
                if (!allRevertedRanges.isEmpty()) {
                    int currentStart = allRevertedRanges.get(0)[0];
                    int currentEnd = allRevertedRanges.get(0)[1];

                    for (int i = 1; i < allRevertedRanges.size(); i++) {
                        int[] nextRange = allRevertedRanges.get(i);
                        if (nextRange[0] <= currentEnd + 1) {
                            // Contiguous or overlapping - merge
                            currentEnd = Math.max(currentEnd, nextRange[1]);
                        } else {
                            // Not contiguous - save current and start new
                            mergedRevertedRanges.add(new int[] { currentStart, currentEnd });
                            currentStart = nextRange[0];
                            currentEnd = nextRange[1];
                        }
                    }
                    // Add the last range
                    mergedRevertedRanges.add(new int[] { currentStart, currentEnd });
                }

                System.out.println("  📊 Merged reverted ranges: " + mergedRevertedRanges.size() + " range(s)");
                for (int[] range : mergedRevertedRanges) {
                    System.out.println(
                            "    - " + range[0] + "-" + range[1] + " (" + (range[1] - range[0] + 1) + " apps)");
                }

                int totalRevertedCount = 0;
                int totalMergedCount = 0; // Track how many were merged (don't subtract from main)
                int totalSubtractFromMain = 0; // Track how many should be subtracted from main (only if originally part
                                               // of main record)

                // Get initial balance track list (after recalculation)
                List<BalanceTrack> allCreatorBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                        acYear, originalIssuerId, originalAmount);

                // CRITICAL: Filter to only include records created by the direct creator
                // (originalIssuerId)
                // Do NOT touch records created by the original source/admin (dgmUserId)
                // This ensures we only update records that belong to the direct creator, not
                // the original source
                List<BalanceTrack> creatorBalances = allCreatorBalances.stream()
                        .filter(b -> {
                            Integer recordCreatedBy = b.getCreatedBy();
                            // Only include records created by originalIssuerId (the direct creator)
                            // Exclude records created by dgmUserId (the original source/admin)
                            return recordCreatedBy != null && recordCreatedBy.intValue() == originalIssuerId;
                        })
                        .collect(java.util.stream.Collectors.toList());

                // Log which records are being excluded
                List<BalanceTrack> excludedRecords = allCreatorBalances.stream()
                        .filter(b -> {
                            Integer recordCreatedBy = b.getCreatedBy();
                            return recordCreatedBy == null || recordCreatedBy.intValue() != originalIssuerId;
                        })
                        .collect(java.util.stream.Collectors.toList());
                if (!excludedRecords.isEmpty()) {
                    System.out.println("  ⚠️ Excluding " + excludedRecords.size() +
                            " balance track record(s) created by different creator (will NOT be updated):");
                    for (BalanceTrack excluded : excludedRecords) {
                        System.out.println("    - Record ID: " + excluded.getAppBalanceTrkId() +
                                ", created_by: " + excluded.getCreatedBy() +
                                " (expected created_by: " + originalIssuerId + ")");
                    }
                }
                System.out.println("  ✅ Using " + creatorBalances.size() +
                        " balance track record(s) created by originalIssuerId=" + originalIssuerId);

                // CRITICAL: If reverted range is contiguous with existing record, merge it
                // Otherwise, create a separate record
                for (int[] range : mergedRevertedRanges) {
                    int revertStart = range[0];
                    int revertEnd = range[1];
                    int revertCount = revertEnd - revertStart + 1;
                    totalRevertedCount += revertCount;

                    // Refresh balance track list to get latest data (after any previous
                    // merges/creates)
                    // CRITICAL: Re-filter after refresh to ensure we only work with records created
                    // by originalIssuerId
                    List<BalanceTrack> refreshedAllBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                            acYear, originalIssuerId, originalAmount);
                    creatorBalances = refreshedAllBalances.stream()
                            .filter(b -> {
                                Integer recordCreatedBy = b.getCreatedBy();
                                return recordCreatedBy != null && recordCreatedBy.intValue() == originalIssuerId;
                            })
                            .collect(java.util.stream.Collectors.toList());

                    // CRITICAL: Prioritize main record (largest range) when checking for contiguity
                    // This ensures reverted apps merge into the main record when contiguous
                    // CRITICAL: Only consider records created by originalIssuerId
                    BalanceTrack mainRecord = null;
                    int maxRangeSize = 0;
                    for (BalanceTrack balance : creatorBalances) {
                        // CRITICAL: Double-check created_by before considering as main record
                        Integer recordCreatedBy = balance.getCreatedBy();
                        if (recordCreatedBy == null || recordCreatedBy.intValue() != originalIssuerId) {
                            // Skip records not created by originalIssuerId
                            continue;
                        }

                        Integer existingFrom = balance.getAppFrom();
                        Integer existingTo = balance.getAppTo();
                        if (existingFrom != null && existingTo != null) {
                            int rangeSize = existingTo - existingFrom + 1;
                            if (rangeSize > maxRangeSize) {
                                maxRangeSize = rangeSize;
                                mainRecord = balance;
                            }
                        }
                    }

                    // Check if this range is contiguous with any existing balance track record
                    // Priority: Check main record first, then other records
                    boolean merged = false;
                    boolean wasPartOfMainRecord = false; // Track if this range was originally part of main record

                    // First, check main record if it exists
                    if (mainRecord != null) {
                        // CRITICAL: Final check - ensure main record was created by originalIssuerId
                        Integer mainRecordCreatedBy = mainRecord.getCreatedBy();
                        if (mainRecordCreatedBy == null || mainRecordCreatedBy.intValue() != originalIssuerId) {
                            System.out.println("    ⚠️ Skipping main record - Record ID: "
                                    + mainRecord.getAppBalanceTrkId() +
                                    " was created by " + mainRecordCreatedBy + " (expected: " + originalIssuerId + ")");
                            mainRecord = null; // Don't use this as main record
                        }
                    }

                    if (mainRecord != null) {
                        Integer mainFrom = mainRecord.getAppFrom();
                        Integer mainTo = mainRecord.getAppTo();

                        if (mainFrom != null && mainTo != null) {
                            // Check if reverted range overlaps with or is within main record
                            if (revertStart >= mainFrom && revertEnd <= mainTo) {
                                // Reverted range is within main record - app is being returned
                                // Increase the count because the app is now available again
                                // No separate record needed since it's already in the main range
                                mainRecord.setAppAvblCnt(mainRecord.getAppAvblCnt() + revertCount);
                                balanceTrackRepository.saveAndFlush(mainRecord);
                                merged = true;
                                totalMergedCount += revertCount;
                                wasPartOfMainRecord = true;
                                System.out.println("    ✅ Reverted range " + revertStart + "-" + revertEnd +
                                        " is within MAIN balance track (" + mainFrom + "-" + mainTo +
                                        ") - updated main record count by +" + revertCount);
                            } else if (revertEnd + 1 == mainFrom) {
                                // Revert range is just before main record - merge (extend backward)
                                mainRecord.setAppFrom(revertStart);
                                mainRecord.setAppAvblCnt(mainRecord.getAppAvblCnt() + revertCount);
                                balanceTrackRepository.saveAndFlush(mainRecord);
                                merged = true;
                                totalMergedCount += revertCount;
                                wasPartOfMainRecord = true;
                                System.out.println("    ✅ Merged reverted range " + revertStart + "-" + revertEnd +
                                        " into MAIN balance track (before): " + mainFrom + "-" + mainTo);
                                System.out.println("      Updated MAIN range: " + revertStart + "-" + mainTo +
                                        " (count: " + mainRecord.getAppAvblCnt() + ")");
                            } else if (mainTo + 1 == revertStart) {
                                // Revert range is just after main record - merge (extend forward)
                                mainRecord.setAppTo(revertEnd);
                                mainRecord.setAppAvblCnt(mainRecord.getAppAvblCnt() + revertCount);
                                balanceTrackRepository.saveAndFlush(mainRecord);
                                merged = true;
                                totalMergedCount += revertCount;
                                wasPartOfMainRecord = true;
                                System.out.println("    ✅ Merged reverted range " + revertStart + "-" + revertEnd +
                                        " into MAIN balance track (after): " + mainFrom + "-" + mainTo);
                                System.out.println("      Updated MAIN range: " + mainFrom + "-" + revertEnd +
                                        " (count: " + mainRecord.getAppAvblCnt() + ")");
                            } else {
                                // Not contiguous with main record - was never part of main record
                                wasPartOfMainRecord = false;
                            }
                        }
                    }

                    // If not merged with main record, check other records
                    if (!merged) {
                        for (BalanceTrack balance : creatorBalances) {
                            // Skip main record (already checked)
                            if (balance == mainRecord) {
                                continue;
                            }

                            // CRITICAL: Double-check created_by before merging
                            Integer recordCreatedBy = balance.getCreatedBy();
                            if (recordCreatedBy == null || recordCreatedBy.intValue() != originalIssuerId) {
                                // Skip records not created by originalIssuerId
                                continue;
                            }

                            Integer existingFrom = balance.getAppFrom();
                            Integer existingTo = balance.getAppTo();

                            if (existingFrom != null && existingTo != null) {
                                // Check if revert range is contiguous with this balance track
                                if (revertEnd + 1 == existingFrom) {
                                    // Revert range is just before existing range - merge
                                    balance.setAppFrom(revertStart);
                                    balance.setAppAvblCnt(balance.getAppAvblCnt() + revertCount);
                                    balanceTrackRepository.saveAndFlush(balance);
                                    merged = true;
                                    totalMergedCount += revertCount;
                                    System.out.println("    ✅ Merged reverted range " + revertStart + "-" + revertEnd +
                                            " into existing balance track (before): " + existingFrom + "-"
                                            + existingTo);
                                    System.out.println("      Updated range: " + revertStart + "-" + existingTo +
                                            " (count: " + balance.getAppAvblCnt() + ")");
                                    break;
                                } else if (existingTo + 1 == revertStart) {
                                    // Revert range is just after existing range - merge
                                    balance.setAppTo(revertEnd);
                                    balance.setAppAvblCnt(balance.getAppAvblCnt() + revertCount);
                                    balanceTrackRepository.saveAndFlush(balance);
                                    merged = true;
                                    totalMergedCount += revertCount;
                                    System.out.println("    ✅ Merged reverted range " + revertStart + "-" + revertEnd +
                                            " into existing balance track (after): " + existingFrom + "-" + existingTo);
                                    System.out.println("      Updated range: " + existingFrom + "-" + revertEnd +
                                            " (count: " + balance.getAppAvblCnt() + ")");
                                    break;
                                }
                            }
                        }
                    }

                    // If not merged, create or update a separate record
                    if (!merged) {
                        // CRITICAL: Refresh balance track list to include any records created by
                        // recalculateBalanceForEmployee
                        // This ensures we don't create duplicates when recalculateBalanceForEmployee
                        // runs before this logic
                        List<BalanceTrack> refreshedForRevert = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                                acYear, originalIssuerId, originalAmount);
                        List<BalanceTrack> refreshedCreatorBalances = refreshedForRevert.stream()
                                .filter(b -> {
                                    Integer recordCreatedBy = b.getCreatedBy();
                                    return recordCreatedBy != null && recordCreatedBy.intValue() == originalIssuerId;
                                })
                                .collect(java.util.stream.Collectors.toList());

                        // Check if a record already exists for this exact range OR overlapping range
                        BalanceTrack existingRecord = null;
                        Integer mainRecordId = mainRecord != null ? mainRecord.getAppBalanceTrkId() : null;
                        for (BalanceTrack balance : refreshedCreatorBalances) {
                            // Skip main record (already checked) - compare by ID since we're using a
                            // refreshed list
                            Integer balanceId = balance.getAppBalanceTrkId();
                            if (mainRecordId != null && balanceId != null && balanceId.equals(mainRecordId)) {
                                continue;
                            }

                            // CRITICAL: Double-check created_by before considering this record
                            Integer recordCreatedBy = balance.getCreatedBy();
                            if (recordCreatedBy == null || recordCreatedBy.intValue() != originalIssuerId) {
                                // Skip records not created by originalIssuerId
                                continue;
                            }

                            Integer existingFrom = balance.getAppFrom();
                            Integer existingTo = balance.getAppTo();

                            // Skip records with invalid ranges (0-0) unless they match exactly
                            // These are likely placeholder records created by a different creator
                            if (existingFrom != null && existingTo != null) {
                                // Skip invalid ranges (0-0) - these shouldn't be updated
                                if (existingFrom == 0 && existingTo == 0 && (revertStart != 0 || revertEnd != 0)) {
                                    continue;
                                }

                                // Check for exact match
                                if (existingFrom.equals(revertStart) && existingTo.equals(revertEnd)) {
                                    existingRecord = balance;
                                    break;
                                }
                                // Also check if ranges overlap (might be created by
                                // recalculateBalanceForEmployee)
                                if ((revertStart >= existingFrom && revertStart <= existingTo) ||
                                        (revertEnd >= existingFrom && revertEnd <= existingTo) ||
                                        (revertStart <= existingFrom && revertEnd >= existingTo)) {
                                    // Overlapping range found - update it to match the reverted range
                                    existingRecord = balance;
                                    // Update the range to match exactly
                                    existingRecord.setAppFrom(revertStart);
                                    existingRecord.setAppTo(revertEnd);
                                    break;
                                }
                            }
                        }

                        if (existingRecord != null) {
                            // CRITICAL: Double-check that this record was created by originalIssuerId
                            // Do NOT update records created by a different creator (e.g., dgmUserId/4532)
                            Integer recordCreatedBy = existingRecord.getCreatedBy();
                            if (recordCreatedBy == null || recordCreatedBy.intValue() != originalIssuerId) {
                                System.out.println("    ⚠️ Skipping update - Record ID: "
                                        + existingRecord.getAppBalanceTrkId() +
                                        " was created by " + recordCreatedBy + " (expected: " + originalIssuerId + ")");
                                // Don't update this record - create a new one instead
                                existingRecord = null;
                            } else {
                                // Record exists and was created by the correct creator - update it
                                int oldCount = existingRecord.getAppAvblCnt();
                                existingRecord.setAppAvblCnt(revertCount);
                                existingRecord.setIsActive(1);
                                balanceTrackRepository.saveAndFlush(existingRecord);
                                System.out.println("    ✅ Updated existing balance track record for reverted range: " +
                                        revertStart + "-" + revertEnd + " (count: " + oldCount +
                                        " → " + revertCount + ", created_by=" + originalIssuerId + ")");
                            }
                        }

                        if (existingRecord == null) {
                            // Record doesn't exist - create new one with correct count
                            // CRITICAL: createdBy should be originalIssuerId (the direct creator of the
                            // distribution),
                            // NOT dgmUserId (the logged-in user/original source). This ensures the record
                            // belongs to the correct creator.
                            BalanceTrack revertBalance = new BalanceTrack();
                            revertBalance.setEmployee(employeeRepository.findById(originalIssuerId).orElseThrow());
                            revertBalance.setAcademicYear(academicYearRepository.findById(acYear).orElseThrow());
                            revertBalance.setIssuedByType(
                                    appIssuedTypeRepository.findById(originalIssuerTypeId).orElseThrow());
                            revertBalance.setAmount(originalAmount);
                            revertBalance.setAppFrom(revertStart);
                            revertBalance.setAppTo(revertEnd);
                            revertBalance.setAppAvblCnt(revertCount); // Always set to correct count
                            revertBalance.setIsActive(1);
                            revertBalance.setCreatedBy(originalIssuerId); // Use originalIssuerId, not dgmUserId
                            balanceTrackRepository.saveAndFlush(revertBalance);
                            System.out.println("    ✅ Created separate balance track record for reverted range: " +
                                    revertStart + "-" + revertEnd + " (" + revertCount + " apps, created_by="
                                    + originalIssuerId + ")");
                        }

                        // Only track for subtraction if it was originally part of main record
                        // (but this shouldn't happen if logic is correct - if part of main, should
                        // merge)
                        if (wasPartOfMainRecord) {
                            totalSubtractFromMain += revertCount;
                        }
                    }
                }

                // After merging, check for and inactivate overlapping/duplicate records
                if (totalMergedCount > 0) {
                    // Refresh balance track list to get updated records after merge
                    // CRITICAL: Re-filter to only include records created by originalIssuerId
                    List<BalanceTrack> refreshedAllBalancesForInactivation = balanceTrackRepository
                            .findActiveBalancesByEmpAndAmount(
                                    acYear, originalIssuerId, originalAmount);
                    creatorBalances = refreshedAllBalancesForInactivation.stream()
                            .filter(b -> {
                                Integer recordCreatedBy = b.getCreatedBy();
                                return recordCreatedBy != null && recordCreatedBy.intValue() == originalIssuerId;
                            })
                            .collect(java.util.stream.Collectors.toList());

                    System.out.println(
                            "  🔍 Checking for duplicate/overlapping records to inactivate (only records created by "
                                    + originalIssuerId + ")");

                    // Find records that are completely contained within other records and
                    // inactivate them
                    // CRITICAL: Only inactivate records created by originalIssuerId
                    for (int i = 0; i < creatorBalances.size(); i++) {
                        BalanceTrack record1 = creatorBalances.get(i);
                        Integer from1 = record1.getAppFrom();
                        Integer to1 = record1.getAppTo();

                        if (from1 == null || to1 == null)
                            continue;

                        for (int j = 0; j < creatorBalances.size(); j++) {
                            if (i == j)
                                continue;

                            BalanceTrack record2 = creatorBalances.get(j);
                            Integer from2 = record2.getAppFrom();
                            Integer to2 = record2.getAppTo();

                            if (from2 == null || to2 == null)
                                continue;

                            // Check if record1 is completely contained within record2
                            // (record2's range fully covers record1's range)
                            if (from2 <= from1 && to2 >= to1) {
                                // record1 is completely within record2 - inactivate record1
                                if (record1.getIsActive() == 1) {
                                    record1.setIsActive(0);
                                    balanceTrackRepository.saveAndFlush(record1);
                                    System.out.println("    ✅ Inactivated duplicate/overlapping record: " +
                                            record1.getAppBalanceTrkId() + " (range: " + from1 + "-" + to1 +
                                            " is contained in record " + record2.getAppBalanceTrkId() +
                                            " range: " + from2 + "-" + to2 + ")");
                                }
                                break; // Move to next record1
                            }
                        }
                    }
                }

                // Adjust the main balance track ONLY if reverted apps were originally part of
                // main record
                // but not merged (which shouldn't happen, but handle it safely)
                // If merged, the existing record was already updated, so no adjustment needed
                // If not merged and not part of main record, don't adjust main record
                if (!creatorBalances.isEmpty() && totalSubtractFromMain > 0) {
                    // Refresh list again after potential inactivations
                    creatorBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                            acYear, originalIssuerId, originalAmount);

                    if (!creatorBalances.isEmpty()) {
                        BalanceTrack mainBalance = creatorBalances.get(0);
                        int currentCount = mainBalance.getAppAvblCnt();
                        int adjustedCount = currentCount - totalSubtractFromMain;

                        if (adjustedCount < 0) {
                            adjustedCount = 0;
                        }

                        mainBalance.setAppAvblCnt(adjustedCount);
                        balanceTrackRepository.saveAndFlush(mainBalance);
                        System.out
                                .println("    ✅ Adjusted main balance track: " + currentCount + " → " + adjustedCount +
                                        " (subtracted " + totalSubtractFromMain
                                        + " reverted apps that were part of main record)");
                    }
                } else if (totalMergedCount > 0) {
                    System.out.println("    ✅ No adjustment needed - " + totalMergedCount +
                            " reverted apps were merged into existing records");
                } else if (totalRevertedCount > 0) {
                    System.out.println("    ✅ No adjustment needed - " + totalRevertedCount +
                            " reverted apps were not part of main record, so separate records created");
                }

                // CRITICAL FIX: Recalculate balance AFTER creating separate records for
                // Admin/CO
                // For Admin/CO, we skip the first recalculation (before separate records exist)
                // and only recalculate here, after separate records are created
                // This ensures the main record count correctly excludes separate records
                // Formula: Main Record Count = Total Available - Separate Records
                System.out.println("    🔄 Recalculating balance for Admin/CO AFTER creating separate records...");
                recalculateBalanceForEmployee(originalIssuerId, acYear, stateId, originalIssuerTypeId,
                        dgmUserId, originalAmount);
            }

            // B. Current Holder (loses apps) - use their current type
            if (currentHolderId != null) {
                int currentHolderTypeId = existingDistribution.getIssuedToType().getAppIssuedId();
                System.out.println("B. CURRENT HOLDER (Campus) - Giving back apps");
                System.out.println("  Employee ID: " + currentHolderId);
                System.out.println("  Expected: Should have fewer apps in balance track after take-back");
                System.out.println("DEBUG: Recalculating balance for CURRENT HOLDER (giving back): " + currentHolderId);
                recalculateBalanceForEmployee(currentHolderId, acYear, stateId, currentHolderTypeId,
                        dgmUserId, originalAmount);
            }

            // Flush balance updates
            balanceTrackRepository.flush();

            System.out.println("=== TAKE-BACK COMPLETED - CampusService ===");
            return; // Exit early - take-back is complete
        }

        // VALIDATION: Cannot update to same campus + same PRO (if not take-back)
        if (newCampusId != null && oldCampusId != null && newCampusId.equals(oldCampusId)) {
            // Same campus - check if PRO is also the same
            if (java.util.Objects.equals(oldProId, newProId) && newProId != null) {
                throw new RuntimeException(
                        "Update Denied: Cannot update to the same campus and same PRO. " +
                                "Please select a different PRO or different campus.");
            }
        }

        int oldStart = (int) existingDistribution.getAppStartNo();
        int oldEnd = (int) existingDistribution.getAppEndNo();
        int rawNewStart = Integer.parseInt(formDto.getApplicationNoFrom());
        int rawNewEnd = Integer.parseInt(formDto.getApplicationNoTo());

        // FIX: Auto-swap if frontend sends end < start (middleware validation)
        final int newStart;
        final int newEnd;
        boolean wasSwapped = false;
        if (rawNewStart > rawNewEnd) {
            System.out.println("⚠️ WARNING: Frontend sent invalid range (end < start). Auto-swapping...");
            System.out.println("  Original: " + rawNewStart + " - " + rawNewEnd);
            newStart = rawNewEnd;
            newEnd = rawNewStart;
            wasSwapped = true;
            System.out.println("  Swapped: " + newStart + " - " + newEnd);
            // Update the formDto with swapped values
            formDto.setApplicationNoFrom(String.valueOf(newStart));
            formDto.setApplicationNoTo(String.valueOf(newEnd));
        } else {
            newStart = rawNewStart;
            newEnd = rawNewEnd;
        }

        boolean isRangeChanging = oldStart != newStart || oldEnd != newEnd;

        System.out.println("--- LOG: Range Changing? " + isRangeChanging + " (" + oldStart + "->" + newStart + ")");
        System.out.println("--- LOG: Recipient Changing? " + isRecipientChanging);

        // -------------------------------------------------------
        // STEP 6: CHECK OVERLAPS (THE FIX LOGIC)
        // -------------------------------------------------------
        boolean isIssuerRebuilt = false; // Flag to track if we already fixed 4818

        if (isRangeChanging || isRecipientChanging) {
            System.out.println("--- LOG: Checking for overlaps...");
            List<Distribution> overlappingDists = distributionRepository.findOverlappingDistributions(
                    academicYearId, newStart, newEnd);

            // Filter out self
            List<Distribution> others = overlappingDists.stream()
                    .filter(d -> !d.getAppDistributionId().equals(distributionId))
                    .toList();

            System.out.println("--- LOG: Found " + others.size() + " overlapping distributions (excluding self).");

            if (!others.isEmpty()) {
                // FIX: Capture the boolean return value!
                isIssuerRebuilt = handleOverlappingDistributions(others, formDto);
            }
        }

        System.out.println("--- LOG: isIssuerRebuilt flag is: " + isIssuerRebuilt);

        // -------------------------------------------------------
        // STEP 7: EXECUTE UPDATE
        // -------------------------------------------------------

        // A. Inactivate Old
        System.out.println("=== DISTRIBUTION UPDATE (INACTIVATE) - CampusService ===");
        System.out.println("Operation: INACTIVATE EXISTING DISTRIBUTION");
        System.out.println("Distribution ID: " + existingDistribution.getAppDistributionId());
        System.out.println(
                "Old Range: " + existingDistribution.getAppStartNo() + " - " + existingDistribution.getAppEndNo());
        System.out.println("Old Receiver EmpId: " + existingDistribution.getIssued_to_emp_id());
        System.out.println("Old Receiver ProId: " + existingDistribution.getIssued_to_pro_id());
        existingDistribution.setIsActive(0);
        // Update timestamp when deactivating distribution
        existingDistribution.setIssueDate(LocalDateTime.now());
        distributionRepository.saveAndFlush(existingDistribution);
        System.out.println("========================================================");

        // B. Create New - ONLY ONE RECORD
        // CRITICAL: Ensure we only create ONE distribution record, not multiple
        // The formDto should contain a single continuous range
        Distribution newDist = new Distribution();
        mapDtoToDistribution(newDist, formDto, dgmUserTypeId);
        newDist.setIssued_to_emp_id(newEmpId);
        newDist.setIssued_to_pro_id(newProId);
        newDist.setAmount(originalAmount);

        // If range was auto-swapped, ensure distribution uses swapped range and
        // calculate count correctly
        if (wasSwapped) {
            newDist.setAppStartNo(newStart);
            newDist.setAppEndNo(newEnd);
            int calculatedCount = newEnd - newStart + 1;
            newDist.setTotalAppCount(calculatedCount);
            System.out.println("  🔄 Using auto-swapped range: " + newStart + " - " + newEnd + " (count: "
                    + calculatedCount + ")");
        } else {
            // VALIDATION: Ensure the range is valid (start <= end) - only if not already
            // swapped
            if (newDist.getAppStartNo() > newDist.getAppEndNo()) {
                throw new RuntimeException("Invalid range: Start (" + newDist.getAppStartNo() +
                        ") cannot be greater than End (" + newDist.getAppEndNo() + ")");
            }

            // Calculate total count from the range
            int calculatedCount = (int) (newDist.getAppEndNo() - newDist.getAppStartNo() + 1);
            newDist.setTotalAppCount(calculatedCount);
        }

        System.out.println("=== DISTRIBUTION UPDATE (CREATE NEW) - CampusService ===");
        System.out.println("Operation: CREATE SINGLE NEW DISTRIBUTION (UPDATE)");
        System.out.println("New Range: " + newDist.getAppStartNo() + " - " + newDist.getAppEndNo());
        System.out.println("New Total Count: " + newDist.getTotalAppCount() + " apps");
        System.out.println("New Receiver EmpId: " + newDist.getIssued_to_emp_id());
        System.out.println("New Receiver ProId: " + newDist.getIssued_to_pro_id());
        System.out.println("Amount: " + newDist.getAmount());
        System.out.println("NOTE: Only ONE record should be created for this update");
        distributionRepository.saveAndFlush(newDist);
        System.out.println("New Distribution ID: " + newDist.getAppDistributionId());
        System.out.println("========================================================");

        // CRITICAL CHECK: Verify only ONE record was created for this update
        // Check if any other active records exist with the same receiver, same amount,
        // and overlapping range
        // This helps detect if the update is creating duplicate records
        List<Distribution> duplicateCheck = distributionRepository.findOverlappingDistributions(
                academicYearId, (int) newDist.getAppStartNo(), (int) newDist.getAppEndNo());
        List<Distribution> duplicates = duplicateCheck.stream()
                .filter(d -> d.getAppDistributionId() != null &&
                        !d.getAppDistributionId().equals(newDist.getAppDistributionId()) &&
                        d.getIsActive() == 1 &&
                        java.util.Objects.equals(d.getIssued_to_emp_id(), newDist.getIssued_to_emp_id()) &&
                        java.util.Objects.equals(d.getIssued_to_pro_id(), newDist.getIssued_to_pro_id()) &&
                        d.getAmount() != null && Math.abs(d.getAmount() - newDist.getAmount()) < 0.01 &&
                        d.getCreated_by() == dgmUserId) // Same creator (same update operation)
                .collect(java.util.stream.Collectors.toList());

        if (!duplicates.isEmpty()) {
            System.out.println("⚠️ WARNING: Found " + duplicates.size()
                    + " potential duplicate record(s) created in the same update:");
            for (Distribution dup : duplicates) {
                System.out.println("  - Distribution ID: " + dup.getAppDistributionId() +
                        ", Range: " + dup.getAppStartNo() + "-" + dup.getAppEndNo() +
                        ", Count: " + dup.getTotalAppCount() +
                        ", IsActive: " + dup.getIsActive());
            }
            System.out.println("  ⚠️ This should not happen - only ONE record should be created per update");
            System.out.println("  ⚠️ Please check if the update method is being called multiple times");
        } else {
            System.out.println("✅ VERIFIED: Only ONE new distribution record created (ID: "
                    + newDist.getAppDistributionId() + ")");
        }

        // 8. Handle Remainders (For Shrinking/Shifting)
        // COMBINE all remainder ranges into a SINGLE record (like DGM and Zone updates)
        if (isRangeChanging) {
            System.out.println("📊 Campus Remainder Creation Analysis:");
            System.out.println("  Old Range: " + oldStart + " - " + oldEnd);
            System.out.println("  New Range: " + newStart + " - " + newEnd);
            System.out.println("  Old Receiver EmpId: " + existingDistribution.getIssued_to_emp_id());
            System.out.println("  Old Receiver ProId: " + existingDistribution.getIssued_to_pro_id());

            // Collect all remainder ranges that should be created
            java.util.List<int[]> remainderRanges = new java.util.ArrayList<>();

            // Check for portion BEFORE the new range
            if (oldStart < newStart) {
                int remainderStart = oldStart;
                int remainderEnd = newStart - 1;
                remainderRanges.add(new int[] { remainderStart, remainderEnd });
                System.out.println("  ✅ Adding remainder (before): " + remainderStart + " - " + remainderEnd);
            }

            // Check for portion AFTER the new range
            if (oldEnd > newEnd) {
                int remainderStart = newEnd + 1;
                int remainderEnd = oldEnd;
                remainderRanges.add(new int[] { remainderStart, remainderEnd });
                System.out.println("  ✅ Adding remainder (after): " + remainderStart + " - " + remainderEnd);
            }

            // Combine all remainder ranges into a SINGLE record
            if (!remainderRanges.isEmpty()) {
                // Sort by start number
                remainderRanges.sort((a, b) -> Integer.compare(a[0], b[0]));

                // Find the overall range: from first start to last end
                int combinedStart = remainderRanges.get(0)[0];
                int combinedEnd = remainderRanges.get(remainderRanges.size() - 1)[1];

                // Calculate total count across all remainder ranges
                int totalCount = remainderRanges.stream()
                        .mapToInt(range -> range[1] - range[0] + 1)
                        .sum();

                System.out.println(
                        "  📦 Combining " + remainderRanges.size() + " remainder range(s) into SINGLE record:");
                for (int[] range : remainderRanges) {
                    System.out.println("    - Range: " + range[0] + " - " + range[1] + " (" + (range[1] - range[0] + 1)
                            + " apps)");
                }
                System.out.println("  ✅ Creating SINGLE combined remainder: " + combinedStart + " - " + combinedEnd
                        + " (" + totalCount + " apps)");

                // Create a single remainder record with the full range and total count
                Distribution combinedRemainder = new Distribution();
                combinedRemainder.setAcademicYear(existingDistribution.getAcademicYear());
                combinedRemainder.setState(existingDistribution.getState());
                combinedRemainder.setCity(existingDistribution.getCity());
                combinedRemainder.setZone(existingDistribution.getZone());
                combinedRemainder.setDistrict(existingDistribution.getDistrict());
                combinedRemainder.setCampus(existingDistribution.getCampus());
                combinedRemainder.setIssuedByType(existingDistribution.getIssuedByType());
                combinedRemainder.setIssuedToType(existingDistribution.getIssuedToType());
                combinedRemainder.setCreated_by(existingDistribution.getCreated_by());
                combinedRemainder.setIssueDate(java.time.LocalDateTime.now());
                combinedRemainder.setAmount(existingDistribution.getAmount());
                combinedRemainder.setIssued_to_emp_id(existingDistribution.getIssued_to_emp_id());
                combinedRemainder.setIssued_to_pro_id(existingDistribution.getIssued_to_pro_id());

                // Set the combined range and count
                combinedRemainder.setAppStartNo(combinedStart);
                combinedRemainder.setAppEndNo(combinedEnd);
                combinedRemainder.setTotalAppCount(totalCount); // Use actual count, not range size
                combinedRemainder.setIsActive(1);

                System.out.println("=== DISTRIBUTION SAVE (COMBINED REMAINDER) - CampusService ===");
                System.out.println("Operation: CREATE SINGLE COMBINED REMAINDER");
                System.out.println("Combined Range: " + combinedRemainder.getAppStartNo() + " - "
                        + combinedRemainder.getAppEndNo());
                System.out.println(
                        "Total Count: " + combinedRemainder.getTotalAppCount() + " apps (sum of all remainder ranges)");
                System.out.println("Receiver EmpId: " + combinedRemainder.getIssued_to_emp_id());
                System.out.println("Receiver ProId: " + combinedRemainder.getIssued_to_pro_id());
                System.out.println("Amount: " + combinedRemainder.getAmount());
                distributionRepository.saveAndFlush(combinedRemainder);
                System.out.println("Combined Remainder Distribution ID: " + combinedRemainder.getAppDistributionId());
                System.out.println("============================================================");
            }
        }

        // CRITICAL: Flush any pending remainders to ensure they are visible
        distributionRepository.flush();

        // -------------------------------------------------------
        // STEP 8a: UPDATE DGM'S DISTRIBUTION WITH COMBINED COUNT
        // -------------------------------------------------------
        // Update DGM's distribution record to show combined total (DGM direct + Campus)
        updateDgmDistributionWithCombinedCount(dgmUserId, academicYearId, originalAmount, newDist);

        // -------------------------------------------------------
        // STEP 9: RECALCULATE BALANCES
        // -------------------------------------------------------

        // A. Issuer (Sender) - CRITICAL: Always recalculate sender's balance
        if (!isIssuerRebuilt) {
            System.out.println("--- LOG: Performing Standard Issuer Recalculation (Flag was FALSE)");
            System.out.println("DEBUG CAMPUS UPDATE: Recalculating sender balance for issuer: " + dgmUserId);
            recalculateBalanceForEmployee(dgmUserId, academicYearId, stateId, dgmUserTypeId, dgmUserId, originalAmount);
        } else {
            System.out.println("--- LOG: SKIPPING Issuer Recalculation (Flag was TRUE) - Balance 4818 is safe.");
        }

        // CRITICAL: Flush balance updates to ensure they're persisted
        balanceTrackRepository.flush();

        // B. New Receiver - ALWAYS recalculate
        if (newProId != null) {
            System.out.println("DEBUG CAMPUS UPDATE: Recalculating new receiver balance for PRO: " + newProId);
            recalculateBalanceForPro(newProId, academicYearId, stateId, formDto.getIssuedToTypeId(), dgmUserId,
                    originalAmount);
        } else if (newEmpId != null) {
            System.out.println("DEBUG CAMPUS UPDATE: Recalculating new receiver balance for Employee: " + newEmpId);
            // Use rebuildBalancesFromDistributions for employees (like DGM update)
            recalculateBalanceForEmployee(newEmpId, academicYearId, stateId, formDto.getIssuedToTypeId(), dgmUserId,
                    originalAmount);
        }

        // C. Old Receiver (If changed OR range changed) - ALWAYS recalculate if changed
        if (isRecipientChanging || isRangeChanging) {
            System.out.println("DEBUG CAMPUS UPDATE: Recalculating old receiver balance - RecipientChanged: " +
                    isRecipientChanging + ", RangeChanged: " + isRangeChanging);

            if (oldEmpId != null) {
                // Get the type ID from existing balance or distribution
                int oldTypeId = existingDistribution.getIssuedToType() != null
                        ? existingDistribution.getIssuedToType().getAppIssuedId()
                        : formDto.getIssuedToTypeId();

                // Try to get type from balance track if available
                java.util.List<BalanceTrack> oldBalances = balanceTrackRepository
                        .findActiveBalancesByEmpAndAmount(academicYearId, oldEmpId, originalAmount);
                if (!oldBalances.isEmpty() && oldBalances.get(0).getIssuedByType() != null) {
                    oldTypeId = oldBalances.get(0).getIssuedByType().getAppIssuedId();
                }

                System.out.println("DEBUG CAMPUS UPDATE: Recalculating old receiver Employee: " + oldEmpId +
                        ", TypeId: " + oldTypeId);
                recalculateBalanceForEmployee(oldEmpId, academicYearId, stateId, oldTypeId, dgmUserId, originalAmount);
            }
            if (oldProId != null) {
                System.out.println("DEBUG CAMPUS UPDATE: Recalculating old receiver PRO: " + oldProId);
                int oldTypeId = existingDistribution.getIssuedToType() != null
                        ? existingDistribution.getIssuedToType().getAppIssuedId()
                        : formDto.getIssuedToTypeId();
                recalculateBalanceForPro(oldProId, academicYearId, stateId, oldTypeId, dgmUserId, originalAmount);
            }
        }

        // CRITICAL: Flush all balance updates after all recalculations
        balanceTrackRepository.flush();

        System.out.println("--- LOG: END updateDgmToCampusForm ---");
    }

    // --- PRIVATE HELPER METHODS ---

    // CHANGE: Return type must be boolean
    private boolean handleOverlappingDistributions(List<Distribution> overlappingDists, DgmToCampusFormDTO request) {
        System.out.println("--- LOG: Inside handleOverlappingDistributions ---");
        System.out.println("--- LOG: Request User ID: " + request.getUserId());

        boolean issuerRebuilt = false;
        int reqStart = Integer.parseInt(request.getApplicationNoFrom());
        int reqEnd = Integer.parseInt(request.getApplicationNoTo());

        for (Distribution oldDist : overlappingDists) {
            Integer oldHolderId = null;
            boolean isPro = false;

            if (oldDist.getIssued_to_emp_id() != null) {
                oldHolderId = oldDist.getIssued_to_emp_id();
            } else if (oldDist.getIssued_to_pro_id() != null) {
                oldHolderId = oldDist.getIssued_to_pro_id();
                isPro = true;
            }

            System.out.println("--- LOG: Processing Overlap. Old Holder ID: " + oldHolderId + ", IsPro: " + isPro);

            int oldStart = oldDist.getAppStartNo();
            int oldEnd = oldDist.getAppEndNo();

            // NEW LOGIC: Keep Distribution record completely unchanged (no inactivation, no
            // remainders)
            // Distribution table: Keep original record as-is, active, unchanged
            // BalanceTrack table: Will be updated via recalculateBalanceForEmployee to show
            // remaining
            System.out.println("=== DISTRIBUTION (KEEP COMPLETELY UNCHANGED) - CampusService ===");
            System.out.println("Operation: KEEP DISTRIBUTION RECORD COMPLETELY UNCHANGED");
            System.out.println("Distribution ID: " + oldDist.getAppDistributionId());
            System.out.println("Original Range: " + oldStart + " - " + oldEnd + " (KEEPING AS-IS, NO CHANGES)");
            System.out.println("New Distribution Range: " + reqStart + " - " + reqEnd);
            System.out.println("Receiver EmpId: " + oldDist.getIssued_to_emp_id());
            System.out.println("Receiver ProId: " + oldDist.getIssued_to_pro_id());
            System.out
                    .println("NOTE: Distribution record will NOT be modified at all (no inactivation, no remainders).");
            System.out.println("NOTE: Only BalanceTrack will be updated to show remaining range.");

            // Keep original distribution record completely unchanged - no modifications at
            // all
            // No inactivation, no remainder creation
            // BalanceTrack will be calculated based on what's actually available

            System.out.println("================================================================");

            // 4. Recalculate Victim's Balance
            if (isPro) {
                // CRITICAL FIX: createdBy should be the original creator (who first gave apps
                // to this PRO)
                // This is typically the DGM who distributed to the PRO
                // Use oldDist.getCreated_by() as the original creator
                recalculateBalanceForPro(oldHolderId, request.getAcademicYearId(),
                        oldDist.getState().getStateId(), oldDist.getIssuedToType().getAppIssuedId(),
                        oldDist.getCreated_by(), oldDist.getAmount());
            } else {
                System.out.println("--- LOG: Rebuilding Balance for Emp ID: " + oldHolderId);

                // CRITICAL FIX: createdBy should be the original creator (who first gave apps
                // to this employee)
                // This is found from the received distributions inside
                // rebuildBalancesFromDistributions
                // We pass oldDist.getCreated_by() as a fallback, but the method will find the
                // actual original creator
                // from the received distributions
                rebuildBalancesFromDistributions(oldHolderId, request.getAcademicYearId(),
                        oldDist.getIssuedToType().getAppIssuedId(), oldDist.getCreated_by(), oldDist.getAmount());

                // CRITICAL: Flush balance updates
                balanceTrackRepository.flush();

                // --- CRITICAL FIX HERE: Use .equals() instead of == ---
                if (oldHolderId != null && oldHolderId.equals(request.getUserId())) {
                    System.out.println("--- LOG: MATCH FOUND! Issuer " + oldHolderId + " was rebuilt.");
                    issuerRebuilt = true;
                } else {
                    System.out.println(
                            "--- LOG: No Match. OldHolder: " + oldHolderId + " vs RequestUser: " + request.getUserId());
                }
            }
        }

        System.out.println("--- LOG: Exiting handleOverlappingDistributions. Returns: " + issuerRebuilt);
        return issuerRebuilt;
    }

    // REVISED recalculateBalanceForEmployee for CampusService
    // REVISED recalculateBalanceForEmployee in DgmService
    private void recalculateBalanceForEmployee(int employeeId, int academicYearId, int stateId, int typeId,
            int createdBy, Float amount) {

        // CRITICAL: Log which employee's balance track is being recalculated
        System.out.println("DEBUG CAMPUS: recalculateBalanceForEmployee called for employeeId=" + employeeId +
                ", academicYearId=" + academicYearId + ", amount=" + amount);
        System.out.println("  ⚠️ This method should ONLY update balance tracks for employeeId=" + employeeId);
        System.out.println(
                "  ⚠️ It should NOT update balance tracks for any other employee (e.g., createdBy=" + createdBy + ")");

        // 1. CHECK: Is this a CO/Admin? (Check Master Table)
        Optional<AdminApp> adminApp = adminAppRepository.findByEmpAndYearAndAmount(
                employeeId, academicYearId, amount);

        if (adminApp.isPresent()) {
            // CASE A: CO / ADMIN (Source Logic)
            AdminApp master = adminApp.get();

            List<BalanceTrack> balances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                    academicYearId, employeeId, amount);

            // CRITICAL: Verify all balance tracks belong to the correct employee
            for (BalanceTrack b : balances) {
                if (b.getEmployee().getEmp_id() != employeeId) {
                    System.err.println("ERROR: Found balance track for wrong employee! " +
                            "Expected employeeId=" + employeeId +
                            ", but found employeeId=" + b.getEmployee().getEmp_id() +
                            " in balance track ID=" + b.getAppBalanceTrkId());
                    throw new IllegalStateException("Balance track belongs to wrong employee!");
                }
            }
            System.out.println("  ✅ Verified: All " + balances.size() + " balance track record(s) belong to employeeId="
                    + employeeId);

            // CRITICAL: Identify the main balance track record (the one with the largest
            // range or highest app_to)
            // Separate records for reverted apps should be preserved and not updated
            BalanceTrack mainBalance = null;
            java.util.List<BalanceTrack> separateRecords = new java.util.ArrayList<>();

            if (balances.isEmpty()) {
                mainBalance = createNewBalanceTrack(employeeId, academicYearId, typeId, createdBy);
                mainBalance.setAmount(amount);
                mainBalance.setEmployee(employeeRepository.findById(employeeId).orElseThrow());
                mainBalance.setIssuedToProId(null);
            } else {
                // Find the main record (usually the one with the largest range or highest
                // app_to)
                // Separate records for reverted apps typically have smaller ranges
                for (BalanceTrack b : balances) {
                    Integer from = b.getAppFrom();
                    Integer to = b.getAppTo();

                    if (from != null && to != null) {
                        // Check if this looks like a main record (large range, typically from
                        // calculatedAppFrom to master end)
                        // Or check if it's a separate record (small range, typically for reverted apps)
                        int rangeSize = to - from + 1;

                        // Main record is usually the one with the largest range or the one that matches
                        // the calculated range
                        if (mainBalance == null) {
                            mainBalance = b;
                        } else {
                            Integer mainFrom = mainBalance.getAppFrom();
                            Integer mainTo = mainBalance.getAppTo();
                            if (mainFrom != null && mainTo != null) {
                                int mainRangeSize = mainTo - mainFrom + 1;
                                // Prefer the record with larger range as main, or if ranges are similar, prefer
                                // the one with higher app_to
                                if (rangeSize > mainRangeSize || (rangeSize == mainRangeSize && to > mainTo)) {
                                    separateRecords.add(mainBalance); // Previous main becomes separate
                                    mainBalance = b;
                                } else {
                                    separateRecords.add(b); // This is a separate record
                                }
                            }
                        }
                    } else {
                        // Record with null from/to - treat as separate
                        separateRecords.add(b);
                    }
                }

                // If we didn't find a main balance, use the first one
                if (mainBalance == null && !balances.isEmpty()) {
                    mainBalance = balances.get(0);
                }
            }

            int totalDistributed = distributionRepository.sumTotalAppCountByCreatedByAndAmount(
                    employeeId, academicYearId, amount).orElse(0);

            // CRITICAL FIX: Calculate app_from based on what they've distributed
            // If they've distributed from the beginning, app_from should be the next
            // available number
            // Otherwise, use the master start
            Optional<Integer> maxDistributedEnd = distributionRepository
                    .findMaxAppEndNoByCreatedByAndAmount(employeeId, academicYearId, amount);

            int calculatedAppFrom;
            if (maxDistributedEnd.isPresent() && maxDistributedEnd.get() >= master.getAppFromNo()) {
                // They've distributed from the beginning - app_from should be next available
                calculatedAppFrom = maxDistributedEnd.get() + 1;
                System.out.println("DEBUG CAMPUS: Admin/CO distributed up to " + maxDistributedEnd.get() +
                        ", setting app_from to " + calculatedAppFrom);
            } else {
                // They haven't distributed from the beginning yet - use master start
                calculatedAppFrom = master.getAppFromNo();
                System.out.println("DEBUG CAMPUS: Admin/CO hasn't distributed from beginning, using master start: "
                        + calculatedAppFrom);
            }

            // Ensure app_from doesn't exceed master end
            if (calculatedAppFrom > master.getAppToNo()) {
                calculatedAppFrom = master.getAppToNo() + 1; // All apps distributed
            }

            // Calculate total count in separate records (reverted apps)
            // CRITICAL: A separate record is any record whose range is NOT within or
            // contiguous with
            // the main record's calculated range.
            // We MUST also check if these separate records have been redistributed since
            // they were created.
            int totalInSeparateRecords = 0;
            Integer mainFromCalculated = calculatedAppFrom;
            Integer mainToCalculated = master.getAppToNo();

            // Get all distributions created by this Admin to check against fragments
            List<Distribution> adminDistributions = distributionRepository.findByCreatedByAndYear(employeeId,
                    academicYearId);
            adminDistributions = adminDistributions.stream()
                    .filter(d -> d.getAmount() != null && Math.abs(d.getAmount() - amount) < 0.01)
                    .filter(d -> d.getIsActive() == 1)
                    .collect(Collectors.toList());

            // Get main record ID for comparison
            int mainBalanceId = mainBalance != null ? mainBalance.getAppBalanceTrkId() : -1;

            for (BalanceTrack b : balances) {
                // Skip the main record itself
                if (mainBalanceId != -1 && b.getAppBalanceTrkId() == mainBalanceId) {
                    continue;
                }

                Integer from = b.getAppFrom();
                Integer to = b.getAppTo();

                if (from != null && to != null && mainFromCalculated != null && mainToCalculated != null) {
                    // 1. Check if this record is contiguous with or within the main record's
                    // calculated range
                    boolean isContiguousOrWithin = false;
                    if (from >= mainFromCalculated && to <= mainToCalculated) {
                        isContiguousOrWithin = true;
                    } else if (to + 1 == mainFromCalculated) {
                        isContiguousOrWithin = true;
                    } else if (mainToCalculated + 1 == from) {
                        isContiguousOrWithin = true;
                    }

                    // 2. If NOT contiguous/within, it's a separate record (fragmented stock)
                    if (!isContiguousOrWithin) {
                        // CRITICAL: Check if this fragment has been redistributed
                        int fragmentStart = from;
                        int fragmentEnd = to;
                        int fragmentOriginalCount = to - from + 1;
                        int distributedFromFragment = 0;

                        for (Distribution d : adminDistributions) {
                            int dStart = d.getAppStartNo();
                            int dEnd = d.getAppEndNo();

                            // Calculate overlap between distribution and this fragment
                            int overlapStart = Math.max(fragmentStart, dStart);
                            int overlapEnd = Math.min(fragmentEnd, dEnd);
                            if (overlapStart <= overlapEnd) {
                                distributedFromFragment += (overlapEnd - overlapStart + 1);
                            }
                        }

                        int remainingInFragment = fragmentOriginalCount - distributedFromFragment;
                        if (remainingInFragment > 0) {
                            totalInSeparateRecords += remainingInFragment;
                            separateRecords.add(b);
                            // Update available count in the record if it changed
                            if (b.getAppAvblCnt() != remainingInFragment) {
                                b.setAppAvblCnt(remainingInFragment);
                                balanceTrackRepository.saveAndFlush(b);
                            }
                        } else {
                            // Fragment is fully redistributed - inactivate it and clear range
                            b.setIsActive(0);
                            b.setAppAvblCnt(0);
                            b.setAppFrom(0);
                            b.setAppTo(0);
                            balanceTrackRepository.saveAndFlush(b);
                            System.out.println(
                                    "DEBUG CAMPUS: Inactivated and cleared range for fully redistributed fragment: "
                                            + from + "-" + to);
                        }
                    }
                }
            }

            // Total available = Master - Distributed
            int totalAvailable = master.getTotalApp() - totalDistributed;

            // Main record count = Total Available - Separate Records
            int mainRecordCount = totalAvailable - totalInSeparateRecords;

            if (mainRecordCount < 0) {
                mainRecordCount = 0;
            }

            mainBalance.setAppAvblCnt(mainRecordCount);

            // If main record count is 0, set app_from = 0, app_to = 0
            if (mainRecordCount <= 0) {
                mainBalance.setAppFrom(0);
                mainBalance.setAppTo(0);
            } else {
                mainBalance.setAppFrom(calculatedAppFrom);
                mainBalance.setAppTo(master.getAppToNo());
            }
            mainBalance.setIsActive(1);
            balanceTrackRepository.saveAndFlush(mainBalance);

            // CRITICAL: Preserve all separate records (reverted apps) - don't inactivate
            // them
            System.out.println("DEBUG CAMPUS: Preserving " + separateRecords.size()
                    + " separate balance track record(s) for reverted apps");
            for (BalanceTrack separateRecord : separateRecords) {
                // Ensure separate records remain active
                if (separateRecord.getIsActive() != 1) {
                    separateRecord.setIsActive(1);
                    balanceTrackRepository.saveAndFlush(separateRecord);
                    System.out.println("  ✅ Reactivated separate record: " + separateRecord.getAppBalanceTrkId() +
                            " (range: " + separateRecord.getAppFrom() + "-" + separateRecord.getAppTo() + ")");
                } else {
                    System.out.println("  ✅ Preserved separate record: " + separateRecord.getAppBalanceTrkId() +
                            " (range: " + separateRecord.getAppFrom() + "-" + separateRecord.getAppTo() +
                            ", count: " + separateRecord.getAppAvblCnt() + ")");
                }
            }

        } else {
            // CASE B: INTERMEDIARY (DGM/Zone) -> REBUILD LOGIC
            // This fixes the issue where sender balance wasn't updating correctly for gaps
            rebuildBalancesFromDistributions(employeeId, academicYearId, typeId, createdBy, amount);
        }
    }

    private void rebuildBalancesFromDistributions(int empId, int acYearId, int typeId, int createdBy, Float amount) {
        System.out.println("DEBUG CAMPUS: rebuildBalancesFromDistributions - Employee: " + empId);

        // CRITICAL: Clear persistence context
        distributionRepository.flush();

        // 1. Get ALL Active Distributions RECEIVED by this user
        List<Distribution> allReceived = distributionRepository.findActiveHoldingsForEmp(empId, acYearId);

        System.out.println("DEBUG CAMPUS: rebuildBalancesFromDistributions - Employee: " + empId +
                ", All Received Distributions (before amount filter): " + allReceived.size());
        for (Distribution d : allReceived) {
            System.out.println("  - Distribution ID: " + d.getAppDistributionId() +
                    ", Range: " + d.getAppStartNo() + "-" + d.getAppEndNo() +
                    ", Amount: " + d.getAmount() +
                    ", IsActive: " + d.getIsActive());
        }

        // 2. Filter by Amount
        List<Distribution> received = allReceived.stream()
                .filter(d -> d.getAmount() != null && Math.abs(d.getAmount() - amount) < 0.01)
                .sorted((d1, d2) -> Long.compare(d1.getAppStartNo(), d2.getAppStartNo()))
                .toList();

        System.out.println("DEBUG CAMPUS: rebuildBalancesFromDistributions - Employee: " + empId +
                ", Received Distributions (after amount filter): " + received.size() +
                ", Filter Amount: " + amount);
        for (Distribution d : received) {
            System.out.println("  - Distribution ID: " + d.getAppDistributionId() +
                    ", Range: " + d.getAppStartNo() + "-" + d.getAppEndNo() +
                    ", Count: " + d.getTotalAppCount() +
                    ", IsActive: " + d.getIsActive() +
                    ", Created By: " + d.getCreated_by() +
                    ", Issued To Emp: " + d.getIssued_to_emp_id());
        }

        // CRITICAL: Find the original creator from received distributions
        // The original creator is who first gave apps to this employee
        // Use the first received distribution's created_by, or the most common one
        Integer originalCreatorId = null;
        if (!received.isEmpty()) {
            // Use the first distribution's created_by as the original creator
            originalCreatorId = received.get(0).getCreated_by();
            System.out.println("DEBUG CAMPUS: Original creator (from received distributions): " + originalCreatorId);
        } else {
            // If no received distributions, fall back to the createdBy parameter
            originalCreatorId = createdBy;
            System.out.println("⚠️ WARNING: No received distributions found for employee " + empId +
                    " with amount " + amount + ". Using fallback createdBy: " + createdBy);
        }

        // CRITICAL: Use originalCreatorId instead of createdBy parameter
        // This ensures balance track records have created_by = original creator (who
        // first gave apps)
        // NOT the employee whose balance is being rebuilt
        int actualCreatedBy = originalCreatorId != null ? originalCreatorId : createdBy;
        System.out.println(
                "DEBUG CAMPUS: Using actualCreatedBy: " + actualCreatedBy + " (original creator who first gave apps)");

        // 3. Get ALL Distributions GIVEN AWAY by this user
        List<Distribution> allGivenAway = distributionRepository.findByCreatedByAndYear(empId, acYearId);

        // 3b. Also find distributions that OVERLAP with received ranges but have
        // different issued_to_emp_id/issued_to_pro_id
        // This catches cases where Admin/DGM updated and transferred apps away from
        // this Campus/PRO
        // Example: Admin/DGM updates Campus's distribution, taking apps and giving to
        // another Campus/PRO
        // The new distribution has created_by = Admin/DGM, but it overlaps with
        // Campus's received range
        // CRITICAL: Only count as "taken away" if the overlapping distribution was
        // created AFTER the received distribution
        // OR if it represents apps that were actually taken from this Campus's original
        // range
        List<Distribution> overlappingTakenAway = new java.util.ArrayList<>();
        for (Distribution receivedDist : received) {
            int receivedStart = (int) receivedDist.getAppStartNo();
            int receivedEnd = (int) receivedDist.getAppEndNo();

            // Find all active distributions that overlap with this received range
            List<Distribution> overlapping = distributionRepository.findOverlappingDistributions(
                    acYearId, receivedStart, receivedEnd);

            for (Distribution overlap : overlapping) {
                // Only include if:
                // 1. Same amount
                // 2. Different issued_to_emp_id or issued_to_pro_id (apps were given to someone
                // else)
                // 3. Active
                // 4. Not already in allGivenAway (avoid duplicates)
                // 5. CRITICAL: The overlap must be WITHIN the received range (not just
                // overlapping)
                // AND it must represent apps that were actually taken from this Campus
                int overlapStart = (int) overlap.getAppStartNo();
                int overlapEnd = (int) overlap.getAppEndNo();

                // Check if this overlap is actually WITHIN the received range (overlap is
                // subset of received)
                // This means: overlap.start >= receivedStart AND overlap.end <= receivedEnd
                boolean isWithinReceivedRange = overlapStart >= receivedStart && overlapEnd <= receivedEnd;

                // CRITICAL: EXCLUDE if the overlap CONTAINS the received range (remainder
                // distributions)
                // Example: Received: 2875052-2875076, Overlap: 2875002-2875101 (remainder for
                // another Campus)
                // This should NOT be counted as "given away" for this Campus
                boolean overlapContainsReceived = overlapStart <= receivedStart && overlapEnd >= receivedEnd;

                // Check if it was created by Admin/DGM (represents a transfer/update)
                boolean isAdminOrDgmTransfer = overlap.getCreated_by() != empId &&
                        overlap.getIssuedByType() != null &&
                        (overlap.getIssuedByType().getAppIssuedId() == 1 || // Admin/CO type
                                overlap.getIssuedByType().getAppIssuedId() == 3); // DGM type

                // Check if receiver is different (either emp_id or pro_id)
                boolean isDifferentReceiver = false;
                if (receivedDist.getIssued_to_emp_id() != null) {
                    isDifferentReceiver = !java.util.Objects.equals(receivedDist.getIssued_to_emp_id(),
                            overlap.getIssued_to_emp_id());
                } else if (receivedDist.getIssued_to_pro_id() != null) {
                    isDifferentReceiver = !java.util.Objects.equals(receivedDist.getIssued_to_pro_id(),
                            overlap.getIssued_to_pro_id());
                }

                // Only count as "taken away" if:
                // 1. The overlap is WITHIN the received range (subset), AND
                // 2. It was created by Admin/DGM (transfer), AND
                // 3. It does NOT contain the received range (exclude remainders), AND
                // 4. Receiver is different
                boolean shouldCountAsTakenAway = isWithinReceivedRange &&
                        isAdminOrDgmTransfer &&
                        !overlapContainsReceived &&
                        isDifferentReceiver;

                if (Math.abs(overlap.getAmount() - amount) < 0.01 &&
                        overlap.getIsActive() == 1 &&
                        !allGivenAway.contains(overlap) &&
                        shouldCountAsTakenAway) {
                    overlappingTakenAway.add(overlap);
                    System.out.println("DEBUG CAMPUS: Found overlapping distribution taken away - ID: " +
                            overlap.getAppDistributionId() + ", Range: " +
                            overlap.getAppStartNo() + "-" + overlap.getAppEndNo() +
                            ", Issued to Emp: " + overlap.getIssued_to_emp_id() +
                            ", Issued to Pro: " + overlap.getIssued_to_pro_id() +
                            ", Created by: " + overlap.getCreated_by() +
                            ", IsWithinReceived: " + isWithinReceivedRange +
                            ", IsAdminOrDgmTransfer: " + isAdminOrDgmTransfer +
                            ", OverlapContainsReceived: " + overlapContainsReceived);
                } else {
                    System.out.println("DEBUG CAMPUS: Excluding overlapping distribution - ID: " +
                            overlap.getAppDistributionId() + ", Range: " +
                            overlap.getAppStartNo() + "-" + overlap.getAppEndNo() +
                            ", Issued to Emp: " + overlap.getIssued_to_emp_id() +
                            ", Issued to Pro: " + overlap.getIssued_to_pro_id() +
                            ", Created by: " + overlap.getCreated_by() +
                            ", IsWithinReceived: " + isWithinReceivedRange +
                            ", IsAdminOrDgmTransfer: " + isAdminOrDgmTransfer +
                            ", OverlapContainsReceived: " + overlapContainsReceived +
                            " (not taken from this Campus)");
                }
            }
        }

        // 4. Combine both lists and filter by amount
        // NOTE: BalanceTrack represents AVAILABLE stock for distribution
        // So ALL distributions ARE subtracted because they're no longer available
        List<Distribution> givenAway = new java.util.ArrayList<>(allGivenAway);
        givenAway.addAll(overlappingTakenAway);
        givenAway = givenAway.stream()
                .filter(d -> d.getAmount() != null && Math.abs(d.getAmount() - amount) < 0.01)
                .sorted((d1, d2) -> Long.compare(d1.getAppStartNo(), d2.getAppStartNo()))
                .toList();

        System.out.println("DEBUG CAMPUS: rebuildBalancesFromDistributions - Employee: " + empId
                + ", Given Away Distributions: " + givenAway.size());

        // 5. Get CURRENT Active Balance Rows for Reuse
        // REUSE STRATEGY: Instead of deactivating all, we keep them in a list/queue
        List<BalanceTrack> currentBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(acYearId, empId,
                amount);

        // CRITICAL: Filter to only reuse records created by the correct creator
        // (actualCreatedBy)
        // Do NOT reuse records created by a different creator (e.g., original
        // source/admin)
        // This prevents updating records that don't belong to the current operation
        List<BalanceTrack> matchingCreatedBy = currentBalances.stream()
                .filter(b -> {
                    Integer recordCreatedBy = b.getCreatedBy();
                    return recordCreatedBy != null && recordCreatedBy.intValue() == actualCreatedBy;
                })
                .collect(java.util.stream.Collectors.toList());

        // Log which records are being excluded
        List<BalanceTrack> excludedFromReuse = currentBalances.stream()
                .filter(b -> {
                    Integer recordCreatedBy = b.getCreatedBy();
                    return recordCreatedBy == null || recordCreatedBy.intValue() != actualCreatedBy;
                })
                .collect(java.util.stream.Collectors.toList());
        if (!excludedFromReuse.isEmpty()) {
            System.out.println("DEBUG CAMPUS: Excluding " + excludedFromReuse.size() +
                    " balance track record(s) from reuse pool (different created_by):");
            for (BalanceTrack excluded : excludedFromReuse) {
                System.out.println("  - Record ID: " + excluded.getAppBalanceTrkId() +
                        ", created_by: " + excluded.getCreatedBy() +
                        " (expected created_by: " + actualCreatedBy + ")");
            }
        }
        System.out.println("DEBUG CAMPUS: Reusing " + matchingCreatedBy.size() +
                " balance track record(s) with matching created_by=" + actualCreatedBy);

        // Use a LinkedList for easy removal/popping
        java.util.LinkedList<BalanceTrack> reusePool = new java.util.LinkedList<>(matchingCreatedBy);

        boolean atLeastOneActiveRowCreated = false;

        // 7. Calculate remaining ranges by subtracting given away from received
        if (received.isEmpty()) {
            System.out.println(
                    "--- LOG: WARNING! No received distributions found. Creating balance row with is_active = 0.");
            // We need a zero-balance active record
            BalanceTrack nb;
            if (!reusePool.isEmpty()) {
                nb = reusePool.poll(); // Reuse existing

                // CRITICAL: Double-check that the reused record was created by the correct
                // creator
                Integer recordCreatedBy = nb.getCreatedBy();
                if (recordCreatedBy == null || recordCreatedBy.intValue() != actualCreatedBy) {
                    System.out.println("--- LOG: ⚠️ Skipping reuse - Record ID: " + nb.getAppBalanceTrkId() +
                            " was created by " + recordCreatedBy + " (expected: " + actualCreatedBy + ")");
                    // Don't reuse this record - create a new one instead
                    nb = createNewBalanceTrack(empId, acYearId, typeId, actualCreatedBy, false);
                    nb.setAmount(amount);
                } else {
                    System.out.println("--- LOG: ✅ Reusing record ID: " + nb.getAppBalanceTrkId() +
                            " (created_by=" + actualCreatedBy + ")");
                }
            } else {
                nb = createNewBalanceTrack(empId, acYearId, typeId, actualCreatedBy, false);
                nb.setAmount(amount);
            }

            // CRITICAL: Ensure created_by is set correctly
            nb.setCreatedBy(actualCreatedBy);
            nb.setAppFrom(0);
            nb.setAppTo(0);
            nb.setAppAvblCnt(0);
            nb.setIsActive(1); // CORRECT: Keep it active
            balanceTrackRepository.saveAndFlush(nb);
            atLeastOneActiveRowCreated = true;
            System.out.println("--- LOG: Created/Reused active balance row for employee " + empId + " with zero count");
        } else {
            // COLLECT ALL remaining ranges from ALL received distributions first
            List<int[]> allRemainingRanges = new java.util.ArrayList<>();

            for (Distribution receivedDist : received) {
                int receivedStart = (int) receivedDist.getAppStartNo();
                int receivedEnd = (int) receivedDist.getAppEndNo();

                System.out.println(
                        "--- LOG: Processing received distribution ID: " + receivedDist.getAppDistributionId() +
                                ", Range: " + receivedStart + " - " + receivedEnd);

                // Find all given away ranges that overlap with this received range
                List<int[]> givenAwayRanges = new java.util.ArrayList<>();
                for (Distribution given : givenAway) {
                    int givenStart = (int) given.getAppStartNo();
                    int givenEnd = (int) given.getAppEndNo();

                    // Check if given away range overlaps with received range
                    if (givenStart <= receivedEnd && givenEnd >= receivedStart) {
                        // Calculate overlap
                        int overlapStart = Math.max(givenStart, receivedStart);
                        int overlapEnd = Math.min(givenEnd, receivedEnd);
                        givenAwayRanges.add(new int[] { overlapStart, overlapEnd });
                        System.out.println("--- LOG: Found overlap - Given away: " + givenStart + "-" + givenEnd +
                                ", Overlaps with received: " + overlapStart + "-" + overlapEnd);
                    }
                }

                // Calculate remaining ranges (received minus given away)
                List<int[]> remainingRanges = calculateRemainingRanges(receivedStart, receivedEnd, givenAwayRanges);

                // Add all remaining ranges to the master list
                allRemainingRanges.addAll(remainingRanges);
            }

            // Create separate balance track records for each remaining range
            // This allows tracking of separate series even if there are gaps
            if (!allRemainingRanges.isEmpty()) {
                // Sort by start number
                allRemainingRanges.sort((a, b) -> Integer.compare(a[0], b[0]));

                System.out.println("--- LOG: Creating " + allRemainingRanges.size() +
                        " separate balance track record(s) for remaining ranges:");

                // Create/Reuse balance tracks for EACH remaining range separately
                for (int[] range : allRemainingRanges) {
                    int remainingStart = range[0];
                    int remainingEnd = range[1];
                    int remainingCount = remainingEnd - remainingStart + 1;

                    System.out.println(
                            "--- LOG: Creating/Reusing Balance Track for range: " + remainingStart + "-"
                                    + remainingEnd + " (" + remainingCount + " apps)");

                    // CRITICAL: First check if a record already exists for this exact range
                    // This prevents creating duplicates when revert logic has already created a
                    // record
                    BalanceTrack existingRecordForRange = null;
                    List<BalanceTrack> allCurrentRecords = balanceTrackRepository
                            .findActiveBalancesByEmpAndAmount(acYearId, empId, amount);
                    for (BalanceTrack existing : allCurrentRecords) {
                        Integer existingCreatedBy = existing.getCreatedBy();
                        if (existingCreatedBy != null && existingCreatedBy.intValue() == actualCreatedBy) {
                            Integer existingFrom = existing.getAppFrom();
                            Integer existingTo = existing.getAppTo();
                            if (existingFrom != null && existingTo != null &&
                                    existingFrom.equals(remainingStart) && existingTo.equals(remainingEnd)) {
                                existingRecordForRange = existing;
                                System.out.println(
                                        "--- LOG: ✅ Found existing record ID: " + existing.getAppBalanceTrkId() +
                                                " for range " + remainingStart + "-" + remainingEnd + " (created_by="
                                                + actualCreatedBy + ")");
                                break;
                            }
                        }
                    }

                    BalanceTrack nb;
                    if (existingRecordForRange != null) {
                        // Record already exists for this exact range - update it instead of creating
                        // duplicate
                        nb = existingRecordForRange;
                        // CRITICAL: Do NOT change created_by - preserve the original creator
                        // nb.setCreatedBy(actualCreatedBy); // REMOVED - preserve original created_by
                        // Remove from reusePool if it's there to avoid reusing it for another range
                        Integer existingRecordId = nb.getAppBalanceTrkId();
                        if (existingRecordId != null) {
                            reusePool.removeIf(b -> {
                                Integer bId = b.getAppBalanceTrkId();
                                return bId != null && bId.equals(existingRecordId);
                            });
                        }
                        System.out.println("--- LOG: ✅ Updating existing record ID: " + nb.getAppBalanceTrkId() +
                                " for range " + remainingStart + "-" + remainingEnd + " (created_by="
                                + nb.getCreatedBy() + " - preserved)");
                    } else if (!reusePool.isEmpty()) {
                        nb = reusePool.poll(); // Reuse

                        // CRITICAL: Double-check that the reused record was created by the correct
                        // creator
                        // Do NOT update records created by a different creator
                        Integer recordCreatedBy = nb.getCreatedBy();
                        if (recordCreatedBy == null || recordCreatedBy.intValue() != actualCreatedBy) {
                            System.out.println("--- LOG: ⚠️ Skipping reuse - Record ID: " + nb.getAppBalanceTrkId() +
                                    " was created by " + recordCreatedBy + " (expected: " + actualCreatedBy + ")");
                            // Don't reuse this record - create a new one instead
                            nb = createNewBalanceTrack(empId, acYearId, typeId, actualCreatedBy, false);
                            nb.setAmount(amount);
                        } else {
                            System.out.println("--- LOG: ✅ Reusing record ID: " + nb.getAppBalanceTrkId() +
                                    " (created_by=" + actualCreatedBy + ")");
                        }
                    } else {
                        nb = createNewBalanceTrack(empId, acYearId, typeId, actualCreatedBy, false);
                        nb.setAmount(amount);
                    }

                    // CRITICAL: Ensure created_by is set correctly (only for new records, preserve
                    // for existing)
                    Integer balanceId = nb.getAppBalanceTrkId();
                    if (balanceId == null) {
                        // New record - set created_by to original creator
                        nb.setCreatedBy(actualCreatedBy);
                    }
                    // For existing records, created_by is already set and should NOT be changed
                    nb.setAppAvblCnt(remainingCount);

                    // If available count is 0, set app_from = 0, app_to = 0, and is_active = 1
                    if (remainingCount <= 0) {
                        nb.setAppFrom(0);
                        nb.setAppTo(0);
                    } else {
                        nb.setAppFrom(remainingStart);
                        nb.setAppTo(remainingEnd);
                    }
                    // Keep is_active = 1 even when available count is 0 (show as available 0)
                    nb.setIsActive(1);

                    BalanceTrack saved = balanceTrackRepository.saveAndFlush(nb);
                    atLeastOneActiveRowCreated = true;
                    System.out.println(
                            "--- LOG: Updated/Created Balance Track ID: " + saved.getAppBalanceTrkId() +
                                    ", Range: " + saved.getAppFrom() + "-" + saved.getAppTo() +
                                    ", Count: " + saved.getAppAvblCnt());
                }
            }
        }

        // FINAL CHECK: If no active balance rows were created, create a dummy active
        // one with 0 balance
        // This happens when everything received has been given away.
        if (!atLeastOneActiveRowCreated) {
            System.out.println("--- LOG: All stock distributed. Ensuring one active zero-balance row.");
            BalanceTrack nb;
            if (!reusePool.isEmpty()) {
                nb = reusePool.poll();

                // CRITICAL: Double-check that the reused record was created by the correct
                // creator
                Integer recordCreatedBy = nb.getCreatedBy();
                if (recordCreatedBy == null || recordCreatedBy.intValue() != actualCreatedBy) {
                    System.out.println("--- LOG: ⚠️ Skipping reuse - Record ID: " + nb.getAppBalanceTrkId() +
                            " was created by " + recordCreatedBy + " (expected: " + actualCreatedBy + ")");
                    // Don't reuse this record - create a new one instead
                    nb = createNewBalanceTrack(empId, acYearId, typeId, actualCreatedBy, false);
                    nb.setAmount(amount);
                } else {
                    System.out.println("--- LOG: ✅ Reusing record ID: " + nb.getAppBalanceTrkId() +
                            " (created_by=" + actualCreatedBy + ")");
                }
            } else {
                nb = createNewBalanceTrack(empId, acYearId, typeId, actualCreatedBy, false);
                nb.setAmount(amount);
            }

            // CRITICAL: Ensure created_by is set correctly
            nb.setCreatedBy(actualCreatedBy);
            nb.setAppAvblCnt(0);
            nb.setAppFrom(0);
            nb.setAppTo(0);
            nb.setIsActive(1);
            balanceTrackRepository.saveAndFlush(nb);
        }

        // DEACTIVATE REMAINING POOL (Clean up unused rows)
        // CRITICAL: Only deactivate records that were created by the correct creator
        // Since we filtered reusePool earlier, all records should be safe, but
        // double-check anyway
        while (!reusePool.isEmpty()) {
            BalanceTrack unused = reusePool.poll();

            // CRITICAL: Only deactivate if created by the correct creator
            Integer recordCreatedBy = unused.getCreatedBy();
            if (recordCreatedBy != null && recordCreatedBy.intValue() == actualCreatedBy) {
                unused.setIsActive(0);
                balanceTrackRepository.saveAndFlush(unused);
                System.out.println("--- LOG: Deactivated unused record ID: " + unused.getAppBalanceTrkId() +
                        " (created_by=" + actualCreatedBy + ")");
            } else {
                System.out.println("--- LOG: ⚠️ Skipping deactivation - Record ID: " + unused.getAppBalanceTrkId() +
                        " was created by " + recordCreatedBy + " (expected: " + actualCreatedBy + ")");
            }
            System.out.println("--- LOG: Deactivating unused old balance row ID: " + unused.getAppBalanceTrkId());
        }

        // CRITICAL: Flush all balance updates to ensure they're persisted
        balanceTrackRepository.flush();

        // CRITICAL: Inactivate any active records created by a different creator
        // These are old records that are no longer valid (e.g., record 1223 created by
        // 4532 when 4004 has given away all apps)
        List<BalanceTrack> allActiveRecords = balanceTrackRepository.findActiveBalancesByEmpAndAmount(acYearId, empId,
                amount);
        for (BalanceTrack record : allActiveRecords) {
            Integer recordCreatedBy = record.getCreatedBy();
            if (recordCreatedBy == null || recordCreatedBy.intValue() != actualCreatedBy) {
                // This record was created by a different creator - inactivate it
                record.setIsActive(0);
                balanceTrackRepository.saveAndFlush(record);
                System.out.println("--- LOG: ⚠️ Inactivated record ID: " + record.getAppBalanceTrkId() +
                        " (created_by=" + recordCreatedBy + ", expected: " + actualCreatedBy +
                        ", range: " + record.getAppFrom() + "-" + record.getAppTo() +
                        ", count: " + record.getAppAvblCnt() + ")");
            }
        }

        System.out.println("DEBUG CAMPUS: Rebuilt balance rows for employee " + empId + " with amount " + amount);
    }

    // Helper method to calculate remaining ranges after subtracting given away
    // ranges
    private List<int[]> calculateRemainingRanges(int start, int end, List<int[]> givenAwayRanges) {
        List<int[]> remaining = new java.util.ArrayList<>();

        if (givenAwayRanges.isEmpty()) {
            // Nothing given away, entire range remains
            remaining.add(new int[] { start, end });
            return remaining;
        }

        // Sort given away ranges by start
        givenAwayRanges.sort((a, b) -> Integer.compare(a[0], b[0]));

        // Merge overlapping given away ranges
        List<int[]> merged = new java.util.ArrayList<>();
        for (int[] range : givenAwayRanges) {
            if (merged.isEmpty()) {
                merged.add(range);
            } else {
                int[] last = merged.get(merged.size() - 1);
                if (range[0] <= last[1] + 1) {
                    // Merge overlapping or adjacent ranges
                    last[1] = Math.max(last[1], range[1]);
                } else {
                    merged.add(range);
                }
            }
        }

        // Calculate remaining ranges
        int currentStart = start;
        for (int[] given : merged) {
            if (currentStart < given[0]) {
                // There's a gap before this given away range
                remaining.add(new int[] { currentStart, given[0] - 1 });
            }
            currentStart = Math.max(currentStart, given[1] + 1);
        }

        // Add remaining range after last given away
        if (currentStart <= end) {
            remaining.add(new int[] { currentStart, end });
        }

        return remaining;
    }

    private void mapDtoToDistribution(Distribution distribution, DgmToCampusFormDTO formDto, int issuedById) {
        int appNoFrom = Integer.parseInt(formDto.getApplicationNoFrom());
        int appNoTo = Integer.parseInt(formDto.getApplicationNoTo());

        // Basic Mappings
        academicYearRepository.findById(formDto.getAcademicYearId()).ifPresent(distribution::setAcademicYear);

        cityRepository.findById(formDto.getCityId()).ifPresent(city -> {
            distribution.setCity(city);
            if (city.getDistrict() != null) {
                distribution.setDistrict(city.getDistrict());
                if (city.getDistrict().getState() != null) {
                    distribution.setState(city.getDistrict().getState());
                }
            }
        });

        // Set Branch Context (Location)
        campusRepository.findById(formDto.getBranchId()).ifPresent(c -> {
            distribution.setCampus(c);
            distribution.setZone(c.getZone());
        });

        // Types
        appIssuedTypeRepository.findById(issuedById).ifPresent(distribution::setIssuedByType);

        // USE FRONTEND VALUE
        appIssuedTypeRepository.findById(formDto.getIssuedToTypeId()).ifPresent(distribution::setIssuedToType);

        distribution.setAppStartNo(appNoFrom);
        distribution.setAppEndNo(appNoTo);
        // Calculate total count from the range to ensure accuracy
        int calculatedRange = appNoTo - appNoFrom + 1;
        // Use the calculated range, but validate against formDto.getRange() if provided
        if (formDto.getRange() > 0 && formDto.getRange() != calculatedRange) {
            System.out.println("⚠️ WARNING: Form range (" + formDto.getRange() +
                    ") doesn't match calculated range (" + calculatedRange + "). Using calculated range.");
        }
        distribution.setTotalAppCount(calculatedRange);
        distribution.setAmount(formDto.getApplication_Amount());

        // Date Logic: Use Frontend Date, fallback to Now
        if (formDto.getIssueDate() != null) {
            distribution.setIssueDate(formDto.getIssueDate().atTime(java.time.LocalTime.now())); // Convert to
                                                                                                 // LocalDateTime with
                                                                                                 // current time
        } else {
            distribution.setIssueDate(LocalDateTime.now());
        }

        distribution.setIsActive(1);
        distribution.setCreated_by(formDto.getUserId());
    }

    private void mapExistingToNewDistribution(Distribution newDist, Distribution oldDist) {
        newDist.setAcademicYear(oldDist.getAcademicYear());
        newDist.setState(oldDist.getState());
        newDist.setDistrict(oldDist.getDistrict());
        newDist.setCity(oldDist.getCity());
        newDist.setZone(oldDist.getZone());
        newDist.setCampus(oldDist.getCampus());
        newDist.setIssuedByType(oldDist.getIssuedByType());
        newDist.setIssuedToType(oldDist.getIssuedToType());
        newDist.setIssued_to_emp_id(oldDist.getIssued_to_emp_id());
        newDist.setAppStartNo(oldDist.getAppStartNo());
        newDist.setAppEndNo(oldDist.getAppEndNo());
        newDist.setTotalAppCount(oldDist.getTotalAppCount());
        // Set current timestamp for new distribution
        newDist.setIssueDate(LocalDateTime.now());
        newDist.setIsActive(1);
        newDist.setCreated_by(oldDist.getCreated_by());
    }

    private BalanceTrack createNewBalanceTrack(int employeeId, int academicYearId, int typeId, int createdBy) {
        BalanceTrack nb = new BalanceTrack();
        // Basic setup only, specific IDs set by caller
        nb.setAcademicYear(academicYearRepository.findById(academicYearId).orElseThrow());
        nb.setIssuedByType(appIssuedTypeRepository.findById(typeId).orElseThrow());
        nb.setAppAvblCnt(0);
        nb.setIsActive(1);
        nb.setCreatedBy(createdBy);
        return nb;
    }

    // FIX: Renamed to match the loop call, added start/end args, added saveAndFlush
    private void createAndSaveRemainder(Distribution originalDist, int start, int end) {
        Distribution remainder = new Distribution();
        mapExistingToNewDistribution(remainder, originalDist);

        // CRITICAL: Copy EXACTLY who had it before (whether Employee OR Pro)
        remainder.setIssued_to_emp_id(originalDist.getIssued_to_emp_id());
        remainder.setIssued_to_pro_id(originalDist.getIssued_to_pro_id());

        // Set the specific split range
        remainder.setAppStartNo(start);
        remainder.setAppEndNo(end);
        remainder.setTotalAppCount((end - start) + 1);

        remainder.setIsActive(1);
        remainder.setAmount(originalDist.getAmount()); // Keep Amount
        // Ensure timestamp is set for new remainder distribution
        remainder.setIssueDate(LocalDateTime.now());

        System.out.println("=== DISTRIBUTION SAVE (REMAINDER) - CampusService ===");
        System.out.println("Operation: CREATE REMAINDER DISTRIBUTION");
        System.out.println("Remainder Range: " + remainder.getAppStartNo() + " - " + remainder.getAppEndNo());
        System.out.println("Original Dist ID: " + originalDist.getAppDistributionId());
        System.out.println("Original Range: " + originalDist.getAppStartNo() + " - " + originalDist.getAppEndNo());
        System.out.println("Receiver EmpId: " + remainder.getIssued_to_emp_id());
        System.out.println("Receiver ProId: " + remainder.getIssued_to_pro_id());
        System.out.println("Amount: " + remainder.getAmount());
        // CRITICAL: Force DB to write NOW so recalculateBalance sees it
        distributionRepository.saveAndFlush(remainder);
        System.out.println("Remainder Distribution ID: " + remainder.getAppDistributionId());
        System.out.println("=====================================================");
    }

    // Smart Method to Add Stock (Handles Gaps & Receiver Type)
    private void addStockToReceiver(Distribution savedDist, int academicYearId, int typeId, int createdBy,
            Float amount) {
        int newStart = savedDist.getAppStartNo();
        int newEnd = savedDist.getAppEndNo();
        int newCount = savedDist.getTotalAppCount();
        int targetEnd = newStart - 1;

        boolean isPro = (savedDist.getIssued_to_pro_id() != null);
        Integer receiverId = isPro ? savedDist.getIssued_to_pro_id() : savedDist.getIssued_to_emp_id();

        if (receiverId == null)
            return;

        List<BalanceTrack> existingDuplicates;

        // FIX: Distinguish between Pro and Emp repo calls to prevent ID collisions
        if (isPro) {
            // Assuming you have this method or a generic find that works for both by column
            existingDuplicates = balanceTrackRepository.findActiveBalancesByProAndAmount(academicYearId, receiverId,
                    amount);
        } else {
            existingDuplicates = balanceTrackRepository.findActiveBalancesByEmpAndAmount(academicYearId, receiverId,
                    amount);
        }

        for (BalanceTrack b : existingDuplicates) {
            if (b.getAppFrom() == newStart && b.getAppTo() == newEnd) {
                System.out.println("--- LOG: Duplicate balance detected. Skipping creation.");
                return;
            }
        }

        Optional<BalanceTrack> mergeableRow;
        if (isPro) {
            mergeableRow = balanceTrackRepository.findMergeableRowForPro(academicYearId, receiverId, amount, targetEnd);
        } else {
            mergeableRow = balanceTrackRepository.findMergeableRowForEmployee(academicYearId, receiverId, amount,
                    targetEnd);
        }

        if (mergeableRow.isPresent()) {
            BalanceTrack existing = mergeableRow.get();
            existing.setAppTo(newEnd);
            existing.setAppAvblCnt(existing.getAppAvblCnt() + newCount);
            balanceTrackRepository.save(existing);
        } else {
            BalanceTrack newRow = createNewBalanceTrack(receiverId, academicYearId, typeId, createdBy, isPro);
            newRow.setAmount(amount);
            newRow.setAppFrom(newStart);
            newRow.setAppTo(newEnd);
            newRow.setAppAvblCnt(newCount);
            balanceTrackRepository.save(newRow);
        }
    }

    // Helper to create the empty object correctly based on type
    private BalanceTrack createNewBalanceTrack(int id, int acYear, int typeId, int createdBy, boolean isPro) {
        BalanceTrack nb = new BalanceTrack();
        nb.setAcademicYear(academicYearRepository.findById(acYear).orElseThrow());
        nb.setIssuedByType(appIssuedTypeRepository.findById(typeId).orElseThrow());
        nb.setIsActive(1);
        nb.setCreatedBy(createdBy);

        if (isPro) {
            nb.setIssuedToProId(id);
            nb.setEmployee(null); // DB Constraint satisfied (nullable)
        } else {
            nb.setEmployee(employeeRepository.findById(id).orElseThrow());
            nb.setIssuedToProId(null);
        }
        return nb;
    }

    // Overload for Employees (Defaults isPro = false)
    private BalanceTrack createNewBalanceTrack_(int employeeId, int academicYearId, int typeId, int createdBy) {
        return createNewBalanceTrack(employeeId, academicYearId, typeId, createdBy, false);
    }

    public List<GenericDropdownDTO> fetchCampusesByCityAndCategory(String category, Integer cityId) {

        String cat = category == null ? "" : category.toLowerCase();

        switch (cat) {
            case "school":
                return campusRepository.findSchoolCampusesByCity(cityId);

            case "college":
            case "clg":
            case "clge":
                return campusRepository.findCollegeCampusesByCity(cityId);

            default:
                return campusRepository.findAllCampusesByCity(cityId);
        }
    }

    /**
     * Validates that the sender (userId) actually owns the requested application
     * range.
     * Checks BalanceTrack for Zone/DGM employees or AdminApp for Admin/CO
     * employees.
     * Also validates that the amount matches available balances.
     *
     * @param formDto The DGM to Campus form DTO containing the range to validate
     * @throws RuntimeException if the requested range is not available, with
     *                          details of available ranges
     */
    private void validateSenderHasAvailableRange(@NonNull DgmToCampusFormDTO formDto) {
        int senderId = formDto.getUserId();
        int academicYearId = formDto.getAcademicYearId();
        Float amount = formDto.getApplication_Amount();
        int requestedStart = Integer.parseInt(formDto.getApplicationNoFrom());
        int requestedEnd = Integer.parseInt(formDto.getApplicationNoTo());

        // Validate amount is provided and positive
        if (amount == null) {
            throw new RuntimeException("Validation Failed: Application Amount cannot be null.");
        }
        if (amount < 0) {
            throw new RuntimeException("Validation Failed: Application Amount cannot be negative. Provided: " + amount);
        }

        // Validate range is valid
        if (requestedStart > requestedEnd) {
            throw new RuntimeException("Invalid range: Start number (" + requestedStart +
                    ") cannot be greater than End number (" + requestedEnd + ")");
        }

        // Check if sender is Admin/CO (has AdminApp record)
        Optional<AdminApp> adminApp = adminAppRepository.findByEmpAndYearAndAmount(
                senderId, academicYearId, amount);

        if (adminApp.isPresent()) {
            // CASE A: Admin/CO - Check against AdminApp master record
            AdminApp master = adminApp.get();

            // Validate amount matches AdminApp record
            Double masterAmount = master.getApp_amount();
            Integer masterFee = master.getApp_fee();
            boolean amountMatches = false;

            if (masterAmount != null && Math.abs(masterAmount - amount) < 0.01) {
                amountMatches = true;
            } else if (masterFee != null && Math.abs(masterFee - amount) < 0.01) {
                amountMatches = true;
            }

            if (!amountMatches) {
                throw new RuntimeException(
                        "Validation Failed: Requested amount (" + amount +
                                ") does not match Admin/CO master record. " +
                                "Master Amount: " + (masterAmount != null ? masterAmount : "null") +
                                ", Master Fee: " + (masterFee != null ? masterFee : "null"));
            }

            int masterStart = master.getAppFromNo();
            int masterEnd = master.getAppToNo();

            // CRITICAL: For Admin/CO, check balance track to get actual available ranges
            // This includes reverted apps that are back in the balance track
            List<BalanceTrack> availableBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                    academicYearId, senderId, amount);

            // Calculate what they've already distributed (for info only)
            int totalDistributed = distributionRepository
                    .sumTotalAppCountByCreatedByAndAmount(senderId, academicYearId, amount).orElse(0);

            // Check if requested range is available in balance track
            boolean rangeAvailable = false;
            java.util.List<String> availableRanges = new java.util.ArrayList<>();
            int requestedCount = requestedEnd - requestedStart + 1;
            int availableCount = 0;

            if (!availableBalances.isEmpty()) {
                // Check each balance track record to see if requested range is available
                for (BalanceTrack balance : availableBalances) {
                    Integer balanceFrom = balance.getAppFrom();
                    Integer balanceTo = balance.getAppTo();
                    if (balanceFrom != null && balanceTo != null && balanceFrom > 0 && balanceTo > 0) {
                        availableRanges.add(balanceFrom + "-" + balanceTo);

                        // Calculate overlap between requested range and balance track range
                        int overlapStart = Math.max(requestedStart, balanceFrom);
                        int overlapEnd = Math.min(requestedEnd, balanceTo);
                        if (overlapStart <= overlapEnd) {
                            availableCount += (overlapEnd - overlapStart + 1);
                            // Check if requested range is completely within this balance track range
                            if (requestedStart >= balanceFrom && requestedEnd <= balanceTo) {
                                rangeAvailable = true;
                            }
                        }
                    }
                }

                // If requested range spans multiple balance track records, check if all parts
                // are covered
                if (!rangeAvailable && availableCount == requestedCount) {
                    rangeAvailable = true;
                }
            } else {
                // No balance track records - fall back to distribution table logic (backward
                // compatibility)
                Optional<Integer> maxDistributedEnd = distributionRepository
                        .findMaxAppEndNoByCreatedByAndAmount(senderId, academicYearId, amount);

                int availableStart;
                if (maxDistributedEnd.isPresent() && maxDistributedEnd.get() >= masterStart) {
                    availableStart = maxDistributedEnd.get() + 1;
                } else {
                    availableStart = masterStart;
                }
                int availableEnd = masterEnd;
                availableRanges.add(availableStart + "-" + availableEnd);

                if (requestedStart >= availableStart && requestedEnd <= availableEnd) {
                    rangeAvailable = true;
                    availableCount = requestedCount;
                }
            }

            // Validate requested range is available
            if (!rangeAvailable || availableCount < requestedCount) {
                throw new RuntimeException(
                        "Validation Failed: You cannot distribute range " + requestedStart + "-" + requestedEnd +
                                ". Available ranges for distribution: " + availableRanges.toString() +
                                " (Master: " + masterStart + "-" + masterEnd + ", Already distributed: "
                                + totalDistributed + " applications, Available count: " + availableCount + ")");
            }

            System.out.println("DEBUG: Admin/CO validation passed - Requested: " + requestedStart + "-" + requestedEnd +
                    ", Available ranges: " + availableRanges.toString());
            return;
        }

        // CASE B: Zone/DGM - Check against BalanceTrack
        List<BalanceTrack> availableBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                academicYearId, senderId, amount);

        if (availableBalances.isEmpty()) {
            // Check if employee has balances with different amounts
            List<Float> availableAmounts = balanceTrackRepository.findAmountsByEmpIdAndAcademicYear(senderId,
                    academicYearId);
            if (availableAmounts != null && !availableAmounts.isEmpty()) {
                StringBuilder amountsList = new StringBuilder();
                for (Float amt : availableAmounts) {
                    if (amountsList.length() > 0) {
                        amountsList.append(", ");
                    }
                    amountsList.append(amt);
                }
                throw new RuntimeException(
                        "Validation Failed: You have no available applications with amount " + amount +
                                " to distribute. Available amounts for this employee: " + amountsList.toString() +
                                ". Employee ID: " + senderId + ", Academic Year: " + academicYearId);
            } else {
                throw new RuntimeException(
                        "Validation Failed: You have no available applications to distribute. " +
                                "Employee ID: " + senderId + ", Academic Year: " + academicYearId + ", Amount: "
                                + amount);
            }
        }

        // Validate amount matches the balance track amounts
        boolean amountMatches = false;
        for (BalanceTrack balance : availableBalances) {
            if (balance.getAmount() != null && Math.abs(balance.getAmount() - amount) < 0.01) {
                amountMatches = true;
                break;
            }
        }

        if (!amountMatches) {
            StringBuilder amountsList = new StringBuilder();
            for (BalanceTrack balance : availableBalances) {
                if (amountsList.length() > 0) {
                    amountsList.append(", ");
                }
                amountsList.append(balance.getAmount());
            }
            throw new RuntimeException(
                    "Validation Failed: Requested amount (" + amount +
                            ") does not match any available balance. Available amounts: " + amountsList.toString());
        }

        // Check if requested range falls within any available balance range
        boolean rangeFound = false;
        StringBuilder availableRanges = new StringBuilder();

        for (BalanceTrack balance : availableBalances) {
            int balanceStart = balance.getAppFrom();
            int balanceEnd = balance.getAppTo();
            int balanceCount = balance.getAppAvblCnt();

            if (availableRanges.length() > 0) {
                availableRanges.append(", ");
            }
            availableRanges.append(balanceStart).append("-").append(balanceEnd).append(" (Count: ").append(balanceCount)
                    .append(")");

            // Check if entire requested range is within this balance range
            if (requestedStart >= balanceStart && requestedEnd <= balanceEnd) {
                // Check if there's enough count available
                if (requestedEnd - requestedStart + 1 <= balanceCount) {
                    rangeFound = true;
                    System.out.println(
                            "DEBUG: Range validation passed - Requested: " + requestedStart + "-" + requestedEnd +
                                    ", Found in Balance: " + balanceStart + "-" + balanceEnd + " (Available: "
                                    + balanceCount + ")");
                    break;
                }
            }
        }

        if (!rangeFound) {
            throw new RuntimeException(
                    "Validation Failed: You cannot distribute range " + requestedStart + "-" + requestedEnd +
                            ". Available ranges: " + availableRanges.toString() +
                            ". Please select a range from the available ranges above.");
        }
    }

    /**
     * Updates DGM's distribution record to show combined total (DGM direct apps +
     * Campus apps)
     * This provides a "total holdings" view in the Distribution table
     */
    private void updateDgmDistributionWithCombinedCount(int dgmUserId, int academicYearId, Float amount,
            Distribution campusDistribution) {
        System.out.println("=== UPDATING DGM DISTRIBUTION WITH COMBINED COUNT - CampusService ===");
        System.out.println("DGM User ID: " + dgmUserId);
        System.out.println("Campus Distribution ID: " + campusDistribution.getAppDistributionId());
        System.out.println(
                "Campus Range: " + campusDistribution.getAppStartNo() + "-" + campusDistribution.getAppEndNo());

        // Find all active distributions received by this DGM (where DGM is the
        // receiver)
        List<Distribution> dgmDistributions = distributionRepository.findActiveHoldingsForEmp(dgmUserId,
                academicYearId);

        // Filter by amount
        dgmDistributions = dgmDistributions.stream()
                .filter(d -> d.getAmount() != null && Math.abs(d.getAmount() - amount) < 0.01)
                .filter(d -> d.getIssuedToType() != null && d.getIssuedToType().getAppIssuedId() == 3) // DGM type
                .toList();

        System.out.println("Found " + dgmDistributions.size() + " active DGM distribution(s) for DGM " + dgmUserId);

        for (Distribution dgmDist : dgmDistributions) {
            int dgmStart = (int) dgmDist.getAppStartNo();
            int dgmEnd = (int) dgmDist.getAppEndNo();

            // Check if the Campus distribution falls within this DGM's range
            int campusStart = (int) campusDistribution.getAppStartNo();
            int campusEnd = (int) campusDistribution.getAppEndNo();

            boolean campusWithinDgmRange = campusStart >= dgmStart && campusEnd <= dgmEnd;

            if (campusWithinDgmRange) {
                System.out.println(
                        "  Campus distribution falls within DGM distribution ID: " + dgmDist.getAppDistributionId());
                System.out.println("    DGM Range: " + dgmStart + "-" + dgmEnd);

                // Find all Campus distributions created by this DGM that fall within the DGM's
                // range
                List<Distribution> campusDistributions = distributionRepository.findSubDistributionsInRange(
                        dgmUserId,
                        academicYearId,
                        amount,
                        dgmStart,
                        dgmEnd);

                // Filter to only Campus distributions (Type 4) created by this DGM
                campusDistributions = campusDistributions.stream()
                        .filter(sub -> sub.getIssuedToType() != null &&
                                sub.getIssuedToType().getAppIssuedId() == 4 && // Campus type
                                sub.getCreated_by() == dgmUserId &&
                                sub.getAppStartNo() >= dgmStart &&
                                sub.getAppEndNo() <= dgmEnd)
                        .collect(java.util.stream.Collectors.toList());

                // Calculate DGM's direct apps (total DGM range minus Campus apps)
                int dgmDirectCount = (dgmEnd - dgmStart + 1);
                int totalCampusCount = 0;

                for (Distribution campusDist : campusDistributions) {
                    totalCampusCount += campusDist.getTotalAppCount();
                    System.out.println("    Campus Distribution ID: " + campusDist.getAppDistributionId() +
                            ", Range: " + campusDist.getAppStartNo() + "-" + campusDist.getAppEndNo() +
                            ", Count: " + campusDist.getTotalAppCount());
                }

                // Combined total: DGM's direct apps + Campus apps
                // Note: DGM's direct apps = total range, Campus apps are part of that range
                // So the combined total is just the DGM's full range count (which includes
                // Campus apps)
                // But we want to show: DGM direct + Campus = combined total
                // Actually, the DGM's distribution should show the total range, and Campus apps
                // are subtracted from balance
                // For the Distribution table, we want to show: total count = DGM range (which
                // includes Campus)
                // So we keep the DGM's totalAppCount as the full range count

                // However, the user wants to see the combined count in the Distribution table
                // So we'll update totalAppCount to show: DGM direct + Campus
                // But DGM direct = full range, Campus = subset of that range
                // So combined = full range (which already includes Campus)

                // Actually, I think the user wants: if DGM has 25 apps directly and 25 apps
                // with Campus,
                // the DGM's distribution should show total = 50
                // But that doesn't make sense because Campus apps are part of the DGM's range

                // Let me re-read the requirement: "that 25 and remaining in the dgm has combine
                // count"
                // I think they want: if DGM has remainder 25 apps (2710026-2710050) and
                // distributed 25 to Campus,
                // the DGM's distribution should show total = 50
                // But if Campus got 25 from the remainder, the remainder should be 0, not 25

                // Wait, maybe the scenario is:
                // - DGM received 50 apps (2710001-2710050)
                // - DGM gave 25 to Campus (2710001-2710025)
                // - DGM has remainder 25 (2710026-2710050)
                // - User wants DGM's distribution to show: total = 50 (25 with Campus + 25
                // remainder)

                // So the DGM's distribution record should show the original full range count
                // which includes both what's with Campus and what's remaining with DGM

                // CRITICAL: Skip remainder distributions created during take-back
                // Remainder distributions should show only the remainder count (what's left
                // with DGM)
                // Only update original DGM distributions, not remainders
                // Check if this is a remainder: if totalAppCount < full range count, it's
                // likely a remainder
                int fullRangeCount = dgmEnd - dgmStart + 1;
                boolean isRemainder = dgmDist.getTotalAppCount() < fullRangeCount;

                if (isRemainder) {
                    System.out.println("    ⚠️ Skipping remainder distribution ID " + dgmDist.getAppDistributionId() +
                            " (totalAppCount: " + dgmDist.getTotalAppCount() + " < full range: " + fullRangeCount
                            + ")");
                    System.out.println(
                            "    Remainder distributions should show only remainder count, not combined total");
                    continue; // Skip this distribution
                }

                // The DGM's distribution totalAppCount should be the full range (dgmEnd -
                // dgmStart + 1)
                // This already represents the combined total (includes Campus apps)
                int combinedTotal = dgmEnd - dgmStart + 1;

                System.out.println("    DGM Direct Count (full range): " + dgmDirectCount);
                System.out.println("    Campus Apps Count: " + totalCampusCount);
                System.out.println("    Combined Total (full range): " + combinedTotal);

                // Update DGM's distribution record to ensure totalAppCount reflects the full
                // range
                if (dgmDist.getTotalAppCount() != combinedTotal) {
                    System.out.println("    Updating DGM distribution totalAppCount from " + dgmDist.getTotalAppCount()
                            + " to " + combinedTotal);
                    dgmDist.setTotalAppCount(combinedTotal);
                    distributionRepository.saveAndFlush(dgmDist);
                    System.out.println("    ✅ DGM Distribution ID " + dgmDist.getAppDistributionId()
                            + " updated with combined total: " + combinedTotal);
                } else {
                    System.out.println("    ✅ DGM Distribution ID " + dgmDist.getAppDistributionId()
                            + " already has correct total: " + combinedTotal);
                }
            }
        }

        System.out.println("============================================================");
    }

}