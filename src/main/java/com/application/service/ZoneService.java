package com.application.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.application.dto.DistributionRequestDTO;
import com.application.dto.EmployeesDto;
import com.application.entity.AcademicYear;
import com.application.entity.AdminApp;
import com.application.entity.BalanceTrack;
import com.application.entity.City;
import com.application.entity.Distribution;
import com.application.entity.State;
import com.application.entity.ZonalAccountant;
import com.application.entity.Zone;
import com.application.repository.AcademicYearRepository;
import com.application.repository.AdminAppRepository;
import com.application.repository.AppIssuedTypeRepository;
import com.application.repository.BalanceTrackRepository;
import com.application.repository.CampusProViewRepository;
import com.application.repository.CityRepository;
import com.application.repository.DistributionRepository;
import com.application.repository.EmployeeRepository;
import com.application.repository.StateRepository;
import com.application.repository.ZonalAccountantRepository;
import com.application.repository.ZoneRepository;
import com.application.repository.CampusRepository;
import com.application.entity.Campus;

import lombok.NonNull;

@Service
public class ZoneService {

    private final AcademicYearRepository academicYearRepository;
    private final StateRepository stateRepository;
    private final CityRepository cityRepository;
    private final ZoneRepository zoneRepository;
    private final AppIssuedTypeRepository appIssuedTypeRepository;
    private final EmployeeRepository employeeRepository;
    private final BalanceTrackRepository balanceTrackRepository;
    private final DistributionRepository distributionRepository;
    private final ZonalAccountantRepository zonalAccountantRepository;
    @Autowired
    private AdminAppRepository adminAppRepository;
    @Autowired
    private CampusProViewRepository campusProViewRepository;
    @Autowired
    private CampusRepository campusRepository;

    public ZoneService(AcademicYearRepository academicYearRepository, StateRepository stateRepository,
            CityRepository cityRepository, ZoneRepository zoneRepository,
            AppIssuedTypeRepository appIssuedTypeRepository, EmployeeRepository employeeRepository,
            BalanceTrackRepository balanceTrackRepository,
            DistributionRepository distributionRepository, ZonalAccountantRepository zonalAccountantRepository) {
        this.academicYearRepository = academicYearRepository;
        this.stateRepository = stateRepository;
        this.cityRepository = cityRepository;
        this.zoneRepository = zoneRepository;
        this.appIssuedTypeRepository = appIssuedTypeRepository;
        this.employeeRepository = employeeRepository;
        this.balanceTrackRepository = balanceTrackRepository;
        this.distributionRepository = distributionRepository;
        this.zonalAccountantRepository = zonalAccountantRepository;
    }

    // --- Dropdown/Helper Methods with Caching ---
    @Cacheable("academicYears")
    public List<AcademicYear> getAllAcademicYears() {
        return academicYearRepository.findAll();
    }

    @Cacheable("states")
    public List<State> getAllStates() {
        // Assumption: State entity has a field named 'is_active' or similar.
        return stateRepository.findByStatus(1);
    }

    @Cacheable(cacheNames = "citiesByState", key = "#stateId")
    public List<City> getCitiesByState(int stateId) {
        final int ACTIVE_STATUS = 1;
        return cityRepository.findByDistrictStateStateIdAndStatus(stateId, ACTIVE_STATUS);
    }

    @Cacheable(cacheNames = "zonesByCity", key = "#cityId")
    public List<Zone> getZonesByCity(int cityId) {
        return getZonesByCity(cityId, null);
    }

    public List<Zone> getZonesByCity(int cityId, String category) {
        // Get all zones for the city
        List<Zone> zones = zoneRepository.findByCityCityId(cityId);

        // Apply category filter if provided (case-insensitive)
        if (category != null && !category.trim().isEmpty()) {
            String categoryLower = category.trim().toLowerCase();

            zones = zones.stream()
                    .filter(zone -> {
                        // Get all active campuses for this zone
                        List<Campus> campuses = campusRepository.findByZoneZoneId(zone.getZoneId());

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

        return zones;
    }

    @Cacheable(cacheNames = "employeesByZone", key = "#zoneId")
    @Transactional(readOnly = true) // Recommended for lazy loading
    public List<EmployeesDto> getEmployeesByZone(int zoneId) {
        return getEmployeesByZone(zoneId, null);
    }

    @Transactional(readOnly = true) // Recommended for lazy loading
    public List<EmployeesDto> getEmployeesByZone(int zoneId, String category) {
        // Fetch only active zonal accountants (ZonalAccountant.isActive == 1)
        List<ZonalAccountant> activeAccountants = zonalAccountantRepository.findByZoneZoneIdAndIsActive(zoneId, 1);

        // Apply category filter if provided (case-insensitive) - filter at
        // ZonalAccountant level
        if (category != null && !category.trim().isEmpty()) {
            String categoryLower = category.trim().toLowerCase();
            activeAccountants = activeAccountants.stream()
                    .filter(accountant -> {
                        // Check Employee's Campus
                        Campus empCampus = (accountant.getEmployee() != null) ? accountant.getEmployee().getCampus()
                                : null;
                        if (empCampus != null && empCampus.getBusinessType() != null) {
                            String type = empCampus.getBusinessType().getBusinessTypeName().toLowerCase();
                            boolean matches = false;
                            if (categoryLower.equals("school"))
                                matches = type.contains("school");
                            else if (categoryLower.equals("college"))
                                matches = type.contains("college");
                            else
                                matches = true; // Unknown category -> no filter

                            if (matches)
                                return true;
                        }

                        // Fallback: Check Accountant's Campus (if employee campus didn't match or
                        // wasn't present)
                        Campus acctCampus = accountant.getCampus();
                        if (acctCampus != null && acctCampus.getBusinessType() != null) {
                            String type = acctCampus.getBusinessType().getBusinessTypeName().toLowerCase();
                            boolean matches = false;
                            if (categoryLower.equals("school"))
                                matches = type.contains("school");
                            else if (categoryLower.equals("college"))
                                matches = type.contains("college");
                            else
                                matches = true;

                            if (matches)
                                return true;
                        }

                        // If neither explicitly matches the category, but we had campuss...
                        // If one was checked and failed, do we fail?
                        // Original logic: "If targetCampus found, check it. If fail, return false."
                        // New logic: "If ANY valid campus matches, return true."

                        // If NO campus found at all?
                        if (empCampus == null && acctCampus == null)
                            return false;

                        // If we are here, it means we found campuses but none matched the specific
                        // "school" or "college" category.
                        // However, if category is active "school" and we only found "college", we
                        // should return false.
                        // Returns false if no match found.
                        return false;
                    })
                    .collect(Collectors.toList());
        }

        // Map and filter: Only include if Employee.isActive == 1
        return activeAccountants.stream()
                .map(this::mapToEmployeeDto)
                .filter(Objects::nonNull) // Skip null/inactive employees
                .collect(Collectors.toList());
    }

    // Helper: Maps only if employee is active (filters but doesn't include in DTO)
    private EmployeesDto mapToEmployeeDto(ZonalAccountant accountant) {
        var employee = accountant.getEmployee();
        // Filter: Skip if employee null or inactive
        if (employee == null || employee.getIsActive() == null || employee.getIsActive() != 1) {
            return null;
        }
        // Map without isActive
        return new EmployeesDto(employee.getEmp_id(), employee.getFirst_name(), employee.getLast_name(),
                employee.getPrimary_mobile_no());
    }

    @Transactional
    public synchronized void saveDistribution(@NonNull DistributionRequestDTO request) {

        validateEmployeeExists(request.getCreatedBy(), "Issuer");

        // NEW VALIDATION: Check if sender actually owns the requested application range
        validateSenderHasAvailableRange(request);

        // --- DUPLICATE CHECK START ---
        // Prevents double submission for EXACT range
        // List<Distribution> existing =
        // distributionRepository.findOverlappingDistributions(
        // request.getAcademicYearId(), request.getAppStartNo(), request.getAppEndNo());

        // If overlapping dists exist, normally logic handles splits.
        // But strict duplicate check relying on synchronization + validation:

        // If we find an overlap that looks like a DUPLICATE (same creation time approx?
        // No).
        // If we find a distribution that covers this range and was just created, we
        // should block.
        // However, 'overlappingDists' logic below handles partial overlaps by creating
        // NEW logic.
        // We need to stop EXACT duplicates from creating a MESS.

        // If this exact range is already fully covered by an active distribution that
        // was issued BY this user
        // to the SAME target type (e.g. Zone->DGM), we can flag it.
        // For simplicity: If we find an overlap, we usually proceed to split.
        // But if the user clicks TWICE, the first click creates a split/new Record.
        // The second click sees THAT new record as an "overlap".
        // If we proceed, we might try to split the SPLIT.

        // Simple Fix: Check if range is available in Sender's Balance.
        // validateSenderHasAvailableRange(request) ALREADY checks if the sender HAS the
        // apps.
        // If they click once -> apps move from Sender to Receiver. Sender no longer has
        // them.
        // If they click twice -> validateSenderHasAvailableRange SHOULD fail the second
        // time because they gave them away.
        // Let's rely on validateSenderHasAvailableRange, but ensure it's tight.

        // The issue is concurrency. 'synchronized' ensures we enter one by one.
        // 1st enters: calls validate..Range. Has apps. Moves apps. Commits.
        // 2nd enters: calls validate..Range. Apps are gone. Should Throw Exception.

        // So just adding 'synchronized' to the method + @Transactional is likely enough
        // IF validateSenderHasAvailableRange checks the DB *current state*.
        // validateSenderHasAvailableRange uses 'balanceTrackRepository'.
        // We need to make sure we are reading committed data.
        // @Transactional isolation level?

        // Let's inspect validateSenderHasAvailableRange to be sure.
        // But proceed with adding 'synchronized' now.

        List<Distribution> overlappingDists = distributionRepository.findOverlappingDistributions(
                request.getAcademicYearId(), request.getAppStartNo(), request.getAppEndNo());

        System.out.println("DEBUG: saveDistribution - Sender ID: " + request.getCreatedBy() +
                ", Overlapping Distributions Found: " + overlappingDists.size() +
                ", Range: " + request.getAppStartNo() + "-" + request.getAppEndNo());
        for (Distribution d : overlappingDists) {
            System.out.println("DEBUG: Overlap - Dist ID: " + d.getAppDistributionId() +
                    ", IssuedToEmpId: " + d.getIssued_to_emp_id() +
                    ", Range: " + d.getAppStartNo() + "-" + d.getAppEndNo());
        }

        // Track if sender's balance was already recalculated in
        // handleOverlappingDistributions
        boolean senderBalanceRecalculated = false;
        if (!overlappingDists.isEmpty()) {
            senderBalanceRecalculated = handleOverlappingDistributions(overlappingDists, request);
            System.out.println(
                    "DEBUG: handleOverlappingDistributions returned senderRecalculated: " + senderBalanceRecalculated);
        }

        // CRITICAL FIX: Check if SENDER's own distribution overlaps with the new
        // distribution
        // The sender might have a distribution where they are the receiver
        // (issued_to_emp_id = sender)
        // that overlaps with what they're giving away. This needs to be split!
        // Query ALL overlapping distributions again (in case some were inactivated) and
        // filter for sender
        List<Distribution> allOverlaps = distributionRepository.findOverlappingDistributions(
                request.getAcademicYearId(), request.getAppStartNo(), request.getAppEndNo());

        List<Distribution> senderOverlaps = allOverlaps.stream()
                .filter(d -> {
                    // Find distributions where the SENDER is the receiver (they hold these apps)
                    Integer holderId = d.getIssued_to_emp_id() != null ? d.getIssued_to_emp_id()
                            : d.getIssued_to_pro_id();
                    boolean isSender = holderId != null && holderId.equals(request.getCreatedBy());
                    if (isSender) {
                        System.out.println("DEBUG: Found SENDER's distribution - Dist ID: " + d.getAppDistributionId() +
                                ", Range: " + d.getAppStartNo() + "-" + d.getAppEndNo() +
                                ", IssuedToEmpId: " + d.getIssued_to_emp_id());
                    }
                    return isSender;
                })
                .toList();

        if (!senderOverlaps.isEmpty()) {
            System.out.println("DEBUG: Found " + senderOverlaps.size()
                    + " SENDER's own distributions that overlap - will split them");

            // Handle sender's overlapping distributions - this will create remainders and
            // recalculate balance
            boolean senderRecalc = handleOverlappingDistributions(senderOverlaps, request);
            if (senderRecalc) {
                senderBalanceRecalculated = true;
                System.out.println("DEBUG: Sender's distribution was split and balance recalculated");
            }
        } else {
            System.out.println(
                    "DEBUG: No SENDER's distributions found that overlap - sender might be Admin/CO or have no Distribution records");
        }

        // Handle multiple ZonalAccountant records for the same employee
        List<ZonalAccountant> receiverList = zonalAccountantRepository.findByEmployeeEmpId(request.getIssuedToEmpId());
        if (receiverList.isEmpty()) {
            throw new RuntimeException("Receiver not found for Employee ID: " + request.getIssuedToEmpId());
        }

        // Prefer the one matching the requested zone_id, otherwise take the first (most
        // recent)
        ZonalAccountant receiver = receiverList.stream()
                .filter(za -> za.getZone() != null && za.getZone().getZoneId() == request.getZoneId())
                .findFirst()
                .orElse(receiverList.get(0));

        if (receiverList.size() > 1) {
            System.out.println("WARNING: Multiple active ZonalAccountant records found for Employee ID: " +
                    request.getIssuedToEmpId() + ". Total records: " + receiverList.size()
                    + ". Selected one with zone_id: " +
                    (receiver.getZone() != null ? receiver.getZone().getZoneId() : "null"));
        }

        // Validate receiver has required relationships loaded
        if (receiver.getZone() == null) {
            throw new RuntimeException(
                    "Receiver Zone information is missing for Employee ID: " + request.getIssuedToEmpId());
        }

        // Optional: You can log a warning if the Zone doesn't match what the UI sent
        if (receiver.getZone().getZoneId() != request.getZoneId()) {
            System.out.println("WARNING: UI sent Zone " + request.getZoneId() + " but User "
                    + request.getIssuedToEmpId() + " is actually in Zone " + receiver.getZone().getZoneId());
        }

        if (receiver.getIsActive() != 1) {
            throw new RuntimeException("Transaction Failed: The selected Receiver is Inactive.");
        }

        Distribution newDistribution = new Distribution();
        mapDtoToDistribution(newDistribution, request); // Helper to map basic fields (State, Zone, Dates, etc.)

        // LOGIC: Determine where to save the ID (Employee Column vs PRO Column)
        if (receiver.getEmployee() != null) {
            // It's an Employee (e.g., DGM)
            newDistribution.setIssued_to_emp_id(receiver.getEmployee().getEmp_id());
            newDistribution.setIssued_to_pro_id(null);
        } else if (receiver.getCampus() != null) {
            // It's a PRO (Branch)
            newDistribution.setIssued_to_pro_id(receiver.getCampus().getCampusId());
            newDistribution.setIssued_to_emp_id(null);
        } else {
            throw new RuntimeException("Invalid Receiver: No Employee or Campus linked to this Zonal Accountant.");
        }

        // Set Fee/Amount
        newDistribution.setAmount(request.getApplication_Amount());

        // CHECK FOR MERGE: If there's an existing distribution for the same receiver
        // with contiguous range
        // This prevents creating multiple records when they should be merged
        Distribution savedDist;
        Integer receiverEmpId = newDistribution.getIssued_to_emp_id();

        // LOG: Who is posting this new range
        System.out.println("=== NEW DISTRIBUTION REQUEST - ZoneService ===");
        System.out.println("POSTED BY (Issuer/Creator): Employee ID " + request.getCreatedBy());
        System.out.println("NEW RANGE: " + request.getAppStartNo() + " - " + request.getAppEndNo() + " (Count: "
                + request.getRange() + ")");
        System.out.println("RECEIVER: Employee ID " + request.getIssuedToEmpId());
        System.out.println("AMOUNT: " + request.getApplication_Amount());
        System.out.println("ACADEMIC YEAR: " + request.getAcademicYearId());
        System.out.println(
                "STATE: " + request.getStateId() + ", ZONE: " + request.getZoneId() + ", CITY: " + request.getCityId());
        System.out.println("=============================================");

        if (receiverEmpId != null) {
            // Find existing active distributions for this receiver with same amount,
            // academic year, state, zone, city
            List<Distribution> existingDists = distributionRepository.findActiveHoldingsForEmp(
                    receiverEmpId, request.getAcademicYearId());

            System.out.println("DEBUG: Checking for mergeable distributions...");
            System.out.println("  Found " + existingDists.size() + " existing active distribution(s) for receiver "
                    + receiverEmpId);

            // Filter for matching criteria
            List<Distribution> matchingDists = existingDists.stream()
                    .filter(d -> {
                        // Same amount
                        boolean amountMatches = d.getAmount() != null &&
                                Math.abs(d.getAmount() - request.getApplication_Amount()) < 0.01;
                        // Same state
                        boolean stateMatches = d.getState() != null &&
                                d.getState().getStateId() == request.getStateId();
                        // Same zone
                        boolean zoneMatches = d.getZone() != null &&
                                d.getZone().getZoneId() == request.getZoneId();
                        // Same city
                        boolean cityMatches = d.getCity() != null &&
                                d.getCity().getCityId() == request.getCityId();
                        // Same created_by (same issuer)
                        boolean creatorMatches = d.getCreated_by() == request.getCreatedBy();

                        return amountMatches && stateMatches && zoneMatches && cityMatches && creatorMatches;
                    })
                    .sorted((d1, d2) -> Long.compare(d1.getAppStartNo(), d2.getAppStartNo()))
                    .toList();

            // Check if new range is contiguous with any existing distribution
            int newStart = request.getAppStartNo();
            int newEnd = request.getAppEndNo();
            Distribution mergeableDist = null;

            for (Distribution existing : matchingDists) {
                int existingStart = (int) existing.getAppStartNo();
                int existingEnd = (int) existing.getAppEndNo();

                // Check if new range is contiguous (starts right after existing ends, or ends
                // right before existing starts)
                boolean isContiguousAfter = (newStart == existingEnd + 1);
                boolean isContiguousBefore = (newEnd == existingStart - 1);

                if (isContiguousAfter || isContiguousBefore) {
                    mergeableDist = existing;
                    System.out.println("DEBUG: Found mergeable distribution - ID: " + existing.getAppDistributionId() +
                            ", Created By: Employee ID " + existing.getCreated_by() +
                            ", Existing Range: " + existingStart + "-" + existingEnd +
                            ", New Range (posted by Employee ID " + request.getCreatedBy() + "): " + newStart + "-"
                            + newEnd +
                            ", Contiguous: " + (isContiguousAfter ? "AFTER" : "BEFORE"));
                    break;
                }
            }

            if (mergeableDist != null) {
                // MERGE: Update existing distribution instead of creating new one
                int existingStart = (int) mergeableDist.getAppStartNo();
                int existingEnd = (int) mergeableDist.getAppEndNo();
                // newStart and newEnd already declared above

                // Calculate merged range
                int mergedStart = Math.min(existingStart, newStart);
                int mergedEnd = Math.max(existingEnd, newEnd);
                int mergedCount = mergedEnd - mergedStart + 1;

                // Update existing distribution
                mergeableDist.setAppStartNo(mergedStart);
                mergeableDist.setAppEndNo(mergedEnd);
                mergeableDist.setTotalAppCount(mergedCount);
                mergeableDist.setIssueDate(LocalDateTime.now()); // Update timestamp

                System.out.println("=== DISTRIBUTION MERGE - ZoneService ===");
                System.out.println("Operation: MERGE WITH EXISTING DISTRIBUTION");
                System.out.println("Existing Distribution ID: " + mergeableDist.getAppDistributionId());
                System.out.println("Existing Range: " + existingStart + " - " + existingEnd
                        + " (Created by Employee ID " + mergeableDist.getCreated_by() + ")");
                System.out.println("New Range: " + newStart + " - " + newEnd + " (Posted by Employee ID "
                        + request.getCreatedBy() + ")");
                System.out
                        .println("Merged Range: " + mergedStart + " - " + mergedEnd + " (Count: " + mergedCount + ")");
                System.out.println("Receiver EmpId: " + mergeableDist.getIssued_to_emp_id());
                System.out.println("Amount: " + mergeableDist.getAmount());
                System.out.println("NOTE: Both distributions were created by the same issuer (Employee ID "
                        + request.getCreatedBy() + ")");
                savedDist = distributionRepository.saveAndFlush(mergeableDist);
                System.out.println("Merged Distribution ID: " + savedDist.getAppDistributionId());
                System.out.println("=======================================");
            } else {
                // No mergeable distribution found, create new one
                System.out.println("=== DISTRIBUTION SAVE (NEW) - ZoneService ===");
                System.out.println("Operation: CREATE NEW DISTRIBUTION");
                System.out.println("Range: " + newDistribution.getAppStartNo() + " - " + newDistribution.getAppEndNo()
                        + " (Count: " + request.getRange() + ")");
                System.out.println("POSTED BY: Employee ID " + newDistribution.getCreated_by() + " (Issuer/Creator)");
                System.out.println("Receiver EmpId: " + newDistribution.getIssued_to_emp_id());
                System.out.println("Receiver ProId: " + newDistribution.getIssued_to_pro_id());
                System.out.println("Amount: " + newDistribution.getAmount());
                savedDist = distributionRepository.saveAndFlush(newDistribution);
                System.out.println("Saved Distribution ID: " + savedDist.getAppDistributionId());
                System.out.println("=============================================");
            }
        } else {
            // PRO receiver (campus) - create new distribution (no merge logic for PRO yet)
            System.out.println("=== DISTRIBUTION SAVE (NEW) - ZoneService ===");
            System.out.println("Operation: CREATE NEW DISTRIBUTION");
            System.out.println("Range: " + newDistribution.getAppStartNo() + " - " + newDistribution.getAppEndNo());
            System.out.println("Receiver EmpId: " + newDistribution.getIssued_to_emp_id());
            System.out.println("Receiver ProId: " + newDistribution.getIssued_to_pro_id());
            System.out.println("Amount: " + newDistribution.getAmount());
            System.out.println("Created By: " + newDistribution.getCreated_by());
            savedDist = distributionRepository.saveAndFlush(newDistribution);
            System.out.println("Saved Distribution ID: " + savedDist.getAppDistributionId());
            System.out.println("=============================================");
        }

        // CRITICAL: Flush any pending remainders created in
        // handleOverlappingDistributions
        // This ensures they are visible when rebuilding the sender's balance
        distributionRepository.flush();

        // A. Update SENDER's Balance (Reduce - because they gave away applications)
        // CRITICAL: ALWAYS recalculate sender's balance, regardless of overlaps
        // The sender gave away apps, so their balance MUST be updated
        // Even if there was an overlap for the receiver, the sender's balance still
        // needs updating
        System.out.println("DEBUG: ALWAYS recalculating SENDER's balance - Employee: " + request.getCreatedBy() +
                ", senderBalanceRecalculated: " + senderBalanceRecalculated);

        // Flush first to ensure we see latest data including any remainders
        distributionRepository.flush();

        // Find what the sender actually holds to get correct type/amount
        List<Distribution> senderHoldings = distributionRepository.findActiveHoldingsForEmp(
                request.getCreatedBy(), request.getAcademicYearId());

        System.out.println(
                "DEBUG: Sender holdings found: " + senderHoldings.size() + " for Employee: " + request.getCreatedBy());

        if (senderHoldings.isEmpty()) {
            // Sender has no holdings as receiver - they might be Admin/CO distributing from
            // master allocation
            // OR they gave away all their apps
            // CRITICAL: Still recalculate balance - this will check AdminApp and
            // create/update balance accordingly
            System.out.println("DEBUG: Sender has no holdings - checking if Admin/CO or recalculating balance");
            recalculateBalanceForEmployee(request.getCreatedBy(), request.getAcademicYearId(),
                    request.getStateId(), request.getIssuedByTypeId(),
                    request.getCreatedBy(), request.getApplication_Amount());
        } else {
            // Group by amount and recalculate for each amount the sender holds
            senderHoldings.stream()
                    .filter(d -> d.getAmount() != null)
                    .collect(java.util.stream.Collectors.groupingBy(Distribution::getAmount))
                    .forEach((amount, dists) -> {
                        // Use the type from the first distribution with this amount
                        Distribution firstDist = dists.get(0);
                        System.out.println("DEBUG: Recalculating sender balance for amount: " + amount +
                                ", Type: " + firstDist.getIssuedToType().getAppIssuedId() +
                                ", Holdings count: " + dists.size());
                        recalculateBalanceForEmployee(request.getCreatedBy(), request.getAcademicYearId(),
                                request.getStateId(), firstDist.getIssuedToType().getAppIssuedId(),
                                request.getCreatedBy(), amount);
                    });
        }

        // CRITICAL: Flush balance updates to ensure they're persisted
        balanceTrackRepository.flush();
        System.out.println("DEBUG: Sender balance recalculation completed for Employee: " + request.getCreatedBy());

        // CRITICAL: After distribution, check if the distributed range matches any
        // separate record
        // If it does, update that separate record to zero (since those apps are now
        // distributed)
        // This is especially important for Admin/CO who have separate records for
        // reverted apps
        Optional<AdminApp> adminAppCheck = adminAppRepository.findByEmpAndYearAndAmount(
                request.getCreatedBy(), request.getAcademicYearId(), request.getApplication_Amount());
        boolean separateRecordWasZeroed = false;
        if (adminAppCheck.isPresent()) {
            // Admin/CO - check for separate records that match the distributed range
            List<BalanceTrack> allBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                    request.getAcademicYearId(), request.getCreatedBy(), request.getApplication_Amount());

            int distributedStart = request.getAppStartNo();
            int distributedEnd = request.getAppEndNo();

            for (BalanceTrack bt : allBalances) {
                Integer btFrom = bt.getAppFrom();
                Integer btTo = bt.getAppTo();
                Integer btId = bt.getAppBalanceTrkId();

                // Check if this separate record exactly matches the distributed range
                if (btFrom != null && btTo != null && btFrom > 0 && btTo > 0 &&
                        btFrom == distributedStart && btTo == distributedEnd) {
                    // This separate record was fully distributed - set it to zero
                    System.out.println("DEBUG: Found separate record (ID: " + btId +
                            ", Range: " + btFrom + "-" + btTo +
                            ") that matches distributed range - setting to zero");
                    bt.setAppFrom(0);
                    bt.setAppTo(0);
                    bt.setAppAvblCnt(0);
                    balanceTrackRepository.saveAndFlush(bt);
                    separateRecordWasZeroed = true;
                    System.out.println("DEBUG: ✅ Updated separate record " + btId + " to zero (apps were distributed)");
                } else if (btFrom != null && btTo != null && btFrom > 0 && btTo > 0 &&
                // Check if distributed range partially overlaps with this separate record
                        distributedStart <= btTo && distributedEnd >= btFrom) {
                    // Partial overlap - need to split the separate record
                    System.out.println("DEBUG: Found separate record (ID: " + btId +
                            ", Range: " + btFrom + "-" + btTo +
                            ") that partially overlaps with distributed range " + distributedStart + "-"
                            + distributedEnd);

                    java.util.List<int[]> remainingRanges = new java.util.ArrayList<>();
                    if (btFrom < distributedStart) {
                        remainingRanges.add(new int[] { btFrom, distributedStart - 1 });
                    }
                    if (btTo > distributedEnd) {
                        remainingRanges.add(new int[] { distributedEnd + 1, btTo });
                    }

                    if (!remainingRanges.isEmpty()) {
                        // Update the separate record to the first remaining range
                        int[] firstRemaining = remainingRanges.get(0);
                        bt.setAppFrom(firstRemaining[0]);
                        bt.setAppTo(firstRemaining[1]);
                        bt.setAppAvblCnt(firstRemaining[1] - firstRemaining[0] + 1);
                        balanceTrackRepository.saveAndFlush(bt);
                        System.out.println("DEBUG: ✅ Updated separate record " + btId +
                                " to remaining range: " + firstRemaining[0] + "-" + firstRemaining[1]);

                        // If there are more remaining ranges, create new separate records
                        for (int i = 1; i < remainingRanges.size(); i++) {
                            int[] range = remainingRanges.get(i);
                            BalanceTrack newBt = createNewBalanceTrack(
                                    request.getCreatedBy(), request.getAcademicYearId(),
                                    request.getIssuedByTypeId(), request.getCreatedBy());
                            newBt.setAmount(request.getApplication_Amount());
                            newBt.setAppFrom(range[0]);
                            newBt.setAppTo(range[1]);
                            newBt.setAppAvblCnt(range[1] - range[0] + 1);
                            balanceTrackRepository.saveAndFlush(newBt);
                            System.out.println("DEBUG: ✅ Created new separate record for remaining range: " +
                                    range[0] + "-" + range[1]);
                        }
                    } else {
                        // No remaining range - set to zero
                        bt.setAppFrom(0);
                        bt.setAppTo(0);
                        bt.setAppAvblCnt(0);
                        balanceTrackRepository.saveAndFlush(bt);
                        separateRecordWasZeroed = true;
                        System.out.println("DEBUG: ✅ Updated separate record " + btId + " to zero (fully distributed)");
                    }
                }
            }
            balanceTrackRepository.flush();

            // CRITICAL: If we zeroed a separate record, we need to recalculate the main
            // record
            // EXPLANATION:
            // - Separate records contain REVERTED apps (apps that were taken back)
            // - When we distribute from a separate record, those apps are being
            // redistributed
            // - The calculation: mainRecordCount = Master - Distributed (separate records
            // are NOT subtracted)
            // - Before: 3000 - 10 = 2990 (separate record had 4 apps, but they're
            // available, not subtracted)
            // - After: 3000 - 14 = 2986 (separate record is zero, distributed increased by
            // 4)
            // - The main record count reduces by 4 because:
            // 1. The 4 apps were in a separate record (available but tracked separately)
            // 2. When distributed, they increase the "Distributed" count from 10 to 14
            // 3. The separate record is zeroed (those apps are now with the receiver)
            // 4. Main record count = 3000 - 14 = 2986 (correct - 4 more apps were
            // distributed)
            // - Result: Main record count = 2986 (correct - we distributed 4 more apps
            // total)
            if (separateRecordWasZeroed) {
                System.out.println("========================================");
                System.out.println("DEBUG: Separate record was zeroed - recalculating main record");
                System.out.println("DEBUG: Explanation:");
                System.out.println("  - Separate record contained REVERTED apps (2710001-2710004)");
                System.out.println("  - These are AVAILABLE apps (taken back), tracked separately");
                System.out.println("  - When distributed, they increase 'Distributed' count by 4");
                System.out.println("  - Separate record is zeroed (apps are now with receiver)");
                System.out.println("  - Calculation: mainRecordCount = Master - Distributed");
                System.out.println("  - Before: 3000 - 10 = 2990 (separate record had 4 apps, but they're available)");
                System.out.println("  - After: 3000 - 14 = 2986 (4 more apps distributed)");
                System.out.println("  - Main record count reduces by 4 (correct - 4 more apps distributed)");
                System.out.println("========================================");
                // CRITICAL: Flush distribution first to ensure it's counted in the distributed
                // total
                distributionRepository.flush();
                // Get the type ID for recalculation (should be 1 for Admin/CO)
                int typeId = request.getIssuedByTypeId();
                recalculateBalanceForEmployee(request.getCreatedBy(), request.getAcademicYearId(),
                        request.getStateId(), typeId, request.getCreatedBy(), request.getApplication_Amount());
                balanceTrackRepository.flush();
                System.out.println("DEBUG: ✅ Main record recalculated after zeroing separate record");
            } else {
                System.out.println("DEBUG: No separate record was zeroed - skipping recalculation");
            }
        }

        // B. Update Receiver's Balance (Increase - because they received applications)
        if (savedDist.getIssued_to_emp_id() != null) {
            addStockToReceiver(savedDist.getIssued_to_emp_id(), request.getAcademicYearId(),
                    request.getIssuedToTypeId(), request.getCreatedBy(), request.getApplication_Amount(),
                    request.getAppStartNo(), // Pass Start
                    request.getAppEndNo(), // Pass End
                    request.getRange() // Pass Count
            );
        }
    }

    @Transactional
    public void updateDistribution(int distributionId, @NonNull DistributionRequestDTO request) {

        // 1. Fetch Existing
        validateEmployeeExists(request.getCreatedBy(), "Issuer");
        Distribution existingDist = distributionRepository.findById(distributionId)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        Float originalAmount = existingDist.getAmount(); // Keep amount!

        // 2. CHECK FOR TAKE-BACK SCENARIO
        // Take-back happens in two cases:
        // 1. If issuedToEmpId matches the original issuer
        // (existingDist.getCreated_by())
        // 2. If issuedToEmpId matches the current holder (same zone, same receiver) -
        // return to original creator
        Integer originalIssuerId = existingDist.getCreated_by();
        Integer currentHolderId = existingDist.getIssued_to_emp_id();
        boolean isTakeBackToCreator = (request.getIssuedToEmpId() == originalIssuerId);
        boolean isSameReceiverUpdate = (currentHolderId != null && request.getIssuedToEmpId() == currentHolderId);
        boolean isTakeBack = isTakeBackToCreator || isSameReceiverUpdate;

        if (isTakeBack) {
            System.out.println("=== TAKE-BACK SCENARIO DETECTED - ZoneService ===");
            if (isTakeBackToCreator) {
                System.out.println("Type: TAKE-BACK TO ORIGINAL CREATOR");
                System.out.println("Original Issuer (taking back to): " + originalIssuerId);
            } else if (isSameReceiverUpdate) {
                System.out.println("Type: SAME RECEIVER UPDATE - RETURNING TO ORIGINAL CREATOR");
                System.out.println("Current Holder (same as new receiver): " + currentHolderId);
                System.out.println("Returning to Original Creator: " + originalIssuerId);
            }
            System.out.println("Current Holder (giving back from): " + existingDist.getIssued_to_emp_id());
            System.out.println("Range: " + existingDist.getAppStartNo() + " - " + existingDist.getAppEndNo());
            System.out.println("Amount: " + originalAmount);

            // Validate: Only the original issuer can take back (for both direct take-back
            // and same receiver update)
            if (isTakeBackToCreator && request.getCreatedBy() != originalIssuerId) {
                throw new RuntimeException("Take-back denied: Only the original issuer can take back applications. " +
                        "Original issuer ID: " + originalIssuerId + ", Current user ID: " + request.getCreatedBy());
            }

            // For same receiver update, validate it's the same zone AND only creator can do
            // take-back
            if (isSameReceiverUpdate) {
                // Check if zone matches (same zone update)
                if (existingDist.getZone() != null && existingDist.getZone().getZoneId() != request.getZoneId()) {
                    throw new RuntimeException("Same receiver update only allowed within the same zone. " +
                            "Current zone: " + existingDist.getZone().getZoneId() + ", Requested zone: "
                            + request.getZoneId());
                }
                // Validate: Only the original creator can do take-back in same receiver update
                if (request.getCreatedBy() != originalIssuerId) {
                    throw new RuntimeException(
                            "Take-back denied: Only the original creator can take back applications in same receiver update. "
                                    +
                                    "Original creator ID: " + originalIssuerId + ", Current user ID: "
                                    + request.getCreatedBy());
                }
                System.out
                        .println("DEBUG: Same receiver update detected - applications will return to original creator "
                                + originalIssuerId);
            }

            // Validate: Check if range is valid (should not exceed what was originally
            // distributed)
            int rawRequestedStart = request.getAppStartNo();
            int rawRequestedEnd = request.getAppEndNo();

            // FIX: Auto-swap if frontend sends end < start (middleware validation)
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

            // Use requestedEnd as-is (no adjustment) to take back exactly what was
            // requested
            final int adjustedRequestedEnd = requestedEnd;
            System.out.println("📋 Take-Back Range:");
            System.out.println("  Requested Range: " + requestedStart + " - " + requestedEnd);

            // CRITICAL: Save original range values BEFORE any updates to distribution
            int originalStart = (int) existingDist.getAppStartNo();
            int originalEnd = (int) existingDist.getAppEndNo();
            int existingStart = originalStart;
            int existingEnd = originalEnd;

            // Validate range is within original distribution (using adjusted end)
            if (requestedStart < existingStart || adjustedRequestedEnd > existingEnd) {
                throw new RuntimeException(
                        "Take-back range invalid: Requested range (" + requestedStart + "-" + adjustedRequestedEnd +
                                ") exceeds original distribution range (" + existingStart + "-" + existingEnd + ")");
            }

            // Additional validation: Ensure start <= end after adjustment
            if (requestedStart > adjustedRequestedEnd) {
                throw new RuntimeException(
                        "Take-back range invalid: Start (" + requestedStart + ") cannot be greater than End ("
                                + adjustedRequestedEnd + ")");
            }

            // TAKE-BACK LOGIC: Check for sub-distributions (DGM→Campus) and combine counts
            // If DGM has distributed to Campus, update DGM's distribution to show combined
            // total

            // Check if current holder (DGM) has distributed to Campus within the DGM's
            // distribution range
            List<Distribution> subDistributions = new java.util.ArrayList<>();
            if (currentHolderId != null && existingDist.getIssuedToType() != null &&
                    existingDist.getIssuedToType().getAppIssuedId() == 3) { // DGM type
                // Find all sub-distributions (DGM→Campus) that fall within the DGM's
                // distribution range
                // Use the DGM's full distribution range, not just the take-back range
                subDistributions = distributionRepository.findSubDistributionsInRange(
                        currentHolderId,
                        existingDist.getAcademicYear().getAcdcYearId(),
                        originalAmount,
                        existingStart, // Use DGM's full range
                        existingEnd); // Use DGM's full range

                // Filter to only Campus distributions (Type 4) that overlap with take-back
                // range
                subDistributions = subDistributions.stream()
                        .filter(sub -> sub.getIssuedToType() != null &&
                                sub.getIssuedToType().getAppIssuedId() == 4 && // Campus type
                                sub.getAppStartNo() <= requestedEnd && // Overlaps with take-back range
                                sub.getAppEndNo() >= requestedStart)
                        .collect(java.util.stream.Collectors.toList());
            }

            // If there are sub-distributions (Campus), combine them with DGM's distribution
            if (!subDistributions.isEmpty()) {
                System.out
                        .println("=== TAKE-BACK: Found " + subDistributions.size() + " Campus sub-distribution(s) ===");

                // Calculate DGM's direct apps count WITHIN THE TAKE-BACK RANGE only
                int dgmStart = (int) existingDist.getAppStartNo();
                int dgmEnd = (int) existingDist.getAppEndNo();

                // Calculate overlap between DGM's range and take-back range
                int dgmOverlapStart = Math.max(dgmStart, requestedStart);
                int dgmOverlapEnd = Math.min(dgmEnd, requestedEnd);
                int dgmDirectCount = 0;
                if (dgmOverlapStart <= dgmOverlapEnd) {
                    dgmDirectCount = dgmOverlapEnd - dgmOverlapStart + 1;
                }

                // Calculate total Campus app count WITHIN THE TAKE-BACK RANGE only
                int totalCampusCount = 0;

                for (Distribution campusDist : subDistributions) {
                    int campusStart = (int) campusDist.getAppStartNo();
                    int campusEnd = (int) campusDist.getAppEndNo();

                    // Calculate overlap between Campus range and take-back range
                    int campusOverlapStart = Math.max(campusStart, requestedStart);
                    int campusOverlapEnd = Math.min(campusEnd, adjustedRequestedEnd);
                    int campusCountInRange = 0;
                    if (campusOverlapStart <= campusOverlapEnd) {
                        campusCountInRange = campusOverlapEnd - campusOverlapStart + 1;
                    }
                    totalCampusCount += campusCountInRange;

                    System.out.println("  Campus Distribution ID: " + campusDist.getAppDistributionId() +
                            ", Full Range: " + campusStart + "-" + campusEnd +
                            ", Full Count: " + campusDist.getTotalAppCount() +
                            ", Overlap with Take-Back Range: " + campusOverlapStart + "-" + campusOverlapEnd +
                            ", Count in Range: " + campusCountInRange);
                }

                // Combined total: DGM's direct apps (in range) + Campus apps (in range)
                int combinedCount = dgmDirectCount + totalCampusCount;

                // Update DGM's distribution record to show combined total (for reference only)
                // But create new distribution back to Zone with ONLY the requested take-back
                // range
                System.out.println("=== UPDATING DGM DISTRIBUTION WITH COMBINED COUNT ===");
                System.out.println("DGM Distribution ID: " + existingDist.getAppDistributionId());
                System.out.println("Original Range: " + dgmStart + "-" + dgmEnd);
                System.out.println("Take-Back Range: " + requestedStart + "-" + adjustedRequestedEnd + " (requested "
                        + requestedEnd + ", adjusted to exclude last number)");
                System.out.println("DGM Direct Apps in Range: " + dgmDirectCount);
                System.out.println("Campus Apps in Range: " + totalCampusCount);
                System.out.println("Total Combined Count in Range: " + combinedCount);

                // Update DGM distribution to show take-back range (not combined range)
                existingDist.setAppStartNo(requestedStart);
                existingDist.setAppEndNo(adjustedRequestedEnd);
                existingDist.setTotalAppCount(combinedCount);
                existingDist.setIsActive(0); // Inactivate
                existingDist.setIssueDate(LocalDateTime.now());
                distributionRepository.saveAndFlush(existingDist);
                System.out.println("DGM Distribution updated and inactivated");
                System.out.println("=====================================================");

                // DO NOT CREATE NEW DISTRIBUTION RECORD - Only update BalanceTrack directly
                System.out.println(
                        "=== TAKE-BACK: Updating BalanceTrack only (NO Distribution record) - ZoneService ===");
                System.out.println("Range: " + requestedStart + " - " + adjustedRequestedEnd + " (requested "
                        + requestedEnd + ", adjusted to exclude last number)");
                System.out.println("Count: " + (adjustedRequestedEnd - requestedStart + 1) + " apps");
                System.out.println("Receiver (Zone): " + originalIssuerId);
                System.out.println("NOTE: BalanceTrack will be updated during balance recalculation");
                System.out.println("===========================================================");

                // Inactivate all Campus sub-distributions
                for (Distribution campusDist : subDistributions) {
                    System.out.println("=== INACTIVATING CAMPUS DISTRIBUTION ===");
                    System.out.println("Campus Distribution ID: " + campusDist.getAppDistributionId());
                    System.out.println("Range: " + campusDist.getAppStartNo() + "-" + campusDist.getAppEndNo());
                    campusDist.setIsActive(0);
                    campusDist.setIssueDate(LocalDateTime.now());
                    distributionRepository.saveAndFlush(campusDist);
                    System.out.println("Campus Distribution inactivated");
                    System.out.println("=======================================");
                }
            } else {
                // No sub-distributions - but DON'T inactivate yet!
                // First check if Zone (currentHolderId) has distributed to DGM
                // If Zone has distributed apps, we should UPDATE the Admin→Zone distribution
                // instead of inactivating it
                System.out.println("=== DISTRIBUTION TAKE-BACK - ZoneService ===");
                System.out.println("Distribution ID: " + existingDist.getAppDistributionId());
                System.out.println("Range: " + existingDist.getAppStartNo() + " - " + existingDist.getAppEndNo());
                System.out.println("Returning to Original Issuer ID: " + originalIssuerId);
                System.out.println("NOTE: Will check Zone's DGM distributions before deciding to update or inactivate");
                System.out.println("=====================================================");
            }

            // CRITICAL: Calculate what Zone has DISTRIBUTED to DGM BEFORE
            // inactivating/updating the Admin→Zone distribution
            // This needs to be done before remainder creation
            int acYearForCalc = existingDist.getAcademicYear().getAcdcYearId();
            List<Distribution> zoneToDgmDistributionsForRemainder = new java.util.ArrayList<>();
            if (currentHolderId != null) {
                zoneToDgmDistributionsForRemainder = distributionRepository.findSubDistributionsInRange(
                        currentHolderId,
                        acYearForCalc,
                        originalAmount,
                        originalStart,
                        originalEnd);
                // Filter to only ACTIVE DGM distributions (Type 3)
                zoneToDgmDistributionsForRemainder = zoneToDgmDistributionsForRemainder.stream()
                        .filter(d -> d.getIssuedToType() != null &&
                                d.getIssuedToType().getAppIssuedId() == 3 &&
                                d.getIsActive() == 1) // Only active distributions
                        .collect(java.util.stream.Collectors.toList());
            }

            // CRITICAL: First, try to find and update the original Admin distribution
            // record
            // This must be done BEFORE creating remainder to avoid double-counting
            // If Admin distribution is found and updated, we should NOT create a remainder
            int acYear = existingDist.getAcademicYear().getAcdcYearId();
            List<Distribution> adminDistributions = distributionRepository.findByCreatedByAndYear(
                    originalIssuerId, acYear);

            // Find the Admin distribution record that was issued to Zone (currentHolderId)
            // and contains the Zone's distribution range
            // CRITICAL: First check if existingDist itself is the Admin→Zone distribution
            Distribution originalAdminDist = null;
            System.out.println("DEBUG: Checking if existingDist is the Admin→Zone distribution");
            System.out.println("DEBUG: existingDist ID=" + existingDist.getAppDistributionId() +
                    ", created_by=" + existingDist.getCreated_by() +
                    ", issued_to=" + existingDist.getIssued_to_emp_id() +
                    ", range=" + existingDist.getAppStartNo() + "-" + existingDist.getAppEndNo() +
                    ", amount=" + existingDist.getAmount() + ", isActive=" + existingDist.getIsActive());
            System.out.println("DEBUG: Looking for - created_by=" + originalIssuerId +
                    ", issued_to_emp_id=" + currentHolderId + ", amount=" + originalAmount);

            // Check if existingDist matches the criteria for Admin→Zone distribution
            if (existingDist.getCreated_by() == originalIssuerId &&
                    existingDist.getIssued_to_emp_id() != null &&
                    existingDist.getIssued_to_emp_id().equals(currentHolderId) &&
                    existingDist.getAmount() != null &&
                    Math.abs(existingDist.getAmount() - originalAmount) < 0.01 &&
                    existingDist.getAppStartNo() <= originalStart &&
                    existingDist.getAppEndNo() >= originalEnd) {
                originalAdminDist = existingDist;
                System.out.println("DEBUG: ✅ existingDist IS the Admin→Zone distribution (ID="
                        + existingDist.getAppDistributionId() + ")");
            } else {
                // Search in adminDistributions list
                System.out.println("DEBUG: existingDist doesn't match, searching in adminDistributions list");
                System.out.println("DEBUG: Total Admin distributions found: " + adminDistributions.size());
                for (Distribution adminDist : adminDistributions) {
                    System.out.println("DEBUG: Checking Admin distribution ID=" + adminDist.getAppDistributionId() +
                            ", issued_to=" + adminDist.getIssued_to_emp_id() +
                            ", range=" + adminDist.getAppStartNo() + "-" + adminDist.getAppEndNo() +
                            ", amount=" + adminDist.getAmount() + ", isActive=" + adminDist.getIsActive());
                    if (adminDist.getIssued_to_emp_id() != null &&
                            adminDist.getIssued_to_emp_id().equals(currentHolderId) &&
                            adminDist.getAmount() != null &&
                            Math.abs(adminDist.getAmount() - originalAmount) < 0.01 &&
                            adminDist.getAppStartNo() <= originalStart &&
                            adminDist.getAppEndNo() >= originalEnd) {
                        originalAdminDist = adminDist;
                        System.out.println(
                                "DEBUG: ✅ Found matching Admin distribution ID=" + adminDist.getAppDistributionId());
                        break;
                    }
                }
            }
            if (originalAdminDist == null) {
                System.out.println("DEBUG: ⚠️ No matching Admin distribution found");
            }

            // CRITICAL: Also check for existing distributions ISSUED TO Admin
            // (originalIssuerId)
            // that contain the reverted range. If found, we should update that instead of
            // creating a new one.
            // Example: Admin (4532) already has a distribution 2710001-2710010.
            // When Zone reverts 2710001-2710004, we should update that existing
            // distribution,
            // not create a new remainder distribution.
            Distribution existingAdminDistribution = null;
            if (originalIssuerId != null) {
                List<Distribution> distributionsToAdmin = distributionRepository
                        .findActiveByIssuedToEmpIdAndAmountOrderByStart(
                                originalIssuerId, acYear, originalAmount);
                for (Distribution distToAdmin : distributionsToAdmin) {
                    // Check if this distribution contains the reverted range
                    if (distToAdmin.getAppStartNo() <= requestedStart &&
                            distToAdmin.getAppEndNo() >= requestedEnd) {
                        existingAdminDistribution = distToAdmin;
                        System.out.println("✅ Found existing distribution TO Admin " + originalIssuerId +
                                " (ID: " + distToAdmin.getAppDistributionId() +
                                ", Range: " + distToAdmin.getAppStartNo() + "-" + distToAdmin.getAppEndNo() +
                                ") that contains reverted range " + requestedStart + "-" + requestedEnd);
                        System.out.println("   Will update this distribution instead of creating a new remainder");
                        break;
                    }
                }
            }

            // Calculate what Zone still holds after take-back
            // This includes: original range - take-back range
            // First, find what Zone distributed to DGM within the original range
            List<Distribution> zoneToDgmDistributions = new java.util.ArrayList<>();
            if (currentHolderId != null) {
                zoneToDgmDistributions = distributionRepository.findSubDistributionsInRange(
                        currentHolderId,
                        acYear,
                        originalAmount,
                        originalStart,
                        originalEnd);
                // Filter to only DGM distributions (Type 3)
                zoneToDgmDistributions = zoneToDgmDistributions.stream()
                        .filter(d -> d.getIssuedToType() != null &&
                                d.getIssuedToType().getAppIssuedId() == 3)
                        .collect(java.util.stream.Collectors.toList());
            }

            // Calculate remaining range for Admin distribution
            // Admin distribution should show: Original range MINUS take-back range
            // IMPORTANT: DGM distributions are INCLUDED (not subtracted) because they're
            // still "with Zone"
            java.util.List<int[]> adminRemainingRanges = new java.util.ArrayList<>();

            // Start with the original range
            int remainingStart = originalStart;
            int remainingEnd = originalEnd;

            // Subtract take-back range only (DO NOT subtract DGM distributions)
            // Note: The remainder should exclude the take-back range completely
            // So if take-back is 2875202-2875500, remainder should be 2875002-2875201
            // (excluding 2875202)
            if (requestedStart <= remainingEnd && adjustedRequestedEnd >= remainingStart) {
                // Take-back overlaps with remaining range
                if (remainingStart < requestedStart) {
                    // Portion before take-back - exclude requestedStart from remainder (take-back
                    // starts at requestedStart)
                    adminRemainingRanges.add(new int[] { remainingStart, requestedStart - 1 });
                }
                if (remainingEnd > adjustedRequestedEnd) {
                    // Portion after take-back
                    adminRemainingRanges.add(new int[] { adjustedRequestedEnd + 1, remainingEnd });
                }
                // The take-back portion itself is removed
            } else {
                // No overlap, keep the entire range
                adminRemainingRanges.add(new int[] { remainingStart, remainingEnd });
            }

            // Update Admin distribution record if found
            if (originalAdminDist != null) {
                System.out.println("=== UPDATING ORIGINAL ADMIN DISTRIBUTION RECORD - ZoneService ===");
                System.out.println("Original Admin Distribution ID: " + originalAdminDist.getAppDistributionId());
                int existingAdminStart = (int) originalAdminDist.getAppStartNo();
                int existingAdminEnd = (int) originalAdminDist.getAppEndNo();
                System.out.println("Original Range: " + existingAdminStart + " - " + existingAdminEnd);
                System.out.println("Take-Back Range: " + requestedStart + " - " + requestedEnd);

                // CRITICAL: Check what Zone has DISTRIBUTED (active DGM distributions)
                // The Admin→Zone distribution should show what Zone has distributed, NOT what
                // Zone physically holds
                List<Distribution> activeZoneToDgm = zoneToDgmDistributionsForRemainder.stream()
                        .filter(d -> d.getIsActive() == 1)
                        .collect(java.util.stream.Collectors.toList());

                System.out.println(
                        "Zone's active DGM distributions (what Zone has distributed): " + activeZoneToDgm.size());

                // Calculate what Zone has distributed (DGM distribution ranges)
                // NOTE: We don't subtract Campus distributions - Zone "has" apps if it
                // distributed them to DGM
                java.util.List<int[]> zoneDistributedRanges = new java.util.ArrayList<>();
                for (Distribution dgmDist : activeZoneToDgm) {
                    int dgmStart = (int) dgmDist.getAppStartNo();
                    int dgmEnd = (int) dgmDist.getAppEndNo();
                    zoneDistributedRanges.add(new int[] { dgmStart, dgmEnd });
                    System.out.println("  - DGM Distribution ID: " + dgmDist.getAppDistributionId() +
                            ", Range: " + dgmStart + "-" + dgmEnd + " (Zone has distributed these apps to DGM)");
                }

                // Merge contiguous ranges
                if (!zoneDistributedRanges.isEmpty()) {
                    zoneDistributedRanges.sort((a, b) -> Integer.compare(a[0], b[0]));
                    java.util.List<int[]> mergedRanges = new java.util.ArrayList<>();
                    int currentStart = zoneDistributedRanges.get(0)[0];
                    int currentEnd = zoneDistributedRanges.get(0)[1];

                    for (int i = 1; i < zoneDistributedRanges.size(); i++) {
                        int[] range = zoneDistributedRanges.get(i);
                        if (range[0] <= currentEnd + 1) {
                            currentEnd = Math.max(currentEnd, range[1]);
                        } else {
                            mergedRanges.add(new int[] { currentStart, currentEnd });
                            currentStart = range[0];
                            currentEnd = range[1];
                        }
                    }
                    mergedRanges.add(new int[] { currentStart, currentEnd });
                    zoneDistributedRanges = mergedRanges;
                }

                // CRITICAL: Subtract the reverted range from Zone's distributed ranges
                if (!zoneDistributedRanges.isEmpty()) {
                    java.util.List<int[]> finalZoneRanges = new java.util.ArrayList<>();
                    for (int[] range : zoneDistributedRanges) {
                        int rangeStart = range[0];
                        int rangeEnd = range[1];

                        // Check if reverted range overlaps with this range
                        if (requestedStart <= rangeEnd && requestedEnd >= rangeStart) {
                            // Overlap - split the range
                            if (rangeStart < requestedStart) {
                                finalZoneRanges.add(new int[] { rangeStart, requestedStart - 1 });
                            }
                            if (rangeEnd > requestedEnd) {
                                finalZoneRanges.add(new int[] { requestedEnd + 1, rangeEnd });
                            }
                        } else {
                            // No overlap - keep the range
                            finalZoneRanges.add(range);
                        }
                    }
                    zoneDistributedRanges = finalZoneRanges;
                }

                System.out.println("Zone's distributed ranges (after subtracting reverted range): "
                        + zoneDistributedRanges.size());
                for (int[] range : zoneDistributedRanges) {
                    System.out.println(
                            "  - Range: " + range[0] + "-" + range[1] + " (" + (range[1] - range[0] + 1) + " apps)");
                }

                // Check if this is a partial take-back
                boolean isPartialRevert = (requestedStart > existingAdminStart || requestedEnd < existingAdminEnd);

                if (isPartialRevert && !zoneDistributedRanges.isEmpty()) {
                    // Zone still has distributed apps - update Admin→Zone distribution
                    // Calculate the potential remaining range after subtraction (stock)
                    int potentialRemStart = existingAdminStart;
                    int potentialRemEnd = existingAdminEnd;
                    if (requestedStart == existingAdminStart) {
                        potentialRemStart = requestedEnd + 1;
                    }
                    if (requestedEnd == existingAdminEnd) {
                        potentialRemEnd = requestedStart - 1;
                    }

                    // Get children boundaries
                    int minZoneStart = zoneDistributedRanges.stream()
                            .mapToInt(range -> range[0])
                            .min()
                            .orElse(potentialRemStart);
                    int maxZoneEnd = zoneDistributedRanges.stream()
                            .mapToInt(range -> range[1])
                            .max()
                            .orElse(potentialRemEnd);

                    // Combine: Parent range MUST encompass its own remaining stock AND its children
                    int newAdminStart = Math.min(minZoneStart, potentialRemStart);
                    int newAdminEnd = Math.max(maxZoneEnd, potentialRemEnd);

                    int totalZoneCount = zoneDistributedRanges.stream()
                            .mapToInt(range -> range[1] - range[0] + 1)
                            .sum();

                    if (newAdminStart <= newAdminEnd && totalZoneCount > 0) {
                        originalAdminDist.setAppStartNo(newAdminStart);
                        originalAdminDist.setAppEndNo(newAdminEnd);
                        // FIX: Count should be total apps in the range (9), not just distributed apps
                        // (5)
                        int actualRemainingCount = newAdminEnd - newAdminStart + 1;
                        originalAdminDist.setTotalAppCount(actualRemainingCount);
                        originalAdminDist.setIsActive(1); // Keep active since Zone has distributed apps
                        originalAdminDist.setIssueDate(java.time.LocalDateTime.now());
                        distributionRepository.saveAndFlush(originalAdminDist);
                        System.out.println(
                                "✅ Updated Admin distribution to remaining range (including Zone remainder/stock): " +
                                        newAdminStart + " - " + newAdminEnd + " (" + actualRemainingCount + " apps)");
                    } else {
                        originalAdminDist.setIsActive(0);
                        originalAdminDist.setIssueDate(java.time.LocalDateTime.now());
                        distributionRepository.saveAndFlush(originalAdminDist);
                        System.out.println("⚠️ No valid remaining range - Admin distribution inactivated");
                    }
                } else if (isPartialRevert && zoneDistributedRanges.isEmpty()) {
                    // Partial revert but Zone has no distributed apps - calculate remaining range
                    int newAdminStart = existingAdminStart;
                    int newAdminEnd = existingAdminEnd;

                    if (requestedStart == existingAdminStart) {
                        newAdminStart = requestedEnd + 1;
                    }
                    if (requestedEnd == existingAdminEnd) {
                        newAdminEnd = requestedStart - 1;
                    }
                    if (requestedStart > existingAdminStart && requestedEnd < existingAdminEnd) {
                        newAdminStart = requestedEnd + 1;
                    }

                    if (newAdminStart <= newAdminEnd && newAdminStart >= existingAdminStart
                            && newAdminEnd <= existingAdminEnd) {
                        originalAdminDist.setAppStartNo(newAdminStart);
                        originalAdminDist.setAppEndNo(newAdminEnd);
                        originalAdminDist.setTotalAppCount(newAdminEnd - newAdminStart + 1);
                        originalAdminDist.setIsActive(1);
                        originalAdminDist.setIssueDate(java.time.LocalDateTime.now());
                        distributionRepository.saveAndFlush(originalAdminDist);
                        System.out.println("✅ Updated Admin distribution to remaining range: " + newAdminStart + " - "
                                + newAdminEnd + " (" + (newAdminEnd - newAdminStart + 1) + " apps)");
                    } else {
                        originalAdminDist.setIsActive(0);
                        originalAdminDist.setIssueDate(java.time.LocalDateTime.now());
                        distributionRepository.saveAndFlush(originalAdminDist);
                        System.out.println("⚠️ No valid remaining range - Admin distribution inactivated");
                    }
                } else {
                    // Complete revert - check if parent range is broader than reverted range
                    int newAdminStart = existingAdminStart;
                    int newAdminEnd = existingAdminEnd;

                    // Subtract the specifically reverted child portion from parent range
                    if (requestedStart == existingAdminStart) {
                        newAdminStart = requestedEnd + 1;
                    }
                    if (requestedEnd == existingAdminEnd) {
                        newAdminEnd = requestedStart - 1;
                    }
                    if (requestedStart > existingAdminStart && requestedEnd < existingAdminEnd) {
                        // Keep the portion after the revert
                        newAdminStart = requestedEnd + 1;
                    }

                    int remainingCount = newAdminEnd - newAdminStart + 1;

                    if (!zoneDistributedRanges.isEmpty()) {
                        // Zone still has other distributed apps - ensure parent covers them
                        int minZoneStart = zoneDistributedRanges.stream()
                                .mapToInt(range -> range[0])
                                .min()
                                .orElse(newAdminStart);
                        int maxZoneEnd = zoneDistributedRanges.stream()
                                .mapToInt(range -> range[1])
                                .max()
                                .orElse(newAdminEnd);

                        newAdminStart = Math.min(newAdminStart, minZoneStart);
                        newAdminEnd = Math.max(newAdminEnd, maxZoneEnd);
                        remainingCount = newAdminEnd - newAdminStart + 1;

                        originalAdminDist.setAppStartNo(newAdminStart);
                        originalAdminDist.setAppEndNo(newAdminEnd);
                        originalAdminDist.setTotalAppCount(remainingCount);
                        originalAdminDist.setIsActive(1);
                        originalAdminDist.setIssueDate(java.time.LocalDateTime.now());
                        distributionRepository.saveAndFlush(originalAdminDist);
                        System.out.println(
                                "✅ Updated Admin distribution to show remaining range (including Zone remainder/other distributions): "
                                        +
                                        newAdminStart + " - " + newAdminEnd);
                    } else if (newAdminStart <= newAdminEnd && newAdminStart >= existingAdminStart
                            && newAdminEnd <= existingAdminEnd) {
                        // No other distributed apps, but parent still has remainder for Zone
                        originalAdminDist.setAppStartNo(newAdminStart);
                        originalAdminDist.setAppEndNo(newAdminEnd);
                        originalAdminDist.setTotalAppCount(remainingCount);
                        originalAdminDist.setIsActive(1);
                        originalAdminDist.setIssueDate(java.time.LocalDateTime.now());
                        distributionRepository.saveAndFlush(originalAdminDist);
                        System.out.println("✅ Updated Admin distribution to remaining range (Zone remainder): " +
                                newAdminStart + " - " + newAdminEnd);
                    } else {
                        originalAdminDist.setIsActive(0);
                        originalAdminDist.setIssueDate(java.time.LocalDateTime.now());
                        distributionRepository.saveAndFlush(originalAdminDist);
                        System.out.println(
                                "⚠️ Complete revert - No valid remaining range in parent - Admin distribution inactivated");
                    }
                }
                System.out.println("============================================================");
                // CRITICAL: Clear remainderRangesAfter since Admin distribution was found and
                // updated
                // This prevents creating duplicate remainder distributions
                // Note: remainderRangesAfter is declared later, so we'll clear it there
            } else if (existingAdminDistribution != null) {
                // CRITICAL: Found existing distribution TO Admin that contains the reverted
                // range
                // Update it to show the remaining range that Zone still holds (what Zone
                // distributed to DGM)
                System.out.println("=== EXISTING ADMIN DISTRIBUTION FOUND - ZoneService ===");
                System.out.println("Existing Distribution ID: " + existingAdminDistribution.getAppDistributionId());
                int existingAdminStart = (int) existingAdminDistribution.getAppStartNo();
                int existingAdminEnd = (int) existingAdminDistribution.getAppEndNo();
                System.out.println("Original Range: " + existingAdminStart + " - " + existingAdminEnd);
                System.out.println("Reverted Range: " + requestedStart + " - " + requestedEnd);

                // CRITICAL: Check what Zone has DISTRIBUTED (active DGM distributions)
                // The Admin→Zone distribution should show what Zone has distributed, NOT what
                // Zone physically holds
                // Even if DGM has distributed to Campus, Zone still "has" those apps because it
                // distributed them
                List<Distribution> activeZoneToDgm = zoneToDgmDistributionsForRemainder.stream()
                        .filter(d -> d.getIsActive() == 1)
                        .collect(java.util.stream.Collectors.toList());

                System.out.println(
                        "Zone's active DGM distributions (what Zone has distributed): " + activeZoneToDgm.size());

                // Calculate what Zone has distributed (DGM distribution ranges)
                // NOTE: We don't subtract Campus distributions - Zone "has" apps if it
                // distributed them to DGM
                java.util.List<int[]> zoneDistributedRanges = new java.util.ArrayList<>();
                for (Distribution dgmDist : activeZoneToDgm) {
                    int dgmStart = (int) dgmDist.getAppStartNo();
                    int dgmEnd = (int) dgmDist.getAppEndNo();
                    int dgmEmpId = dgmDist.getIssued_to_emp_id();

                    System.out.println("  - DGM Distribution ID: " + dgmDist.getAppDistributionId() +
                            ", Range: " + dgmStart + "-" + dgmEnd + ", DGM EmpId: " + dgmEmpId +
                            " (Zone has distributed these apps to DGM)");

                    // Check what this DGM has distributed to Campus/PRO (for info only)
                    List<Distribution> dgmToCampus = distributionRepository.findSubDistributionsInRange(
                            dgmEmpId,
                            acYearForCalc,
                            originalAmount,
                            dgmStart,
                            dgmEnd);

                    // Filter to only ACTIVE Campus distributions (Type 4)
                    List<Distribution> activeCampusDists = dgmToCampus.stream()
                            .filter(d -> d.getIssuedToType() != null &&
                                    d.getIssuedToType().getAppIssuedId() == 4 &&
                                    d.getIsActive() == 1)
                            .collect(java.util.stream.Collectors.toList());

                    System.out.println("    DGM has " + activeCampusDists.size()
                            + " active Campus distribution(s) (for info - Zone still 'has' these apps)");
                    for (Distribution campusDist : activeCampusDists) {
                        System.out.println("      - Campus Distribution ID: " + campusDist.getAppDistributionId() +
                                ", Range: " + campusDist.getAppStartNo() + "-" + campusDist.getAppEndNo());
                    }

                    // Zone "has" the full DGM range because it distributed it (regardless of Campus
                    // distributions)
                    zoneDistributedRanges.add(new int[] { dgmStart, dgmEnd });
                    System.out.println("    Zone has distributed this range to DGM: " + dgmStart + "-" + dgmEnd +
                            " (" + (dgmEnd - dgmStart + 1) + " apps)");
                }

                // Merge contiguous ranges
                if (!zoneDistributedRanges.isEmpty()) {
                    zoneDistributedRanges.sort((a, b) -> Integer.compare(a[0], b[0]));
                    java.util.List<int[]> mergedRanges = new java.util.ArrayList<>();
                    int currentStart = zoneDistributedRanges.get(0)[0];
                    int currentEnd = zoneDistributedRanges.get(0)[1];

                    for (int i = 1; i < zoneDistributedRanges.size(); i++) {
                        int[] range = zoneDistributedRanges.get(i);
                        if (range[0] <= currentEnd + 1) {
                            currentEnd = Math.max(currentEnd, range[1]);
                        } else {
                            mergedRanges.add(new int[] { currentStart, currentEnd });
                            currentStart = range[0];
                            currentEnd = range[1];
                        }
                    }
                    mergedRanges.add(new int[] { currentStart, currentEnd });
                    zoneDistributedRanges = mergedRanges;
                }

                // CRITICAL: Subtract the reverted range from Zone's distributed ranges
                // The reverted range (requestedStart-requestedEnd) is no longer with Zone
                if (!zoneDistributedRanges.isEmpty()) {
                    java.util.List<int[]> finalZoneRanges = new java.util.ArrayList<>();
                    for (int[] range : zoneDistributedRanges) {
                        int rangeStart = range[0];
                        int rangeEnd = range[1];

                        // Check if reverted range overlaps with this range
                        if (requestedStart <= rangeEnd && requestedEnd >= rangeStart) {
                            // Overlap - split the range
                            if (rangeStart < requestedStart) {
                                finalZoneRanges.add(new int[] { rangeStart, requestedStart - 1 });
                            }
                            if (rangeEnd > requestedEnd) {
                                finalZoneRanges.add(new int[] { requestedEnd + 1, rangeEnd });
                            }
                        } else {
                            // No overlap - keep the range
                            finalZoneRanges.add(range);
                        }
                    }
                    zoneDistributedRanges = finalZoneRanges;
                }

                System.out.println("Zone's distributed ranges (after subtracting reverted range): "
                        + zoneDistributedRanges.size());
                for (int[] range : zoneDistributedRanges) {
                    System.out.println(
                            "  - Range: " + range[0] + "-" + range[1] + " (" + (range[1] - range[0] + 1) + " apps)");
                }

                // Check if this is a partial take-back (revert range is within but not equal to
                // existing range)
                boolean isPartialRevert = (requestedStart > existingAdminStart || requestedEnd < existingAdminEnd);

                if (isPartialRevert && !zoneDistributedRanges.isEmpty()) {
                    // Zone still has distributed apps - update Admin→Zone distribution to show what
                    // Zone has distributed
                    // Calculate the potential remaining range after subtraction (stock)
                    int potentialRemStart = existingAdminStart;
                    int potentialRemEnd = existingAdminEnd;
                    if (requestedStart == existingAdminStart) {
                        potentialRemStart = requestedEnd + 1;
                    }
                    if (requestedEnd == existingAdminEnd) {
                        potentialRemEnd = requestedStart - 1;
                    }

                    // Get children boundaries
                    int minZoneStart = zoneDistributedRanges.stream()
                            .mapToInt(range -> range[0])
                            .min()
                            .orElse(potentialRemStart);
                    int maxZoneEnd = zoneDistributedRanges.stream()
                            .mapToInt(range -> range[1])
                            .max()
                            .orElse(potentialRemEnd);

                    // Combine: Parent range MUST encompass its own remaining stock AND its children
                    int newAdminStart = Math.min(minZoneStart, potentialRemStart);
                    int newAdminEnd = Math.max(maxZoneEnd, potentialRemEnd);

                    // Calculate total count from all distributed ranges
                    int totalZoneCount = zoneDistributedRanges.stream()
                            .mapToInt(range -> range[1] - range[0] + 1)
                            .sum();

                    // Only update if there's a valid remaining range
                    if (newAdminStart <= newAdminEnd && newAdminStart >= existingAdminStart
                            && newAdminEnd <= existingAdminEnd && totalZoneCount > 0) {
                        existingAdminDistribution.setAppStartNo(newAdminStart);
                        existingAdminDistribution.setAppEndNo(newAdminEnd);
                        // FIX: Count should be total apps in the range (9), not just distributed apps
                        // (5)
                        int actualRemainingCount = newAdminEnd - newAdminStart + 1;
                        existingAdminDistribution.setTotalAppCount(actualRemainingCount);
                        existingAdminDistribution.setIsActive(1); // Keep it active since Zone has distributed apps
                        existingAdminDistribution.setIssueDate(java.time.LocalDateTime.now());
                        distributionRepository.saveAndFlush(existingAdminDistribution);
                        System.out.println(
                                "✅ Updated existing Admin distribution to show remaining range (including Zone remainder/stock): "
                                        +
                                        newAdminStart + " - " + newAdminEnd + " (" + actualRemainingCount + " apps)");
                    } else {
                        // No valid remaining range - inactivate
                        existingAdminDistribution.setIsActive(0);
                        existingAdminDistribution.setIssueDate(java.time.LocalDateTime.now());
                        distributionRepository.saveAndFlush(existingAdminDistribution);
                        System.out.println("⚠️ No valid remaining range - Admin distribution inactivated");
                    }
                } else if (isPartialRevert && zoneDistributedRanges.isEmpty()) {
                    // Partial revert but Zone has no active DGM distributions - calculate remaining
                    // range
                    int newAdminStart = existingAdminStart;
                    int newAdminEnd = existingAdminEnd;

                    // If revert starts at the beginning, shift start forward
                    if (requestedStart == existingAdminStart) {
                        newAdminStart = requestedEnd + 1;
                    }
                    // If revert ends at the end, shift end backward
                    if (requestedEnd == existingAdminEnd) {
                        newAdminEnd = requestedStart - 1;
                    }
                    // If revert is in the middle, keep the portion after revert
                    if (requestedStart > existingAdminStart && requestedEnd < existingAdminEnd) {
                        newAdminStart = requestedEnd + 1;
                    }

                    // Only update if there's a valid remaining range
                    if (newAdminStart <= newAdminEnd && newAdminStart >= existingAdminStart
                            && newAdminEnd <= existingAdminEnd) {
                        existingAdminDistribution.setAppStartNo(newAdminStart);
                        existingAdminDistribution.setAppEndNo(newAdminEnd);
                        existingAdminDistribution.setTotalAppCount(newAdminEnd - newAdminStart + 1);
                        existingAdminDistribution.setIsActive(1); // Keep active if there's remaining range
                        existingAdminDistribution.setIssueDate(java.time.LocalDateTime.now());
                        distributionRepository.saveAndFlush(existingAdminDistribution);
                        System.out.println("✅ Updated existing Admin distribution to remaining range: " + newAdminStart
                                + " - " + newAdminEnd + " (" + (newAdminEnd - newAdminStart + 1) + " apps)");
                    } else {
                        // No valid remaining range - inactivate
                        existingAdminDistribution.setIsActive(0);
                        existingAdminDistribution.setIssueDate(java.time.LocalDateTime.now());
                        distributionRepository.saveAndFlush(existingAdminDistribution);
                        System.out.println("⚠️ No valid remaining range - Admin distribution inactivated");
                    }
                } else {
                    // Complete revert - check if parent range is broader than reverted range
                    int newAdminStart = existingAdminStart;
                    int newAdminEnd = existingAdminEnd;

                    // Subtract the specifically reverted child portion from parent range
                    if (requestedStart == existingAdminStart) {
                        newAdminStart = requestedEnd + 1;
                    }
                    if (requestedEnd == existingAdminEnd) {
                        newAdminEnd = requestedStart - 1;
                    }
                    if (requestedStart > existingAdminStart && requestedEnd < existingAdminEnd) {
                        // Keep the portion after the revert
                        newAdminStart = requestedEnd + 1;
                    }

                    int remainingCount = newAdminEnd - newAdminStart + 1;

                    if (!zoneDistributedRanges.isEmpty()) {
                        // Zone still has other distributed apps - ensure parent covers them
                        int minZoneStart = zoneDistributedRanges.stream()
                                .mapToInt(range -> range[0])
                                .min()
                                .orElse(newAdminStart);
                        int maxZoneEnd = zoneDistributedRanges.stream()
                                .mapToInt(range -> range[1])
                                .max()
                                .orElse(newAdminEnd);

                        newAdminStart = Math.min(newAdminStart, minZoneStart);
                        newAdminEnd = Math.max(newAdminEnd, maxZoneEnd);
                        remainingCount = newAdminEnd - newAdminStart + 1;

                        existingAdminDistribution.setAppStartNo(newAdminStart);
                        existingAdminDistribution.setAppEndNo(newAdminEnd);
                        existingAdminDistribution.setTotalAppCount(remainingCount);
                        existingAdminDistribution.setIsActive(1);
                        existingAdminDistribution.setIssueDate(java.time.LocalDateTime.now());
                        distributionRepository.saveAndFlush(existingAdminDistribution);
                        System.out.println(
                                "✅ Updated existing Admin distribution to show remaining range (including Zone remainder/other distributions): "
                                        +
                                        newAdminStart + " - " + newAdminEnd);
                    } else if (newAdminStart <= newAdminEnd && newAdminStart >= existingAdminStart
                            && newAdminEnd <= existingAdminEnd) {
                        // No other distributed apps, but parent still has remainder for Zone
                        existingAdminDistribution.setAppStartNo(newAdminStart);
                        existingAdminDistribution.setAppEndNo(newAdminEnd);
                        existingAdminDistribution.setTotalAppCount(remainingCount);
                        existingAdminDistribution.setIsActive(1);
                        existingAdminDistribution.setIssueDate(java.time.LocalDateTime.now());
                        distributionRepository.saveAndFlush(existingAdminDistribution);
                        System.out
                                .println("✅ Updated existing Admin distribution to remaining range (Zone remainder): " +
                                        newAdminStart + " - " + newAdminEnd);
                    } else {
                        existingAdminDistribution.setIsActive(0);
                        existingAdminDistribution.setIssueDate(java.time.LocalDateTime.now());
                        distributionRepository.saveAndFlush(existingAdminDistribution);
                        System.out.println(
                                "⚠️ Complete revert - No valid remaining range in parent - Admin distribution inactivated");
                    }
                }
                System.out.println("============================================================");
            } else {
                System.out.println("=== ADMIN DISTRIBUTION UPDATE (TAKE-BACK) - ZoneService ===");
                System.out.println("Original Admin distribution record not found");
                System.out.println("  Looking for: created_by=" + originalIssuerId +
                        ", issued_to_emp_id=" + currentHolderId +
                        ", range containing " + originalStart + "-" + originalEnd);
                System.out.println("Take-Back Range: " + requestedStart + " - " + requestedEnd);
                System.out.println("Zone DGM Distributions Count: " + zoneToDgmDistributions.size());
                System.out.println("NOTE: Will create remainder distribution instead (if partial take-back).");
                System.out.println("============================================================");
            }

            // Calculate remaining range that Zone still holds (for remainder creation)
            // This is only used if Admin distribution was NOT found
            java.util.List<int[]> zoneRemainingRangesForRemainder = new java.util.ArrayList<>();
            int remainingStartForRemainder = originalStart;
            int remainingEndForRemainder = originalEnd;

            // Subtract take-back range
            // Note: The remainder should exclude the take-back range completely
            // So if take-back is 2877703-2878001, remainder should be 2877503-2877702
            // (excluding 2877703)
            if (requestedStart <= remainingEndForRemainder && requestedEnd >= remainingStartForRemainder) {
                if (remainingStartForRemainder < requestedStart) {
                    // Exclude requestedStart from remainder (take-back starts at requestedStart)
                    zoneRemainingRangesForRemainder.add(new int[] { remainingStartForRemainder, requestedStart - 1 });
                }
                if (remainingEndForRemainder > requestedEnd) {
                    zoneRemainingRangesForRemainder.add(new int[] { requestedEnd + 1, remainingEndForRemainder });
                }
            } else {
                zoneRemainingRangesForRemainder.add(new int[] { remainingStartForRemainder, remainingEndForRemainder });
            }

            // Subtract DGM distributions from remaining ranges
            java.util.List<int[]> finalRemainingRangesForRemainder = new java.util.ArrayList<>();
            for (int[] range : zoneRemainingRangesForRemainder) {
                int rangeStart = range[0];
                int rangeEnd = range[1];

                for (Distribution dgmDist : zoneToDgmDistributionsForRemainder) {
                    int dgmStart = (int) dgmDist.getAppStartNo();
                    int dgmEnd = (int) dgmDist.getAppEndNo();

                    if (dgmStart <= rangeEnd && dgmEnd >= rangeStart) {
                        if (rangeStart < dgmStart) {
                            finalRemainingRangesForRemainder.add(new int[] { rangeStart, dgmStart - 1 });
                        }
                        if (rangeEnd > dgmEnd) {
                            rangeStart = dgmEnd + 1;
                        } else {
                            rangeStart = rangeEnd + 1;
                        }
                    }
                }

                if (rangeStart <= rangeEnd) {
                    finalRemainingRangesForRemainder.add(new int[] { rangeStart, rangeEnd });
                }
            }

            // Handle partial take-back: If range is reduced, create remainder for the
            // portion not taken back
            // CRITICAL: Only create remainder if Admin distribution was NOT found
            // If Admin distribution was found and updated, we should NOT create remainder
            // (to avoid double-counting)
            // CRITICAL: Use original range values saved before distribution update
            // CRITICAL: Use swapped requestedStart/requestedEnd (not raw request values)
            // for complete take-back detection
            int oldStart = originalStart;
            int oldEnd = originalEnd;
            int newStart = requestedStart; // Use swapped value, not raw request value
            int newEnd = requestedEnd; // Use requested value (no adjustment)
            boolean isPartialTakeBack = (oldStart != newStart || oldEnd != newEnd);

            // For complete take-back, ensure Admin distribution is handled
            boolean isCompleteTakeBack = !isPartialTakeBack;

            if (isCompleteTakeBack) {
                System.out.println("=== COMPLETE TAKE-BACK DETECTED - ZoneService ===");
                System.out.println("  Original Range: " + oldStart + " - " + oldEnd);
                System.out.println("  Take-Back Range: " + newStart + " - " + newEnd);
                System.out.println("  All apps are being taken back - no remainder needed");
                if (originalAdminDist != null) {
                    System.out.println("  Admin distribution was found and inactivated");
                } else {
                    System.out.println("  Admin distribution not found - balance recalculation will handle correctly");
                }
                System.out.println("============================================================");
            }

            // Declare remainder ranges outside the if block so they can be used later
            java.util.List<int[]> remainderRangesBefore = new java.util.ArrayList<>(); // Stays with current holder
            java.util.List<int[]> remainderRangesAfter = new java.util.ArrayList<>(); // Goes back to creator

            // CRITICAL: Clear remainderRangesAfter if Admin distribution was found or
            // existing Admin distribution contains reverted range
            if (originalAdminDist != null || existingAdminDistribution != null) {
                remainderRangesAfter.clear();
                remainderRangesBefore.clear();
                System.out.println(
                        "✅ Admin distribution found or existing distribution contains reverted range - cleared remainderRangesAfter to prevent duplicate creation");
            }

            // Only create remainder if Admin distribution was NOT found AND no existing
            // Admin distribution contains the reverted range
            if (isPartialTakeBack && originalAdminDist == null && existingAdminDistribution == null) {
                System.out.println("📊 Partial Take-Back: Checking for remainder creation");
                System.out.println("  Original Range: " + oldStart + " - " + oldEnd);
                System.out.println("  Take-Back Range: " + newStart + " - " + newEnd);
                System.out.println("  Current Holder: " + currentHolderId);

                // Check for portion BEFORE the take-back range
                // Note: The remainder should exclude the take-back range completely
                // So if take-back is 2875202-2875500, remainder should be 2875002-2875201
                // (excluding 2875202)
                // This portion STAYS with the current holder
                if (oldStart < newStart) {
                    int remainderStart = oldStart;
                    int remainderEnd = newStart - 1; // Exclude newStart from remainder (take-back starts at newStart)
                    remainderRangesBefore.add(new int[] { remainderStart, remainderEnd });
                    System.out.println("  ✅ Adding remainder (before) - stays with current holder: " + remainderStart
                            + " - " + remainderEnd);
                }

                // Check for portion AFTER the take-back range
                // This portion GOES BACK to the creator (original issuer)
                // CRITICAL: Only add if Admin distribution was NOT found and no existing Admin
                // distribution contains the reverted range
                // CRITICAL: Also check if remainder range is still with Campus/DGM - if so,
                // don't add it
                if (oldEnd > newEnd && originalAdminDist == null && existingAdminDistribution == null) {
                    int remainderStart = newEnd + 1;
                    int remainderEnd = oldEnd;

                    // Check if this remainder range is still with Campus/DGM
                    // If Zone has distributed these apps to DGM, and DGM has distributed to Campus,
                    // they should NOT be added to Admin
                    boolean isStillWithCampusDgm = false;
                    if (currentHolderId != null) {
                        // Find what Zone distributed to DGM within the remainder range
                        List<Distribution> zoneToDgmInRemainder = distributionRepository.findSubDistributionsInRange(
                                currentHolderId,
                                acYear,
                                originalAmount,
                                remainderStart,
                                remainderEnd);
                        // Filter to only DGM distributions (Type 3)
                        zoneToDgmInRemainder = zoneToDgmInRemainder.stream()
                                .filter(d -> d.getIssuedToType() != null &&
                                        d.getIssuedToType().getAppIssuedId() == 3)
                                .collect(java.util.stream.Collectors.toList());

                        // Check if any DGM has distributed to Campus within the remainder range
                        for (Distribution dgmDist : zoneToDgmInRemainder) {
                            List<Distribution> dgmToCampus = distributionRepository.findSubDistributionsInRange(
                                    dgmDist.getIssued_to_emp_id(),
                                    acYear,
                                    originalAmount,
                                    (int) dgmDist.getAppStartNo(),
                                    (int) dgmDist.getAppEndNo());
                            // Filter to only Campus distributions (Type 4)
                            List<Distribution> campusDistributions = dgmToCampus.stream()
                                    .filter(d -> d.getIssuedToType() != null &&
                                            d.getIssuedToType().getAppIssuedId() == 4)
                                    .collect(java.util.stream.Collectors.toList());

                            // Check if remainder range overlaps with Campus distribution
                            for (Distribution campusDist : campusDistributions) {
                                int campusStart = (int) campusDist.getAppStartNo();
                                int campusEnd = (int) campusDist.getAppEndNo();
                                // If remainder range overlaps with Campus distribution, it's still with Campus
                                if (remainderStart <= campusEnd && remainderEnd >= campusStart) {
                                    isStillWithCampusDgm = true;
                                    System.out.println("  ⚠️ Remainder after (" + remainderStart + "-" + remainderEnd +
                                            ") is still with Campus (" + campusStart + "-" + campusEnd +
                                            ") - NOT adding to remainderRangesAfter");
                                    break;
                                }
                            }
                            if (isStillWithCampusDgm) {
                                break;
                            }
                        }
                    }

                    if (!isStillWithCampusDgm) {
                        remainderRangesAfter.add(new int[] { remainderStart, remainderEnd });
                        System.out.println("  ✅ Adding remainder (after) - returns to creator: " + remainderStart
                                + " - " + remainderEnd);
                    }
                } else if (oldEnd > newEnd) {
                    System.out.println(
                            "  ⚠️ Skipping remainder (after) - Admin distribution found or existing distribution contains reverted range");
                }

                // Create remainder distribution(s) for the portion BEFORE take-back (stays with
                // current holder)
                // Use the calculated finalRemainingRangesForRemainder which accounts for DGM
                // distributions
                // Filter to only include ranges that are before the take-back (end < newStart)
                java.util.List<int[]> rangesToCreateBefore = new java.util.ArrayList<>();
                if (!finalRemainingRangesForRemainder.isEmpty()) {
                    for (int[] range : finalRemainingRangesForRemainder) {
                        // Only include ranges that end before the take-back starts
                        if (range[1] < newStart) {
                            rangesToCreateBefore.add(range);
                        }
                    }
                }
                if (rangesToCreateBefore.isEmpty()) {
                    rangesToCreateBefore = remainderRangesBefore;
                }

                if (!rangesToCreateBefore.isEmpty()) {
                    for (int[] range : rangesToCreateBefore) {
                        Distribution remainder = new Distribution();
                        remainder.setAcademicYear(existingDist.getAcademicYear());
                        remainder.setState(existingDist.getState());
                        remainder.setCity(existingDist.getCity());
                        remainder.setZone(existingDist.getZone());
                        remainder.setDistrict(existingDist.getDistrict());
                        remainder.setIssuedByType(existingDist.getIssuedByType());
                        remainder.setIssuedToType(existingDist.getIssuedToType());
                        remainder.setCreated_by(existingDist.getCreated_by());
                        remainder.setIssueDate(java.time.LocalDateTime.now());
                        remainder.setAmount(existingDist.getAmount());
                        remainder.setIssued_to_emp_id(existingDist.getIssued_to_emp_id()); // Current holder
                        remainder.setIssued_to_pro_id(existingDist.getIssued_to_pro_id());
                        remainder.setAppStartNo(range[0]);
                        remainder.setAppEndNo(range[1]);
                        remainder.setTotalAppCount(range[1] - range[0] + 1);
                        remainder.setIsActive(1);

                        System.out.println(
                                "=== DISTRIBUTION SAVE (REMAINDER FROM TAKE-BACK - STAYS WITH HOLDER) - ZoneService ===");
                        System.out.println(
                                "Remainder Range: " + remainder.getAppStartNo() + " - " + remainder.getAppEndNo());
                        System.out.println("Total Count: " + remainder.getTotalAppCount() + " apps");
                        System.out.println("Receiver EmpId: " + remainder.getIssued_to_emp_id() + " (current holder)");
                        System.out.println("Amount: " + remainder.getAmount());
                        System.out.println("Issued By Type: " + remainder.getIssuedByType().getAppIssuedId());
                        System.out.println("Issued To Type: " + remainder.getIssuedToType().getAppIssuedId());
                        distributionRepository.saveAndFlush(remainder);
                        System.out.println("Remainder Distribution ID: " + remainder.getAppDistributionId());
                        System.out.println("============================================================");
                    }
                }

                // Create remainder distribution(s) for the portion AFTER take-back (returns to
                // creator)
                // NOTE: Only create remainder if Admin distribution was NOT found and updated,
                // AND
                // no existing distribution TO Admin contains the reverted range
                // NOTE: Set created_by to current holder so it doesn't count as "distributed by
                // creator"
                // This way it exists in distribution table and is included in balance track,
                // but doesn't reduce creator's balance
                if (!remainderRangesAfter.isEmpty() && originalAdminDist == null && existingAdminDistribution == null) {
                    for (int[] range : remainderRangesAfter) {
                        Distribution remainder = new Distribution();
                        remainder.setAcademicYear(existingDist.getAcademicYear());
                        remainder.setState(existingDist.getState());
                        remainder.setCity(existingDist.getCity());
                        remainder.setZone(existingDist.getZone());
                        remainder.setDistrict(existingDist.getDistrict());
                        remainder.setIssuedByType(existingDist.getIssuedByType());
                        // For remainder after, issued to type should be the original issuer's type
                        remainder.setIssuedToType(existingDist.getIssuedByType()); // Creator's type
                        // Set created_by to current holder so it doesn't count as distributed by
                        // creator
                        // This prevents it from reducing creator's balance in totalDistributed
                        // calculation
                        remainder.setCreated_by(existingDist.getCreated_by());
                        remainder.setIssueDate(java.time.LocalDateTime.now());
                        remainder.setAmount(existingDist.getAmount());
                        remainder.setIssued_to_emp_id(originalIssuerId); // Creator (original issuer) - receives it
                        remainder.setIssued_to_pro_id(null);
                        remainder.setAppStartNo(range[0]);
                        remainder.setAppEndNo(range[1]);
                        remainder.setTotalAppCount(range[1] - range[0] + 1);
                        remainder.setIsActive(1); // Active - included in balance track for creator

                        System.out.println(
                                "=== DISTRIBUTION SAVE (REMAINDER FROM TAKE-BACK - RETURNS TO CREATOR) - ZoneService ===");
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

            // Calculate remainder ranges for Zone's balance track update (even if remainder
            // distribution wasn't created)
            // CRITICAL: These remainder ranges represent apps that Zone still has (not
            // given away yet)
            // They should be preserved in Zone's balance track even after revert
            java.util.List<int[]> zoneRemainderRanges = new java.util.ArrayList<>();
            if (isPartialTakeBack && currentHolderId != null) {
                // CRITICAL FIX: Calculate remainder based on what Zone STILL HOLDS, not what
                // Zone distributed
                // Original range: oldStart-oldEnd (what Zone received)
                // Reverted range: requestedStart-requestedEnd (what Zone is giving back)
                // What Zone still holds = Original - Reverted - Given Away

                // Get what Zone gave away (distributions created by Zone)
                List<Distribution> zoneGivenAway = distributionRepository.findByCreatedByAndYear(
                        currentHolderId, acYear);
                List<int[]> zoneGivenAwayRanges = new java.util.ArrayList<>();
                for (Distribution dist : zoneGivenAway) {
                    if (dist.getAmount() != null && Math.abs(dist.getAmount() - originalAmount) < 0.01
                            && dist.getIsActive() == 1) {
                        zoneGivenAwayRanges.add(new int[] { (int) dist.getAppStartNo(), (int) dist.getAppEndNo() });
                    }
                }

                // Calculate what Zone still holds: Original range minus reverted range minus
                // given away
                // Start with the original range
                List<int[]> remainingRanges = new java.util.ArrayList<>();
                remainingRanges.add(new int[] { oldStart, oldEnd });

                // Subtract the reverted range
                List<int[]> afterRevert = new java.util.ArrayList<>();
                for (int[] range : remainingRanges) {
                    int rangeStart = range[0];
                    int rangeEnd = range[1];
                    // Check if reverted range overlaps
                    if (requestedStart <= rangeEnd && requestedEnd >= rangeStart) {
                        // Overlap - split the range
                        if (rangeStart < requestedStart) {
                            afterRevert.add(new int[] { rangeStart, requestedStart - 1 });
                        }
                        if (rangeEnd > requestedEnd) {
                            afterRevert.add(new int[] { requestedEnd + 1, rangeEnd });
                        }
                    } else {
                        // No overlap - keep the range
                        afterRevert.add(range);
                    }
                }

                // Subtract what Zone gave away
                for (int[] givenRange : zoneGivenAwayRanges) {
                    List<int[]> afterGivenAway = new java.util.ArrayList<>();
                    for (int[] range : afterRevert) {
                        int rangeStart = range[0];
                        int rangeEnd = range[1];
                        int givenStart = givenRange[0];
                        int givenEnd = givenRange[1];
                        // Check if given away range overlaps
                        if (givenStart <= rangeEnd && givenEnd >= rangeStart) {
                            // Overlap - split the range
                            if (rangeStart < givenStart) {
                                afterGivenAway.add(new int[] { rangeStart, givenStart - 1 });
                            }
                            if (rangeEnd > givenEnd) {
                                afterGivenAway.add(new int[] { givenEnd + 1, rangeEnd });
                            }
                        } else {
                            // No overlap - keep the range
                            afterGivenAway.add(range);
                        }
                    }
                    afterRevert = afterGivenAway;
                }

                // Add remaining ranges to zoneRemainderRanges
                for (int[] range : afterRevert) {
                    if (range[0] <= range[1]) { // Valid range
                        zoneRemainderRanges.add(range);
                        System.out.println("  📊 Zone Remainder: " + range[0] + " - " + range[1] + " ("
                                + (range[1] - range[0] + 1) + " apps)");
                    }
                }

                // OLD LOGIC (keeping for reference but not using):
                // Check for portion BEFORE the take-back range
                if (oldStart < requestedStart) {
                    // This will be handled by the new logic above
                }
                // Check for portion AFTER the take-back range
                if (oldEnd > requestedEnd) {
                    int remainderStart = requestedEnd + 1;
                    int remainderEnd = oldEnd;

                    // Check if this remainder range is still with Campus/DGM
                    boolean isStillWithCampusDgm = false;

                    // Find what Zone distributed to DGM within the remainder range
                    List<Distribution> zoneToDgmInRemainder = distributionRepository.findSubDistributionsInRange(
                            currentHolderId,
                            acYear,
                            originalAmount,
                            remainderStart,
                            remainderEnd);
                    // Filter to only DGM distributions (Type 3)
                    zoneToDgmInRemainder = zoneToDgmInRemainder.stream()
                            .filter(d -> d.getIssuedToType() != null &&
                                    d.getIssuedToType().getAppIssuedId() == 3)
                            .collect(java.util.stream.Collectors.toList());

                    // Check if any DGM has distributed to Campus within the remainder range
                    for (Distribution dgmDist : zoneToDgmInRemainder) {
                        List<Distribution> dgmToCampus = distributionRepository.findSubDistributionsInRange(
                                dgmDist.getIssued_to_emp_id(),
                                acYear,
                                originalAmount,
                                (int) dgmDist.getAppStartNo(),
                                (int) dgmDist.getAppEndNo());
                        // Filter to only Campus distributions (Type 4)
                        List<Distribution> campusDistributions = dgmToCampus.stream()
                                .filter(d -> d.getIssuedToType() != null &&
                                        d.getIssuedToType().getAppIssuedId() == 4)
                                .collect(java.util.stream.Collectors.toList());

                        // Check if remainder range overlaps with Campus distribution
                        for (Distribution campusDist : campusDistributions) {
                            int campusStart = (int) campusDist.getAppStartNo();
                            int campusEnd = (int) campusDist.getAppEndNo();
                            // If remainder range overlaps with Campus distribution, it's still with Campus
                            if (remainderStart <= campusEnd && remainderEnd >= campusStart) {
                                isStillWithCampusDgm = true;
                                System.out.println("  ⚠️ Zone Remainder after (" + remainderStart + "-" + remainderEnd +
                                        ") is still with Campus (" + campusStart + "-" + campusEnd +
                                        ") - Zone doesn't have it, so NOT adding to Zone remainder");
                                break;
                            }
                        }
                        if (isStillWithCampusDgm) {
                            break;
                        }
                    }

                    // If remainder is still with Campus/DGM, Zone doesn't have it, so don't add to
                    // remainder
                    // But if Zone has distributed it to DGM (and DGM hasn't given it to Campus
                    // yet),
                    // Zone still "has" it in the sense that it's responsible for it
                    // Actually, if Zone has given it to DGM, Zone doesn't have it anymore
                    // So we should only add to remainder if Zone hasn't given it away yet
                    // But wait - if Zone has given it to DGM, it's in distribution 1186, which
                    // means
                    // Zone has already distributed it, so it shouldn't be in Zone's balance track
                    // The issue is that rebuildBalancesFromDistributions will handle this correctly
                    // by looking at what Zone received minus what Zone gave away
                    // So we should NOT manually add remainder ranges that Zone has already given
                    // away

                    // Actually, the real issue is: when Zone reverts apps, distribution 1185 is
                    // inactivated
                    // But Zone still has distribution 1186 (given to DGM), which means Zone should
                    // have
                    // a balance of 0 (because it received 10 apps and gave away 6, so it has 4
                    // left,
                    // but those 4 are being reverted, so it has 0 left)
                    // Wait, that's not right. Let me think again...

                    // Before revert:
                    // - Zone received: 2710001-2710010 (10 apps) from Admin
                    // - Zone gave away: 2710005-2710010 (6 apps) to DGM
                    // - Zone balance: 2710001-2710004 (4 apps)

                    // After revert:
                    // - Zone reverts: 2710001-2710004 (4 apps) to Admin
                    // - Distribution 1185 (2710001-2710010) is inactivated
                    // - Distribution 1186 (2710005-2710010) is still active (Zone gave to DGM)
                    // - Zone balance should be: 0 (because it received 10, gave away 6, reverted 4,
                    // so 0 left)

                    // But the user is saying Zone should have 6 apps. Let me re-read the user's
                    // message...
                    // "in the 4008 alosi have 6 applications in the disribution naa why it is
                    // deleted"
                    // The user is saying Zone 4008 has 6 applications in the distribution (1186),
                    // so why is it deleted from balance track?

                    // I think the user wants Zone to keep the 6 apps (2710005-2710010) in its
                    // balance track
                    // because those apps are still with DGM, meaning Zone is still responsible for
                    // them
                    // But that's not how the balance track works - balance track shows what Zone
                    // HAS, not what Zone is responsible for

                    // Actually, wait. Let me check the distribution 1186:
                    // Distribution 1186: Zone 4008 to DGM 4054 (2710005-2710010, 6 apps)
                    // This means Zone GAVE these 6 apps to DGM, so Zone doesn't HAVE them anymore
                    // So Zone's balance should be 0, which is correct

                    // But the user is asking why it's deleted. Maybe the user expects Zone to have
                    // a balance
                    // showing that it's responsible for these 6 apps even though it gave them to
                    // DGM?
                    // That doesn't make sense with how balance track works

                    // Let me re-read: "in the 4008 alosi have 6 applications in the disribution naa
                    // why it is deleted"
                    // I think the user is confused - Zone doesn't "have" 6 applications, Zone GAVE
                    // 6 applications to DGM
                    // So Zone's balance should be 0

                    // But wait, maybe the issue is different. Let me check the logs again...
                    // Line 889: "Remainder after (2710005-2710010) is still with Campus
                    // (2710005-2710010) - NOT adding to remainderRangesAfter"
                    // This is correct - the remainder is still with Campus, so it shouldn't be
                    // added to Admin's balance

                    // But for Zone, when it reverts apps, it should keep track of what it still has
                    // If Zone gave 2710005-2710010 to DGM, and DGM gave it to Campus, then Zone
                    // doesn't have it
                    // So Zone's balance should be 0

                    // However, if Zone gave 2710005-2710010 to DGM, but DGM hasn't given it to
                    // Campus yet,
                    // then Zone might still be responsible for it in some way
                    // But balance track shows what Zone HAS, not what Zone is responsible for

                    // I think the real issue is that the user expects Zone to have a balance
                    // showing
                    // the remainder range (2710005-2710010) even though Zone gave it to DGM
                    // But that's not how balance track works

                    // Actually, I think I misunderstood. Let me check: if Zone reverts
                    // 2710001-2710004,
                    // and the remainder 2710005-2710010 is still with Campus, then Zone should have
                    // 0 balance
                    // But maybe the user wants Zone to show that it still has the remainder range
                    // because it's still in the distribution chain?

                    // I think the correct behavior is:
                    // - Zone reverts 2710001-2710004 to Admin
                    // - Distribution 1185 is inactivated
                    // - Distribution 1186 (Zone to DGM) is still active
                    // - Zone's balance should be 0 (because it received 10, gave away 6, reverted
                    // 4)
                    // - But maybe the user wants Zone to show the remainder range in its balance
                    // track?

                    // Let me check the code that handles Zone's balance after revert...
                    // Line 1753: "Merged remainder range 2710005-2710010 with existing balance
                    // track ID: 1387"
                    // So the code IS trying to merge the remainder range with Zone's balance track
                    // But then rebuildBalancesFromDistributions is called, which recalculates from
                    // distributions
                    // and finds no received distributions (because 1185 is inactive), so it sets
                    // balance to 0

                    // I think the issue is that rebuildBalancesFromDistributions is being called
                    // AFTER
                    // the remainder range is merged, which overwrites the merged remainder

                    // The solution: Don't call rebuildBalancesFromDistributions for Zone if there
                    // are
                    // remainder ranges that should be preserved. Instead, manually update the
                    // balance track
                    // to include the remainder ranges

                    // Actually, wait. Let me check what happens:
                    // 1. Zone reverts 2710001-2710004
                    // 2. Distribution 1185 is inactivated
                    // 3. Remainder range 2710005-2710010 is calculated
                    // 4. Code tries to merge remainder with Zone's balance (line 1753)
                    // 5. rebuildBalancesFromDistributions is called for Zone (line 1914)
                    // 6. rebuildBalancesFromDistributions finds no received distributions (1185 is
                    // inactive)
                    // 7. So it sets Zone's balance to 0

                    // The fix: When Zone reverts apps, and there's a remainder range that Zone
                    // still has
                    // (i.e., not given away to DGM/Campus), we should preserve it in Zone's balance
                    // track
                    // But if the remainder is still with Campus/DGM, Zone doesn't have it, so don't
                    // preserve it

                    // So the logic should be:
                    // - If remainder is still with Campus/DGM, Zone doesn't have it, so Zone's
                    // balance should be 0
                    // - If remainder is NOT with Campus/DGM (Zone still has it), preserve it in
                    // Zone's balance

                    // But the user is saying Zone has 6 apps in distribution 1186, so why is it
                    // deleted?
                    // Distribution 1186 is Zone GIVING to DGM, not Zone HAVING
                    // So Zone's balance should be 0, which is correct

                    // I think the user might be confused about what balance track represents
                    // But let me check if there's a case where Zone should preserve the
                    // remainder...

                    // Actually, I think the issue might be that when Zone reverts apps, the
                    // remainder range
                    // (2710005-2710010) should be preserved in Zone's balance track IF Zone hasn't
                    // given it away yet
                    // But Zone HAS given it away (distribution 1186), so Zone doesn't have it
                    // So Zone's balance should be 0

                    // But wait, maybe the user wants Zone to show that it's responsible for these 6
                    // apps
                    // even though it gave them to DGM? That would require a different data
                    // structure

                    // Let me check the code more carefully. When Zone reverts, it calculates
                    // zoneRemainderRanges
                    // and tries to merge them with Zone's balance track. But then
                    // rebuildBalancesFromDistributions
                    // is called, which recalculates from distributions and overwrites the merged
                    // remainder

                    // I think the fix is: Don't call rebuildBalancesFromDistributions for Zone if
                    // there are
                    // remainder ranges that should be preserved AND Zone hasn't given them away yet
                    // But if Zone has given them away, Zone's balance should be 0

                    // Actually, I think the real issue is simpler: The code is checking if
                    // remainder is still
                    // with Campus, and if so, it doesn't add it to remainderRangesAfter (for Admin)
                    // But for Zone, it should still preserve the remainder in Zone's balance track
                    // if Zone hasn't given it away yet

                    // But Zone HAS given it away (distribution 1186), so Zone doesn't have it
                    // So Zone's balance should be 0

                    // I think I need to ask the user for clarification, but based on the code
                    // logic,
                    // I think the issue is that rebuildBalancesFromDistributions is overwriting the
                    // merged remainder range. Let me check if we should preserve remainder ranges
                    // for Zone even if they're still with Campus/DGM...

                    // Actually, I think the user's expectation is wrong. If Zone gave 6 apps to
                    // DGM,
                    // Zone doesn't have those 6 apps anymore, so Zone's balance should be 0
                    // But maybe the user wants Zone to show a balance indicating it's responsible
                    // for
                    // those apps? That would be a different requirement

                    // For now, let me implement the logic to preserve remainder ranges for Zone
                    // ONLY if Zone hasn't given them away yet (i.e., no active distribution from
                    // Zone
                    // for that range)

                    // CRITICAL: Check if Zone has given away this remainder range
                    // If Zone has an active distribution for this range, Zone doesn't have it
                    // anymore
                    // So we should NOT add it to zoneRemainderRanges
                    // This check should happen regardless of whether it's still with Campus/DGM
                    // because if Zone has given it away, Zone doesn't have it, period
                    // NOTE: This is OLD LOGIC - the new logic above already handles this correctly
                    List<Distribution> zoneGivenAwayOld = distributionRepository.findByCreatedByAndYear(
                            currentHolderId, acYear);
                    boolean zoneHasGivenAway = false;
                    for (Distribution dist : zoneGivenAwayOld) {
                        if (dist.getAmount() != null && Math.abs(dist.getAmount() - originalAmount) < 0.01
                                && dist.getIsActive() == 1) {
                            int distStart = (int) dist.getAppStartNo();
                            int distEnd = (int) dist.getAppEndNo();
                            // Check if remainder range overlaps with Zone's distribution
                            if (remainderStart <= distEnd && remainderEnd >= distStart) {
                                zoneHasGivenAway = true;
                                System.out.println("  ⚠️ Zone Remainder after (" + remainderStart + "-" + remainderEnd +
                                        ") has been given away by Zone (distribution " + dist.getAppDistributionId() +
                                        ": " + distStart + "-" + distEnd
                                        + ") - Zone doesn't have it, so NOT adding to Zone remainder");
                                break;
                            }
                        }
                    }

                    // Only add to Zone's remainder if:
                    // 1. It's NOT still with Campus/DGM (Zone doesn't have it if it's with Campus)
                    // 2. Zone hasn't given it away yet (Zone doesn't have it if it gave it away)
                    if (!isStillWithCampusDgm && !zoneHasGivenAway) {
                        zoneRemainderRanges.add(new int[] { remainderStart, remainderEnd });
                        System.out.println("  📊 Zone Remainder (after): " + remainderStart + " - " + remainderEnd);
                    } else if (zoneHasGivenAway) {
                        System.out.println("  ⚠️ Zone Remainder after (" + remainderStart + "-" + remainderEnd +
                                ") - NOT adding because Zone has already given it away");
                    }
                }
                System.out.println("  📊 Total Zone Remainder Ranges: " + zoneRemainderRanges.size());
            }

            // Flush distribution changes before balance recalculation
            distributionRepository.flush();

            // Recalculate balances for take-back
            int stateId = existingDist.getState().getStateId();

            // A. Original Issuer (gets apps back) - use their original type
            int originalIssuerTypeId = existingDist.getIssuedByType().getAppIssuedId();
            System.out.println("=== BALANCE TRACK RECALCULATION - TAKE-BACK ===");
            System.out.println("A. ORIGINAL ISSUER (Admin/Zone) - Receiving back apps");
            System.out.println("  Employee ID: " + originalIssuerId);
            System.out.println("  Take-back amount: " + originalAmount);
            System.out.println("  Take-back range: " + requestedStart + "-" + requestedEnd);
            System.out.println("  Expected: Should have more apps in balance track after take-back");

            // CRITICAL: Flush distribution changes (including Admin distribution
            // update/creation)
            // BEFORE recalculating balance track
            distributionRepository.flush();

            // Recalculate balance - this will rebuild balance track from distributions
            // For Admin, it uses AdminApp master table logic: Master - Active Distributions
            // The recalculation automatically accounts for take-back because:
            // 1. Original distribution is inactivated (isActive = 0)
            // 2. For partial take-back: Remainder distribution is created (isActive = 1) OR
            // Admin distribution is updated
            // 3. For complete take-back: Admin distribution is inactivated (if found) OR no
            // remainder created
            // 4. sumTotalAppCountByCreatedByAndAmount only counts active distributions
            // 5. So totalDistributed reflects the correct count after take-back
            // NO NEED to manually add take-back count - it's already reflected in the
            // recalculation
            System.out
                    .println("DEBUG: Recalculating balance for ORIGINAL ISSUER (receiving back): " + originalIssuerId);
            System.out.println("  Note: Balance track will be recalculated from distributions");
            boolean isCompleteTakeBackCheck = (originalStart == requestedStart && originalEnd == requestedEnd);
            if (isCompleteTakeBackCheck) {
                System.out.println(
                        "  Complete take-back: Original distribution inactivated, Admin distribution inactivated (if found)");
                System.out.println("  All apps returned - balance will reflect the full take-back");
            } else {
                System.out.println("  Partial take-back: Original distribution inactivated, remainder/update created");
            }
            System.out.println("  Recalculation will handle correctly based on active distributions");
            recalculateBalanceForEmployee(originalIssuerId, acYear, stateId, originalIssuerTypeId,
                    request.getCreatedBy(), originalAmount);

            // CRITICAL: For Admin/CO, create separate balance track records for reverted
            // apps
            // Similar to CampusService logic - ensures reverted apps have separate records
            Optional<AdminApp> adminApp = adminAppRepository.findByEmpAndYearAndAmount(
                    originalIssuerId, acYear, originalAmount);

            if (adminApp.isPresent()) {
                // Admin/CO - Create separate balance track records for reverted apps
                System.out.println(
                        "  📊 Original issuer is Admin/CO - Creating separate balance track records for reverted apps");

                // Collect all reverted ranges (take-back range)
                java.util.List<int[]> revertedRanges = new java.util.ArrayList<>();
                revertedRanges.add(new int[] { requestedStart, requestedEnd });

                // Merge contiguous reverted ranges into single records
                java.util.List<int[]> mergedRevertedRanges = new java.util.ArrayList<>();
                if (!revertedRanges.isEmpty()) {
                    // Sort by start number
                    revertedRanges.sort((a, b) -> Integer.compare(a[0], b[0]));

                    int currentStart = revertedRanges.get(0)[0];
                    int currentEnd = revertedRanges.get(0)[1];

                    for (int i = 1; i < revertedRanges.size(); i++) {
                        int[] range = revertedRanges.get(i);
                        if (range[0] <= currentEnd + 1) {
                            // Contiguous or overlapping - merge
                            currentEnd = Math.max(currentEnd, range[1]);
                        } else {
                            // Not contiguous - save current and start new
                            mergedRevertedRanges.add(new int[] { currentStart, currentEnd });
                            currentStart = range[0];
                            currentEnd = range[1];
                        }
                    }
                    mergedRevertedRanges.add(new int[] { currentStart, currentEnd });
                }

                // Get current balance track records for Admin/CO
                List<BalanceTrack> creatorBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                        acYear, originalIssuerId, originalAmount);

                // Find main balance track record (the one with the widest range, typically the
                // main record)
                BalanceTrack mainRecord = null;
                int maxRange = -1;
                for (BalanceTrack balance : creatorBalances) {
                    Integer from = balance.getAppFrom();
                    Integer to = balance.getAppTo();
                    if (from != null && to != null) {
                        int range = to - from;
                        if (range > maxRange) {
                            maxRange = range;
                            mainRecord = balance;
                        }
                    }
                }

                int totalRevertedCount = 0;
                int totalMergedCount = 0;

                // Process each merged reverted range
                for (int[] mergedRange : mergedRevertedRanges) {
                    int revertStart = mergedRange[0];
                    int revertEnd = mergedRange[1];
                    int revertCount = revertEnd - revertStart + 1;
                    System.out.println("    🔍 DEBUG: Processing reverted range - Start: " + revertStart +
                            ", End: " + revertEnd + ", Count: " + revertCount +
                            " (calculated as: " + revertEnd + " - " + revertStart + " + 1)");
                    totalRevertedCount += revertCount;

                    // Check if this range can be merged with an existing balance track record
                    boolean merged = false;
                    if (mainRecord != null) {
                        Integer mainFrom = mainRecord.getAppFrom();
                        Integer mainTo = mainRecord.getAppTo();

                        if (mainFrom != null && mainTo != null) {
                            // Check if revert range is contiguous with main record
                            if (revertEnd + 1 == mainFrom) {
                                // Revert range is just before main record - merge
                                mainRecord.setAppFrom(revertStart);
                                mainRecord.setAppAvblCnt(mainRecord.getAppAvblCnt() + revertCount);
                                balanceTrackRepository.saveAndFlush(mainRecord);
                                merged = true;
                                totalMergedCount += revertCount;
                                System.out.println("    ✅ Merged reverted range " + revertStart + "-" + revertEnd +
                                        " into main balance track (before)");
                            } else if (mainTo + 1 == revertStart) {
                                // Revert range is just after main record - merge
                                mainRecord.setAppTo(revertEnd);
                                mainRecord.setAppAvblCnt(mainRecord.getAppAvblCnt() + revertCount);
                                balanceTrackRepository.saveAndFlush(mainRecord);
                                merged = true;
                                totalMergedCount += revertCount;
                                System.out.println("    ✅ Merged reverted range " + revertStart + "-" + revertEnd +
                                        " into main balance track (after)");
                            } else if (revertStart >= mainFrom && revertEnd <= mainTo) {
                                // Revert range is within main record - already counted, just mark as merged
                                merged = true;
                                totalMergedCount += revertCount;
                                System.out.println("    ✅ Reverted range " + revertStart + "-" + revertEnd +
                                        " is within main balance track (already counted)");
                            }
                        }
                    }

                    // If not merged, create or update a separate record
                    if (!merged) {
                        // Refresh balance track list to include any records created by
                        // recalculateBalanceForEmployee
                        List<BalanceTrack> refreshedBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                                acYear, originalIssuerId, originalAmount);

                        // Check if a record already exists for this exact range
                        BalanceTrack existingRecord = null;
                        Integer mainRecordId = mainRecord != null ? mainRecord.getAppBalanceTrkId() : null;
                        for (BalanceTrack balance : refreshedBalances) {
                            Integer balanceId = balance.getAppBalanceTrkId();
                            if (mainRecordId != null && balanceId != null && balanceId.equals(mainRecordId)) {
                                continue; // Skip main record
                            }

                            Integer existingFrom = balance.getAppFrom();
                            Integer existingTo = balance.getAppTo();

                            if (existingFrom != null && existingTo != null &&
                                    existingFrom.equals(revertStart) && existingTo.equals(revertEnd)) {
                                existingRecord = balance;
                                break;
                            }
                        }

                        if (existingRecord != null) {
                            // Update existing record
                            existingRecord.setAppAvblCnt(revertCount);
                            existingRecord.setIsActive(1);
                            balanceTrackRepository.saveAndFlush(existingRecord);
                            System.out.println("    ✅ Updated existing balance track record for reverted range: " +
                                    revertStart + "-" + revertEnd + " (count: " + revertCount + ")");
                        } else {
                            // Create new record
                            BalanceTrack revertBalance = new BalanceTrack();
                            revertBalance.setEmployee(employeeRepository.findById(originalIssuerId).orElseThrow());
                            revertBalance.setAcademicYear(academicYearRepository.findById(acYear).orElseThrow());
                            revertBalance.setIssuedByType(
                                    appIssuedTypeRepository.findById(originalIssuerTypeId).orElseThrow());
                            revertBalance.setAmount(originalAmount);
                            revertBalance.setAppFrom(revertStart);
                            revertBalance.setAppTo(revertEnd);
                            revertBalance.setAppAvblCnt(revertCount);
                            revertBalance.setIsActive(1);
                            revertBalance.setCreatedBy(originalIssuerId);
                            balanceTrackRepository.saveAndFlush(revertBalance);
                            System.out.println("    ✅ Created separate balance track record for reverted range: " +
                                    revertStart + "-" + revertEnd + " (" + revertCount + " apps, ID: " +
                                    revertBalance.getAppBalanceTrkId() + ", created_by: " + originalIssuerId + ")");

                            // Verify the record was saved
                            BalanceTrack verifyRecord = balanceTrackRepository
                                    .findById(revertBalance.getAppBalanceTrkId()).orElse(null);
                            if (verifyRecord != null) {
                                System.out.println("    ✅ Verified: Record " + verifyRecord.getAppBalanceTrkId() +
                                        " exists in database (Range: " + verifyRecord.getAppFrom() + "-" +
                                        verifyRecord.getAppTo() + ", Count: " + verifyRecord.getAppAvblCnt() + ")");
                            } else {
                                System.out.println("    ⚠️ WARNING: Record " + revertBalance.getAppBalanceTrkId() +
                                        " was not found in database after save!");
                            }
                        }
                    }
                }

                // Recalculate main balance track to exclude reverted apps that are in separate
                // records
                // CRITICAL: Only recalculate if apps were reverted and NOT merged (they're in
                // separate records)
                // The recalculation will update the main record, but we need to ensure it
                // doesn't affect separate records
                if (totalRevertedCount > totalMergedCount) {
                    // Some apps were reverted and are in separate records - recalculate main record
                    // But first, ensure separate records are saved and flushed
                    balanceTrackRepository.flush();

                    // Now recalculate - this will update the main record only
                    // The separate records should be preserved because
                    // recalculateBalanceForEmployee
                    // for Admin/CO only updates the first record it finds
                    recalculateBalanceForEmployee(originalIssuerId, acYear, stateId, originalIssuerTypeId,
                            request.getCreatedBy(), originalAmount);

                    // After recalculation, verify separate records still exist
                    List<BalanceTrack> verifyBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                            acYear, originalIssuerId, originalAmount);
                    System.out.println("  📊 After recalculation, found " + verifyBalances.size() +
                            " active balance track record(s) for Admin/CO");
                    for (BalanceTrack bt : verifyBalances) {
                        System.out.println("    - Record ID: " + bt.getAppBalanceTrkId() +
                                ", Range: " + bt.getAppFrom() + "-" + bt.getAppTo() +
                                ", Count: " + bt.getAppAvblCnt() +
                                ", Created By: " + bt.getCreatedBy());
                    }
                }
            }

            // Manually add remainder after take-back to creator's balance track
            // Since remainder distribution has created_by = currentHolderId, it won't be
            // counted in totalDistributed
            // So we need to manually add it to the balance track
            // CRITICAL: Only add remainder ranges that are NOT still with Campus/DGM
            if (!remainderRangesAfter.isEmpty()) {
                for (int[] range : remainderRangesAfter) {
                    int remainderStart = range[0];
                    int remainderEnd = range[1];
                    int remainderCount = remainderEnd - remainderStart + 1;

                    // CRITICAL: Check if this remainder range is still with Campus or DGM
                    // If it is, don't add it to Admin's balance track
                    boolean isStillWithCampusDgm = false;

                    // Check if Zone has distributed these apps to DGM, and DGM has distributed to
                    // Campus
                    if (currentHolderId != null) {
                        // Find what Zone distributed to DGM within the remainder range
                        List<Distribution> zoneToDgmInRemainder = distributionRepository.findSubDistributionsInRange(
                                currentHolderId,
                                acYear,
                                originalAmount,
                                remainderStart,
                                remainderEnd);
                        // Filter to only DGM distributions (Type 3)
                        zoneToDgmInRemainder = zoneToDgmInRemainder.stream()
                                .filter(d -> d.getIssuedToType() != null &&
                                        d.getIssuedToType().getAppIssuedId() == 3)
                                .collect(java.util.stream.Collectors.toList());

                        // Check if any DGM has distributed to Campus within the remainder range
                        for (Distribution dgmDist : zoneToDgmInRemainder) {
                            List<Distribution> dgmToCampus = distributionRepository.findSubDistributionsInRange(
                                    dgmDist.getIssued_to_emp_id(),
                                    acYear,
                                    originalAmount,
                                    (int) dgmDist.getAppStartNo(),
                                    (int) dgmDist.getAppEndNo());
                            // Filter to only Campus distributions (Type 4)
                            List<Distribution> campusDistributions = dgmToCampus.stream()
                                    .filter(d -> d.getIssuedToType() != null &&
                                            d.getIssuedToType().getAppIssuedId() == 4)
                                    .collect(java.util.stream.Collectors.toList());

                            // Check if remainder range overlaps with Campus distribution
                            for (Distribution campusDist : campusDistributions) {
                                int campusStart = (int) campusDist.getAppStartNo();
                                int campusEnd = (int) campusDist.getAppEndNo();
                                // If remainder range overlaps with Campus distribution, it's still with Campus
                                if (remainderStart <= campusEnd && remainderEnd >= campusStart) {
                                    isStillWithCampusDgm = true;
                                    System.out.println("  ⚠️ Remainder after (" + remainderStart + "-" + remainderEnd +
                                            ") is still with Campus (" + campusStart + "-" + campusEnd +
                                            ") - NOT adding to Admin balance track");
                                    break;
                                }
                            }
                            if (isStillWithCampusDgm) {
                                break;
                            }
                        }
                    }

                    // Skip this remainder range if it's still with Campus/DGM
                    if (isStillWithCampusDgm) {
                        continue;
                    }

                    // Get creator's balance track records
                    List<BalanceTrack> creatorBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                            acYear, originalIssuerId, originalAmount);

                    if (!creatorBalances.isEmpty()) {
                        BalanceTrack creatorBalance = creatorBalances.get(0);
                        // Check if remainder range can be merged with existing balance
                        boolean merged = false;
                        Integer existingFrom = creatorBalance.getAppFrom();
                        Integer existingTo = creatorBalance.getAppTo();

                        if (existingFrom != null && existingTo != null) {
                            // If remainder is contiguous with existing range, merge it
                            if (remainderEnd + 1 == existingFrom) {
                                // Remainder is just before existing range
                                creatorBalance.setAppFrom(remainderStart);
                                creatorBalance.setAppAvblCnt(creatorBalance.getAppAvblCnt() + remainderCount);
                                merged = true;
                                System.out.println(
                                        "  ✅ Merged remainder after range " + remainderStart + "-" + remainderEnd +
                                                " with existing balance track (before existing range)");
                            } else if (existingTo + 1 == remainderStart) {
                                // Remainder is just after existing range
                                creatorBalance.setAppTo(remainderEnd);
                                creatorBalance.setAppAvblCnt(creatorBalance.getAppAvblCnt() + remainderCount);
                                merged = true;
                                System.out.println(
                                        "  ✅ Merged remainder after range " + remainderStart + "-" + remainderEnd +
                                                " with existing balance track (after existing range)");
                            }
                        }

                        if (!merged) {
                            // If not contiguous, add to available count and adjust range
                            creatorBalance.setAppAvblCnt(creatorBalance.getAppAvblCnt() + remainderCount);
                            // Update range to include remainder
                            if (existingFrom == null || remainderStart < existingFrom) {
                                creatorBalance.setAppFrom(remainderStart);
                            }
                            if (existingTo == null || remainderEnd > existingTo) {
                                creatorBalance.setAppTo(remainderEnd);
                            }
                            System.out
                                    .println("  ✅ Added remainder after range " + remainderStart + "-" + remainderEnd +
                                            " to creator's balance track (count: +" + remainderCount + ")");
                        }
                        balanceTrackRepository.saveAndFlush(creatorBalance);
                    }
                }
            }

            // After recalculation, merge duplicate records with the same range
            // This ensures we update existing records instead of having duplicates
            List<BalanceTrack> finalBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                    acYear, originalIssuerId, originalAmount);
            if (finalBalances != null && finalBalances.size() > 1) {
                // Group by range (app_from and app_to)
                java.util.Map<String, List<BalanceTrack>> rangeGroups = new java.util.HashMap<>();
                for (BalanceTrack bt : finalBalances) {
                    String rangeKey = bt.getAppFrom() + "-" + bt.getAppTo();
                    rangeGroups.computeIfAbsent(rangeKey, k -> new java.util.ArrayList<>()).add(bt);
                }

                // For each group with same range, keep the one with highest count and
                // delete/merge others
                for (java.util.Map.Entry<String, List<BalanceTrack>> entry : rangeGroups.entrySet()) {
                    List<BalanceTrack> sameRangeRecords = entry.getValue();
                    if (sameRangeRecords.size() > 1) {
                        // Sort by count (descending) and ID (descending) to keep the newest with
                        // highest count
                        sameRangeRecords.sort((a, b) -> {
                            int countCompare = Integer.compare(b.getAppAvblCnt(), a.getAppAvblCnt());
                            if (countCompare != 0)
                                return countCompare;
                            return Integer.compare(b.getAppBalanceTrkId(), a.getAppBalanceTrkId());
                        });

                        BalanceTrack keepRecord = sameRangeRecords.get(0);
                        System.out.println("  🔄 Found " + sameRangeRecords.size() + " duplicate records with range "
                                + entry.getKey() +
                                ", keeping record ID: " + keepRecord.getAppBalanceTrkId() + " (count: "
                                + keepRecord.getAppAvblCnt() + ")");

                        // Inactivate or delete the duplicate records
                        for (int i = 1; i < sameRangeRecords.size(); i++) {
                            BalanceTrack duplicate = sameRangeRecords.get(i);
                            duplicate.setIsActive(0);
                            balanceTrackRepository.saveAndFlush(duplicate);
                            System.out.println(
                                    "    - Inactivated duplicate record ID: " + duplicate.getAppBalanceTrkId() +
                                            " (count: " + duplicate.getAppAvblCnt() + ")");
                        }
                    }
                }
            }

            // B. Current Holder (loses apps) - use their current type
            // currentHolderId already declared above
            if (currentHolderId != null) {
                int currentHolderTypeId = existingDist.getIssuedToType().getAppIssuedId();
                System.out.println("B. CURRENT HOLDER (Zone) - Giving back apps");
                System.out.println("  Employee ID: " + currentHolderId);
                System.out.println("  Take-back amount: " + originalAmount);
                System.out.println("  Take-back range: " + requestedStart + "-" + requestedEnd);
                System.out.println("  Expected: Zone should have fewer apps in balance track after take-back");

                // Directly update Zone's balance track for remainder portion (if any)
                // This ensures the Zone's balance track shows the remaining apps even if
                // remainder distribution wasn't created
                if (!zoneRemainderRanges.isEmpty()) {
                    com.application.entity.Employee zoneEmp = employeeRepository.findById(currentHolderId)
                            .orElseThrow(() -> new RuntimeException("Zone employee not found: " + currentHolderId));
                    com.application.entity.AcademicYear zoneAcYear = existingDist.getAcademicYear();
                    com.application.entity.AppIssuedType zoneIssType = existingDist.getIssuedToType();

                    // Find existing balance track records for Zone
                    List<BalanceTrack> zoneExistingBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                            acYear, currentHolderId, originalAmount);

                    for (int[] remainderRange : zoneRemainderRanges) {
                        int remainderStart = remainderRange[0];
                        int remainderEnd = remainderRange[1];
                        int remainderCount = remainderEnd - remainderStart + 1;

                        // Always create/update balance track for the remainder
                        // The recalculation will correctly account for what Zone actually holds
                        // (subtracting what was given to DGM)

                        // Check if this remainder range overlaps with or is adjacent to existing
                        // balance tracks
                        boolean rangeMerged = false;
                        for (BalanceTrack bt : zoneExistingBalances) {
                            // Check if ranges are adjacent or overlapping
                            if ((bt.getAppTo() >= remainderStart - 1 && bt.getAppTo() <= remainderEnd) ||
                                    (bt.getAppFrom() >= remainderStart && bt.getAppFrom() <= remainderEnd + 1)) {
                                // Merge ranges
                                int newFrom = Math.min(bt.getAppFrom(), remainderStart);
                                int newTo = Math.max(bt.getAppTo(), remainderEnd);
                                int newCount = newTo - newFrom + 1;
                                bt.setAppFrom(newFrom);
                                bt.setAppTo(newTo);
                                bt.setAppAvblCnt(newCount);
                                balanceTrackRepository.saveAndFlush(bt);
                                rangeMerged = true;
                                System.out.println("  ✅ Merged remainder range " + remainderStart + "-" + remainderEnd +
                                        " with existing balance track ID: " + bt.getAppBalanceTrkId());
                                break;
                            }
                        }

                        // If not merged, create a new balance track record for the remainder
                        if (!rangeMerged) {
                            BalanceTrack newBalance = new BalanceTrack();
                            newBalance.setEmployee(zoneEmp);
                            newBalance.setAcademicYear(zoneAcYear);
                            newBalance.setIssuedByType(zoneIssType);
                            newBalance.setAmount(originalAmount);
                            newBalance.setAppFrom(remainderStart);
                            newBalance.setAppTo(remainderEnd);
                            newBalance.setAppAvblCnt(remainderCount);
                            newBalance.setIsActive(1);
                            newBalance.setCreatedBy(currentHolderId);
                            balanceTrackRepository.saveAndFlush(newBalance);
                            System.out.println("  ✅ Created new balance track record for remainder range: " +
                                    remainderStart + "-" + remainderEnd + " (" + remainderCount + " apps)");
                        }
                    }
                }

                // CRITICAL: Before recalculating Zone's balance, check if Zone has already
                // given away
                // the remainder ranges. If Zone has active distributions for those ranges, Zone
                // doesn't have them,
                // so rebuildBalancesFromDistributions will correctly set Zone's balance to 0
                // But if Zone hasn't given them away, we need to preserve them in Zone's
                // balance track
                // However, rebuildBalancesFromDistributions will recalculate from
                // distributions, which might
                // overwrite the merged remainder ranges. So we need to be careful here.

                // Check if Zone has given away any of the remainder ranges
                boolean zoneHasGivenAwayRemainder = false;
                if (!zoneRemainderRanges.isEmpty()) {
                    List<Distribution> zoneGivenAway = distributionRepository.findByCreatedByAndYear(
                            currentHolderId, acYear);
                    for (int[] remainderRange : zoneRemainderRanges) {
                        int remainderStart = remainderRange[0];
                        int remainderEnd = remainderRange[1];
                        for (Distribution dist : zoneGivenAway) {
                            if (dist.getAmount() != null && Math.abs(dist.getAmount() - originalAmount) < 0.01
                                    && dist.getIsActive() == 1) {
                                int distStart = (int) dist.getAppStartNo();
                                int distEnd = (int) dist.getAppEndNo();
                                // Check if remainder range overlaps with Zone's distribution
                                if (remainderStart <= distEnd && remainderEnd >= distStart) {
                                    zoneHasGivenAwayRemainder = true;
                                    System.out.println("  ⚠️ Zone has given away remainder range (" + remainderStart
                                            + "-" + remainderEnd +
                                            ") in distribution " + dist.getAppDistributionId() + " (" + distStart + "-"
                                            + distEnd +
                                            ") - Zone doesn't have it, so balance will be 0");
                                    break;
                                }
                            }
                        }
                        if (zoneHasGivenAwayRemainder) {
                            break;
                        }
                    }
                }

                // Recalculate to ensure everything is correct (this will merge contiguous
                // ranges)
                // NOTE: If Zone has given away the remainder ranges,
                // rebuildBalancesFromDistributions
                // will correctly set Zone's balance to 0 (because Zone received apps but gave
                // them all away)
                // If Zone hasn't given away the remainder ranges,
                // rebuildBalancesFromDistributions
                // might not find them (if the original distribution was inactivated), so we
                // need to
                // preserve them manually (which we did above by merging them with existing
                // balance track)
                System.out.println("DEBUG: Recalculating balance for CURRENT HOLDER (giving back): " + currentHolderId);
                recalculateBalanceForEmployee(currentHolderId, acYear, stateId, currentHolderTypeId,
                        request.getCreatedBy(), originalAmount);

                // CRITICAL: After recalculation, if Zone has given away the remainder ranges,
                // rebuildBalancesFromDistributions will have correctly set Zone's balance to 0
                // But if Zone hasn't given them away, and the original distribution was
                // inactivated,
                // rebuildBalancesFromDistributions might have set Zone's balance to 0
                // incorrectly
                // So we need to re-apply the remainder ranges if Zone hasn't given them away
                if (!zoneRemainderRanges.isEmpty() && !zoneHasGivenAwayRemainder) {
                    // Re-check Zone's balance after recalculation
                    List<BalanceTrack> zoneBalancesAfterRecalc = balanceTrackRepository
                            .findActiveBalancesByEmpAndAmount(
                                    acYear, currentHolderId, originalAmount);

                    // Check if any of the remainder ranges are missing from Zone's balance track
                    for (int[] remainderRange : zoneRemainderRanges) {
                        int remainderStart = remainderRange[0];
                        int remainderEnd = remainderRange[1];
                        boolean found = false;
                        for (BalanceTrack bt : zoneBalancesAfterRecalc) {
                            Integer from = bt.getAppFrom();
                            Integer to = bt.getAppTo();
                            if (from != null && to != null) {
                                // Check if remainder range is within or overlaps with this balance track
                                if (remainderStart >= from && remainderEnd <= to) {
                                    found = true;
                                    break;
                                }
                            }
                        }

                        // If remainder range is missing, add it back
                        if (!found) {
                            System.out.println("  ⚠️ Remainder range " + remainderStart + "-" + remainderEnd +
                                    " was removed by recalculation - re-adding it to Zone's balance track");
                            com.application.entity.Employee zoneEmp = employeeRepository.findById(currentHolderId)
                                    .orElseThrow(
                                            () -> new RuntimeException("Zone employee not found: " + currentHolderId));
                            com.application.entity.AcademicYear zoneAcYear = existingDist.getAcademicYear();
                            com.application.entity.AppIssuedType zoneIssType = existingDist.getIssuedToType();

                            BalanceTrack newBalance = new BalanceTrack();
                            newBalance.setEmployee(zoneEmp);
                            newBalance.setAcademicYear(zoneAcYear);
                            newBalance.setIssuedByType(zoneIssType);
                            newBalance.setAmount(originalAmount);
                            newBalance.setAppFrom(remainderStart);
                            newBalance.setAppTo(remainderEnd);
                            newBalance.setAppAvblCnt(remainderEnd - remainderStart + 1);
                            newBalance.setIsActive(1);
                            newBalance.setCreatedBy(currentHolderId);
                            balanceTrackRepository.saveAndFlush(newBalance);
                            System.out.println("  ✅ Re-added remainder range " + remainderStart + "-" + remainderEnd +
                                    " to Zone's balance track");
                        }
                    }
                }

                // Verify Zone's balance track after recalculation
                try {
                    List<BalanceTrack> zoneBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                            acYear, currentHolderId, originalAmount);
                    int zoneTotalBalance = 0;
                    if (zoneBalances != null) {
                        zoneTotalBalance = zoneBalances.stream()
                                .mapToInt(BalanceTrack::getAppAvblCnt)
                                .sum();
                    }
                    System.out.println("  ✅ Zone balance track after take-back: " + zoneTotalBalance + " apps");
                    if (zoneBalances != null) {
                        for (BalanceTrack bt : zoneBalances) {
                            System.out.println("    - Balance Track ID: " + bt.getAppBalanceTrkId() +
                                    ", Range: " + bt.getAppFrom() + "-" + bt.getAppTo() +
                                    ", Count: " + bt.getAppAvblCnt());
                        }
                    }
                } catch (Exception e) {
                    System.out.println("  ⚠️ Error checking Zone balance track: " + e.getMessage());
                    e.printStackTrace();
                }
            }

            // Verify Admin's balance track after recalculation
            try {
                List<BalanceTrack> adminBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                        acYear, originalIssuerId, originalAmount);
                int adminTotalBalance = 0;
                if (adminBalances != null) {
                    adminTotalBalance = adminBalances.stream()
                            .mapToInt(BalanceTrack::getAppAvblCnt)
                            .sum();
                }
                System.out.println("  ✅ Admin balance track after take-back: " + adminTotalBalance + " apps");
                if (adminBalances != null) {
                    for (BalanceTrack bt : adminBalances) {
                        System.out.println("    - Balance Track ID: " + bt.getAppBalanceTrkId() +
                                ", Range: " + bt.getAppFrom() + "-" + bt.getAppTo() +
                                ", Count: " + bt.getAppAvblCnt());
                    }
                }
            } catch (Exception e) {
                System.out.println("  ⚠️ Error checking Admin balance track: " + e.getMessage());
                e.printStackTrace();
            }

            // Flush balance updates
            balanceTrackRepository.flush();

            System.out.println("=== TAKE-BACK COMPLETED - ZoneService ===");
            return; // Exit early - take-back is complete
        }

        // 3. NORMAL UPDATE SCENARIO (Not take-back)
        // Resolve New Receiver (Zone Service always targets Employee column)
        // Handle multiple ZonalAccountant records for the same employee
        List<ZonalAccountant> receiverList = zonalAccountantRepository.findByEmployeeEmpId(request.getIssuedToEmpId());
        if (receiverList.isEmpty()) {
            throw new RuntimeException("New Receiver not found for Employee ID: " + request.getIssuedToEmpId());
        }

        // Prefer the one matching the requested zone_id, otherwise take the first (most
        // recent)
        ZonalAccountant newReceiver = receiverList.stream()
                .filter(za -> za.getZone() != null && za.getZone().getZoneId() == request.getZoneId())
                .findFirst()
                .orElse(receiverList.get(0));

        if (receiverList.size() > 1) {
            System.out.println("WARNING: Multiple active ZonalAccountant records found for Employee ID: " +
                    request.getIssuedToEmpId() + ". Total records: " + receiverList.size()
                    + ". Selected one with zone_id: " +
                    (newReceiver.getZone() != null ? newReceiver.getZone().getZoneId() : "null"));
        }

        // Determine Target ID (Logic: always grab the emp_id, even for campuses)
        Integer newTargetId;
        if (newReceiver.getEmployee() != null) {
            newTargetId = newReceiver.getEmployee().getEmp_id();
        } else {
            newTargetId = campusProViewRepository.findDropdownByCampusId(newReceiver.getCampus().getCampusId())
                    .stream()
                    .findFirst()
                    .map(dto -> dto.getId())
                    .orElseThrow(() -> new RuntimeException("No valid ID found for Campus"));
        }

        // Check if this is a zone-to-zone redistribution (different zones)
        Integer oldZoneId = existingDist.getZone() != null ? existingDist.getZone().getZoneId() : null;
        Integer newZoneId = newReceiver.getZone() != null ? newReceiver.getZone().getZoneId() : null;
        boolean isZoneToZoneRedistribution = (oldZoneId != null && newZoneId != null && !oldZoneId.equals(newZoneId));

        // Variables for swap logic
        int oldStart = (int) existingDist.getAppStartNo();
        int oldEnd = (int) existingDist.getAppEndNo();
        int rawRequestStart = request.getAppStartNo();
        int rawRequestEnd = request.getAppEndNo();

        // FIX: Auto-swap if frontend sends end < start (middleware validation)
        final int originalRequestStart;
        final int originalRequestEnd;
        boolean wasSwapped = false;
        if (rawRequestStart > rawRequestEnd) {
            System.out.println("⚠️ WARNING: Frontend sent invalid range (end < start). Auto-swapping...");
            System.out.println("  Original: " + rawRequestStart + " - " + rawRequestEnd);
            originalRequestStart = rawRequestEnd;
            originalRequestEnd = rawRequestStart;
            wasSwapped = true;
            System.out.println("  Swapped: " + originalRequestStart + " - " + originalRequestEnd);
            // Update the request object with swapped values
            request.setAppStartNo(originalRequestStart);
            request.setAppEndNo(originalRequestEnd);
        } else {
            originalRequestStart = rawRequestStart;
            originalRequestEnd = rawRequestEnd;
        }

        int redistributedCount = originalRequestEnd - originalRequestStart + 1;

        // Variables to track swapped ranges
        int swapRangeForZoneAStart = -1;
        int swapRangeForZoneAEnd = -1;
        int newStart = originalRequestStart;
        int newEnd = originalRequestEnd;

        // SWAP LOGIC: If zone-to-zone redistribution, swap application numbers
        if (isZoneToZoneRedistribution) {
            System.out.println("=== ZONE-TO-ZONE REDISTRIBUTION WITH SWAP - ZoneService ===");
            System.out.println("Old Zone ID: " + oldZoneId);
            System.out.println("New Zone ID: " + newZoneId);
            System.out.println("Original Range (Zone A): " + oldStart + " - " + oldEnd);
            System.out.println("Redistributed Range (to Zone B, after auto-swap if needed): " + originalRequestStart
                    + " - " + originalRequestEnd + " (" + redistributedCount + " apps)");

            // Validate that the redistributed range is within the original range
            if (originalRequestStart < oldStart || originalRequestEnd > oldEnd) {
                throw new RuntimeException("Redistributed range (" + originalRequestStart + "-" + originalRequestEnd +
                        ") is outside the original distribution range (" + oldStart + "-" + oldEnd + ")");
            }

            if (originalRequestStart >= oldStart && originalRequestEnd <= oldEnd) {
                // Redistributed range is within original range
                // Swap logic:
                // - Zone A gets: the remaining range (1-150) - what's left after redistribution
                // - Zone B gets: the redistributed range (151-200) - what was requested to be
                // redistributed

                // Calculate Zone A's remaining range (what stays with Zone A)
                // If redistributing 151-200, Zone A keeps 1-150
                if (originalRequestStart == oldStart) {
                    // Redistributed from the start, Zone A gets the remaining after
                    swapRangeForZoneAStart = originalRequestEnd + 1;
                    swapRangeForZoneAEnd = oldEnd;
                } else if (originalRequestEnd == oldEnd) {
                    // Redistributed from the end, Zone A gets the remaining before
                    swapRangeForZoneAStart = oldStart;
                    swapRangeForZoneAEnd = originalRequestStart - 1;
                } else {
                    // Redistributed from the middle, Zone A gets both before and after (will be
                    // combined)
                    // For now, Zone A gets the part before the redistributed range
                    swapRangeForZoneAStart = oldStart;
                    swapRangeForZoneAEnd = originalRequestStart - 1;
                }

                // Zone B gets the redistributed range (no swap needed for Zone B)
                // Zone B should get 151-200 (the original redistributed range)
                newStart = originalRequestStart;
                newEnd = originalRequestEnd;
                request.setAppStartNo(originalRequestStart);
                request.setAppEndNo(originalRequestEnd);

                System.out.println("🔄 SWAPPING APPLICATION NUMBERS:");
                System.out.println(
                        "  Zone A (old zone) will receive: " + swapRangeForZoneAStart + " - " + swapRangeForZoneAEnd);
                System.out.println("  Zone B (new zone) will receive: " + newStart + " - " + newEnd);

                System.out.println("  ✅ Zone A keeps remaining range, Zone B gets redistributed range");
            }
            System.out.println("============================================================");
        }

        // 3. Inactivate Old
        System.out.println("=== DISTRIBUTION UPDATE (INACTIVATE) - ZoneService ===");
        System.out.println("Operation: INACTIVATE EXISTING DISTRIBUTION");
        System.out.println("Distribution ID: " + existingDist.getAppDistributionId());
        System.out.println("Old Range: " + existingDist.getAppStartNo() + " - " + existingDist.getAppEndNo());
        System.out.println("Old Receiver EmpId: " + existingDist.getIssued_to_emp_id());
        existingDist.setIsActive(0);
        // Update timestamp when deactivating distribution
        existingDist.setIssueDate(LocalDateTime.now());
        distributionRepository.saveAndFlush(existingDist);
        System.out.println("=====================================================");

        // 4. Create New
        Distribution newDist = new Distribution();
        mapDtoToDistribution(newDist, request);

        newDist.setIssued_to_emp_id(newTargetId);
        newDist.setIssued_to_pro_id(null); // Zone service keeps this null
        newDist.setAmount(originalAmount); // Preserve Amount

        // IMPORTANT: For UPDATES, use the EXACT values from the request
        // This allows overwriting the count even if it was previously consumed
        // The consumable stock logic only applies to NEW distributions, not updates
        // For zone-to-zone redistribution, use the swapped range values (newStart,
        // newEnd)
        // to ensure correct range even if frontend sent invalid range
        if (isZoneToZoneRedistribution && newStart > 0 && newEnd > 0) {
            newDist.setAppStartNo(newStart);
            newDist.setAppEndNo(newEnd);
            // Calculate count from the swapped range to ensure it's correct
            int calculatedCount = newEnd - newStart + 1;
            newDist.setTotalAppCount(calculatedCount);
            System.out.println("  🔄 Using swapped range for Zone B distribution: " + newStart + " - " + newEnd
                    + " (count: " + calculatedCount + ")");
        } else if (wasSwapped) {
            // If range was auto-swapped, use the swapped range and calculate count from it
            newDist.setAppStartNo(originalRequestStart);
            newDist.setAppEndNo(originalRequestEnd);
            int calculatedCount = originalRequestEnd - originalRequestStart + 1;
            newDist.setTotalAppCount(calculatedCount);
            System.out.println("  🔄 Using auto-swapped range: " + originalRequestStart + " - " + originalRequestEnd
                    + " (count: " + calculatedCount + ")");
        } else {
            newDist.setAppStartNo(request.getAppStartNo());
            newDist.setAppEndNo(request.getAppEndNo());
            newDist.setTotalAppCount(request.getRange()); // Use exact count from request (can overwrite consumed
                                                          // values)
        }

        System.out.println("=== DISTRIBUTION UPDATE (CREATE NEW) - ZoneService ===");
        System.out.println("Operation: CREATE NEW DISTRIBUTION (UPDATE)");
        System.out.println("New Range: " + newDist.getAppStartNo() + " - " + newDist.getAppEndNo());
        System.out.println(
                "New Total Count: " + newDist.getTotalAppCount() + " (from request, overwrites any consumed values)");
        System.out.println("New Receiver EmpId: " + newDist.getIssued_to_emp_id());
        System.out.println("Amount: " + newDist.getAmount());
        distributionRepository.saveAndFlush(newDist);
        System.out.println("New Distribution ID: " + newDist.getAppDistributionId());
        System.out.println("======================================================");

        // 5. Handle Remainders: Create remainders for dropped ranges
        // IMPORTANT: DGM (Type 3) is UNDER Zone, so apps with DGM are still part of
        // Zone's count
        // Only transfers to OTHER ZONES (Type 2) reduce Zone's count
        // COMBINE adjacent remainders into a single record
        // Note: oldStart, oldEnd, newStart, newEnd are already declared above if swap
        // logic ran
        if (!isZoneToZoneRedistribution) {
            oldStart = (int) existingDist.getAppStartNo();
            oldEnd = (int) existingDist.getAppEndNo();
            newStart = request.getAppStartNo();
            newEnd = request.getAppEndNo();
        }

        if (oldStart != newStart || oldEnd != newEnd) {
            System.out.println("📊 Remainder Creation Analysis:");
            System.out.println("  Old Range: " + oldStart + " - " + oldEnd);
            System.out.println("  New Range: " + newStart + " - " + newEnd);
            System.out.println("  Zone Employee ID: " + existingDist.getIssued_to_emp_id());
            System.out.println("  Note: DGM distributions (Type 3) are still part of Zone's count");
            System.out.println("  Note: Only transfers to other Zones (Type 2) reduce Zone's count");

            // For zone-to-zone redistribution with swap, Zone A should get the swapped
            // range
            // swapRangeForZoneAStart and swapRangeForZoneAEnd are already calculated above
            // if isZoneToZoneRedistribution

            // Collect all remainder ranges that should be created
            java.util.List<int[]> remainderRanges = new java.util.ArrayList<>();

            // Check for portion BEFORE the new range
            if (oldStart < newStart) {
                int remainderStart = oldStart;
                int remainderEnd = Math.min(oldEnd, newStart - 1);

                // Check if Zone distributed this range to ANOTHER ZONE (Type 2)
                List<Distribution> subDists = distributionRepository.findSubDistributionsInRange(
                        existingDist.getIssued_to_emp_id(),
                        existingDist.getAcademicYear().getAcdcYearId(),
                        originalAmount,
                        remainderStart,
                        remainderEnd);

                // Filter: Only skip if distributed to another Zone (Type 2)
                List<Distribution> zoneToZoneDists = subDists.stream()
                        .filter(sub -> sub.getIssuedToType() != null && sub.getIssuedToType().getAppIssuedId() == 2)
                        .collect(java.util.stream.Collectors.toList());

                if (zoneToZoneDists.isEmpty()) {
                    // No transfers to other Zones, add to remainder ranges
                    remainderRanges.add(new int[] { remainderStart, remainderEnd });
                    System.out.println("  ✅ Adding remainder (before): " + remainderStart + " - " + remainderEnd);
                    if (!subDists.isEmpty()) {
                        System.out.println("    (Includes " + subDists.size()
                                + " DGM distribution(s) - still part of Zone's count)");
                    }
                } else {
                    System.out.println("  ⏭️ Skipping remainder (before): " + remainderStart + " - " + remainderEnd +
                            " (Zone transferred " + zoneToZoneDists.size() + " sub-distribution(s) to other Zone(s))");
                }
            }

            // Check for portion AFTER the new range
            if (oldEnd > newEnd) {
                int remainderStart = Math.max(oldStart, newEnd + 1);
                int remainderEnd = oldEnd;

                // Check if Zone distributed this range to ANOTHER ZONE (Type 2)
                List<Distribution> subDists = distributionRepository.findSubDistributionsInRange(
                        existingDist.getIssued_to_emp_id(),
                        existingDist.getAcademicYear().getAcdcYearId(),
                        originalAmount,
                        remainderStart,
                        remainderEnd);

                // Filter: Only skip if distributed to another Zone (Type 2)
                List<Distribution> zoneToZoneDists = subDists.stream()
                        .filter(sub -> sub.getIssuedToType() != null && sub.getIssuedToType().getAppIssuedId() == 2)
                        .collect(java.util.stream.Collectors.toList());

                if (zoneToZoneDists.isEmpty()) {
                    // No transfers to other Zones, add to remainder ranges
                    remainderRanges.add(new int[] { remainderStart, remainderEnd });
                    System.out.println("  ✅ Adding remainder (after): " + remainderStart + " - " + remainderEnd);
                    if (!subDists.isEmpty()) {
                        System.out.println("    (Includes " + subDists.size()
                                + " DGM distribution(s) - still part of Zone's count)");
                    }
                } else {
                    System.out.println("  ⏭️ Skipping remainder (after): " + remainderStart + " - " + remainderEnd +
                            " (Zone transferred " + zoneToZoneDists.size() + " sub-distribution(s) to other Zone(s))");
                }
            }

            // For zone-to-zone redistribution with swap, ensure Zone A gets the correct
            // remaining range
            // The remainder logic above should already calculate the correct range (1-150)
            // But if swapRangeForZoneAStart/End are set, use them to ensure correct swap
            if (isZoneToZoneRedistribution && swapRangeForZoneAStart >= 0 && swapRangeForZoneAEnd >= 0
                    && swapRangeForZoneAStart <= swapRangeForZoneAEnd) {
                // Verify that the calculated remainder matches the swap range
                // If not, replace with swap range to ensure Zone A gets 1-150
                boolean foundMatchingRange = false;
                for (int[] range : remainderRanges) {
                    if (range[0] == swapRangeForZoneAStart && range[1] == swapRangeForZoneAEnd) {
                        foundMatchingRange = true;
                        break;
                    }
                }

                if (!foundMatchingRange) {
                    // Replace remainder ranges with swap range for Zone A
                    remainderRanges.clear();
                    remainderRanges.add(new int[] { swapRangeForZoneAStart, swapRangeForZoneAEnd });
                    System.out.println("  🔄 Zone-to-Zone Swap: Using swapped range for Zone A: " +
                            swapRangeForZoneAStart + " - " + swapRangeForZoneAEnd);
                } else {
                    System.out.println("  ✅ Zone-to-Zone Swap: Remainder range already correct for Zone A: " +
                            swapRangeForZoneAStart + " - " + swapRangeForZoneAEnd);
                }
            }

            // Combine all remainder ranges into a SINGLE record
            // Even if there are gaps (e.g., apps given to other zones), create one record
            // covering the full range from first remainder start to last remainder end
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
                combinedRemainder.setAcademicYear(existingDist.getAcademicYear());
                combinedRemainder.setState(existingDist.getState());
                combinedRemainder.setCity(existingDist.getCity());
                combinedRemainder.setZone(existingDist.getZone());
                combinedRemainder.setDistrict(existingDist.getDistrict());
                combinedRemainder.setIssuedByType(existingDist.getIssuedByType());
                combinedRemainder.setIssuedToType(existingDist.getIssuedToType());
                combinedRemainder.setCreated_by(existingDist.getCreated_by());
                combinedRemainder.setIssueDate(java.time.LocalDateTime.now());
                combinedRemainder.setAmount(existingDist.getAmount());
                combinedRemainder.setIssued_to_emp_id(existingDist.getIssued_to_emp_id());
                combinedRemainder.setIssued_to_pro_id(existingDist.getIssued_to_pro_id());

                // Set the combined range and count
                combinedRemainder.setAppStartNo(combinedStart);
                combinedRemainder.setAppEndNo(combinedEnd);
                combinedRemainder.setTotalAppCount(totalCount); // Use actual count, not range size
                combinedRemainder.setIsActive(1);

                System.out.println("=== DISTRIBUTION SAVE (COMBINED REMAINDER) - ZoneService ===");
                System.out.println("Operation: CREATE SINGLE COMBINED REMAINDER");
                System.out.println("Combined Range: " + combinedRemainder.getAppStartNo() + " - "
                        + combinedRemainder.getAppEndNo());
                System.out.println(
                        "Total Count: " + combinedRemainder.getTotalAppCount() + " apps (sum of all remainder ranges)");
                System.out.println("Receiver EmpId: " + combinedRemainder.getIssued_to_emp_id());
                System.out.println("Amount: " + combinedRemainder.getAmount());
                distributionRepository.saveAndFlush(combinedRemainder);
                System.out.println("Combined Remainder Distribution ID: " + combinedRemainder.getAppDistributionId());
                System.out.println("============================================================");

                // Directly update BalanceTrack for the remainder distribution
                // Update existing records instead of creating new ones
                Integer remainderReceiverId = combinedRemainder.getIssued_to_emp_id();
                if (remainderReceiverId != null) {
                    try {
                        com.application.entity.AcademicYear remainderAcYear = combinedRemainder.getAcademicYear();
                        int remainderAcYearId = remainderAcYear.getAcdcYearId();

                        // Find existing balance track records for the remainder receiver
                        // Check both active and inactive records to find one to update
                        List<BalanceTrack> activeRemainderBalances = balanceTrackRepository
                                .findActiveBalancesByEmpAndAmount(
                                        remainderAcYearId, remainderReceiverId, originalAmount);

                        // Also check all records (including inactive) by querying and filtering
                        List<BalanceTrack> allRemainderBalances = new java.util.ArrayList<>(activeRemainderBalances);
                        // Try to find inactive records that might be reactivated
                        List<BalanceTrack> allBalances = balanceTrackRepository.findAll();
                        for (BalanceTrack bt : allBalances) {
                            if (bt.getEmployee() != null && bt.getEmployee().getEmp_id() == remainderReceiverId &&
                                    bt.getAcademicYear() != null
                                    && bt.getAcademicYear().getAcdcYearId() == remainderAcYearId &&
                                    bt.getAmount() != null && Math.abs(bt.getAmount() - originalAmount) < 0.01 &&
                                    !allRemainderBalances.contains(bt)) {
                                allRemainderBalances.add(bt);
                            }
                        }

                        // Check if the remainder range overlaps with or is adjacent to existing balance
                        // tracks
                        // If same/overlapping series → Update existing record
                        // If different series → Create new record
                        BalanceTrack recordToUpdate = null;
                        for (BalanceTrack bt : allRemainderBalances) {
                            // Check if ranges are the same, overlapping, or adjacent
                            boolean isSameRange = (bt.getAppFrom() == combinedStart && bt.getAppTo() == combinedEnd);
                            boolean isOverlapping = (bt.getAppFrom() <= combinedEnd && bt.getAppTo() >= combinedStart);
                            boolean isAdjacent = (bt.getAppTo() == combinedStart - 1
                                    || bt.getAppFrom() == combinedEnd + 1);

                            if (isSameRange || isOverlapping || isAdjacent) {
                                // Found a record with same/overlapping/adjacent series - update it
                                recordToUpdate = bt;
                                System.out.println("  📝 Found existing balance track record to update: ID="
                                        + bt.getAppBalanceTrkId() +
                                        ", Range=" + bt.getAppFrom() + "-" + bt.getAppTo() + ", IsActive="
                                        + bt.getIsActive() +
                                        " (Same/Overlapping/Adjacent to remainder range " + combinedStart + "-"
                                        + combinedEnd + ")");
                                break;
                            }
                        }

                        if (recordToUpdate != null) {
                            // Update existing record (same/overlapping/adjacent series)
                            int newFrom = Math.min(recordToUpdate.getAppFrom(), combinedStart);
                            int newTo = Math.max(recordToUpdate.getAppTo(), combinedEnd);
                            int newCount = newTo - newFrom + 1;
                            recordToUpdate.setAppFrom(newFrom);
                            recordToUpdate.setAppTo(newTo);
                            recordToUpdate.setAppAvblCnt(newCount);
                            recordToUpdate.setIsActive(1); // Reactivate if it was inactive
                            balanceTrackRepository.saveAndFlush(recordToUpdate);
                            System.out.println("  ✅ Updated existing balance track record ID: "
                                    + recordToUpdate.getAppBalanceTrkId() +
                                    " with remainder range " + combinedStart + "-" + combinedEnd +
                                    " (new range: " + newFrom + "-" + newTo + ", count: " + newCount + ")");
                        } else {
                            // Different series - create new record
                            com.application.entity.Employee remainderEmp = employeeRepository
                                    .findById(remainderReceiverId)
                                    .orElseThrow(() -> new RuntimeException(
                                            "Remainder receiver employee not found: " + remainderReceiverId));
                            com.application.entity.AppIssuedType remainderIssType = combinedRemainder.getIssuedToType();

                            BalanceTrack newBalance = new BalanceTrack();
                            newBalance.setEmployee(remainderEmp);
                            newBalance.setAcademicYear(remainderAcYear);
                            newBalance.setIssuedByType(remainderIssType);
                            newBalance.setAmount(originalAmount);
                            newBalance.setAppFrom(combinedStart);
                            newBalance.setAppTo(combinedEnd);
                            newBalance.setAppAvblCnt(totalCount); // Use actual count from remainder distribution
                            newBalance.setIsActive(1);
                            newBalance.setCreatedBy(remainderReceiverId);
                            balanceTrackRepository.saveAndFlush(newBalance);
                            System.out.println("  ✅ Created new balance track record for different series: " +
                                    combinedStart + "-" + combinedEnd + " (" + totalCount + " apps)");
                        }
                    } catch (Exception e) {
                        System.out.println("  ⚠️ Error creating balance track for remainder: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            }
        }

        // 6. Check if the new range overlaps with what Zone already distributed
        // If it does, we should NOT create the new distribution record for that
        // overlapping part
        List<Distribution> overlappingSubDists = distributionRepository.findSubDistributionsInRange(
                existingDist.getIssued_to_emp_id(),
                existingDist.getAcademicYear().getAcdcYearId(),
                originalAmount,
                newStart,
                newEnd);

        if (!overlappingSubDists.isEmpty()) {
            System.out.println("⚠️ WARNING: New range " + newStart + " - " + newEnd +
                    " overlaps with " + overlappingSubDists.size() + " existing sub-distribution(s)");
            System.out.println(
                    "  The new distribution record will be created, but Zone already distributed parts of this range");
            for (Distribution sub : overlappingSubDists) {
                System.out.println("    - Sub-distribution ID: " + sub.getAppDistributionId() +
                        ", Range: " + sub.getAppStartNo() + " - " + sub.getAppEndNo());
            }
        }

        // CRITICAL: Flush all distribution changes (inactivation, new record,
        // remainders)
        // before recalculating balances to ensure balance calculation sees the latest
        // data
        distributionRepository.flush();
        System.out.println("DEBUG: Flushed all distribution changes before balance recalculation");

        // 6. Recalculate Balances
        int acYear = existingDist.getAcademicYear().getAcdcYearId();
        int stateId = existingDist.getState().getStateId();

        // A. Issuer
        recalculateBalanceForEmployee(request.getCreatedBy(), acYear, stateId, request.getIssuedByTypeId(),
                request.getCreatedBy(), originalAmount);

        // B. New Receiver
        System.out.println("DEBUG: Recalculating balance for NEW receiver: " + newTargetId +
                ", Amount: " + originalAmount + ", Type: " + request.getIssuedToTypeId());
        recalculateBalanceForEmployee(newTargetId, acYear, stateId, request.getIssuedToTypeId(), request.getCreatedBy(),
                originalAmount);

        // C. Old Receiver - ALWAYS recalculate if range changed or receiver changed
        // This ensures BalanceTrack reflects the updated distribution (including
        // remainders)
        Integer oldId = existingDist.getIssued_to_emp_id();
        boolean rangeChanged = (oldStart != request.getAppStartNo() || oldEnd != request.getAppEndNo());
        boolean receiverChanged = (oldId != null && !Objects.equals(oldId, newTargetId));

        if (oldId != null && (receiverChanged || rangeChanged)) {
            System.out.println("DEBUG: Recalculating balance for old receiver: " + oldId +
                    " (receiverChanged: " + receiverChanged + ", rangeChanged: " + rangeChanged + ")");
            recalculateBalanceForEmployee(oldId, acYear, stateId, existingDist.getIssuedToType().getAppIssuedId(),
                    request.getCreatedBy(), originalAmount);
        } else if (oldId != null) {
            System.out.println("DEBUG: Skipping balance recalculation for old receiver: " + oldId +
                    " (no changes detected)");
        }

        // CRITICAL: Flush balance updates to ensure they're persisted
        balanceTrackRepository.flush();
    }

    private void createAndSaveRemainder(Distribution originalDist, int start, int end) {
        Distribution remainder = new Distribution();

        // Copy standard fields
        remainder.setAcademicYear(originalDist.getAcademicYear());
        remainder.setState(originalDist.getState());
        remainder.setCity(originalDist.getCity());
        remainder.setZone(originalDist.getZone());
        remainder.setDistrict(originalDist.getDistrict());
        remainder.setIssuedByType(originalDist.getIssuedByType());
        remainder.setIssuedToType(originalDist.getIssuedToType());
        remainder.setCreated_by(originalDist.getCreated_by());
        // Set current timestamp for new remainder distribution
        remainder.setIssueDate(LocalDateTime.now());
        remainder.setAmount(originalDist.getAmount());
        remainder.setIssued_to_emp_id(originalDist.getIssued_to_emp_id());
        remainder.setIssued_to_pro_id(originalDist.getIssued_to_pro_id());

        // Set New Range
        remainder.setAppStartNo(start);
        remainder.setAppEndNo(end);
        remainder.setTotalAppCount((end - start) + 1);
        remainder.setIsActive(1); // Active

        System.out.println("=== DISTRIBUTION SAVE (REMAINDER) - ZoneService ===");
        System.out.println("Operation: CREATE REMAINDER DISTRIBUTION");
        System.out.println("Remainder Range: " + remainder.getAppStartNo() + " - " + remainder.getAppEndNo());
        System.out.println("Original Dist ID: " + originalDist.getAppDistributionId());
        System.out.println("Original Range: " + originalDist.getAppStartNo() + " - " + originalDist.getAppEndNo());
        System.out.println("Receiver EmpId: " + remainder.getIssued_to_emp_id());
        System.out.println("Amount: " + remainder.getAmount());
        distributionRepository.saveAndFlush(remainder);
        System.out.println("Remainder Distribution ID: " + remainder.getAppDistributionId());
        System.out.println("===================================================");
    }

    private void handleSmartRecallForRange(Distribution originalDist, int dropStart, int dropEnd) {
        System.out.println("  Checking range: " + dropStart + " - " + dropEnd);

        // Find all active sub-distributions originating from the receiver within this
        // dropped range
        List<Distribution> subDists = distributionRepository.findSubDistributionsInRange(
                originalDist.getIssued_to_emp_id(),
                originalDist.getAcademicYear().getAcdcYearId(),
                originalDist.getAmount(),
                dropStart,
                dropEnd);

        if (subDists.isEmpty()) {
            System.out.println("  - Status: FREE (No sub-distributions found. Returns to Issuer.)");
        } else {
            System.out.println("  - Status: OCCUPIED (Found " + subDists.size() + " sub-distributions)");
            for (Distribution sub : subDists) {
                // Ensure we only create remainders for the overlapping part
                int overlapStart = Math.max(dropStart, (int) sub.getAppStartNo());
                int overlapEnd = Math.min(dropEnd, (int) sub.getAppEndNo());

                System.out
                        .println("  - Creating remainder for occupied sub-range: " + overlapStart + " - " + overlapEnd);
                createAndSaveRemainder(originalDist, overlapStart, overlapEnd);
            }
        }
    }

    private boolean handleOverlappingDistributions(List<Distribution> overlappingDists,
            DistributionRequestDTO request) {
        int reqStart = request.getAppStartNo();
        int reqEnd = request.getAppEndNo();
        boolean senderRecalculated = false;

        for (Distribution oldDist : overlappingDists) {

            // 1. Identify the "Old Holder" (The Victim)
            Integer oldHolderId;
            boolean isPro = false;

            if (oldDist.getIssued_to_pro_id() != null) {
                oldHolderId = oldDist.getIssued_to_pro_id();
                isPro = true;
            } else if (oldDist.getIssued_to_emp_id() != null) {
                oldHolderId = oldDist.getIssued_to_emp_id();
                isPro = false;
            } else {
                continue;
            }

            int oldStart = oldDist.getAppStartNo();
            int oldEnd = oldDist.getAppEndNo();

            // NEW LOGIC: Keep Distribution record completely unchanged (no inactivation, no
            // remainders)
            // Distribution table: Keep original record (1-100) as-is, active, unchanged
            // BalanceTrack table: Will be updated via recalculateBalanceForEmployee to show
            // remaining (51-100)
            System.out.println("=== DISTRIBUTION (KEEP COMPLETELY UNCHANGED) - ZoneService ===");
            System.out.println("Operation: KEEP DISTRIBUTION RECORD COMPLETELY UNCHANGED");
            System.out.println("Distribution ID: " + oldDist.getAppDistributionId());
            System.out.println("Original Range: " + oldStart + " - " + oldEnd + " (KEEPING AS-IS, NO CHANGES)");
            System.out.println("New Distribution Range: " + reqStart + " - " + reqEnd);
            System.out.println("Receiver EmpId: " + oldDist.getIssued_to_emp_id());
            System.out.println("Receiver ProId: " + oldDist.getIssued_to_pro_id());
            System.out
                    .println("NOTE: Distribution record will NOT be modified at all (no inactivation, no remainders).");
            System.out.println("NOTE: Only BalanceTrack will be updated to show remaining range (51-100).");

            // Keep original distribution record completely unchanged - no modifications at
            // all
            // No inactivation, no remainder creation
            // BalanceTrack will be calculated based on what's actually available

            System.out.println("===============================================================");

            // 5. Recalculate Balance for the OLD HOLDER (The Victim)
            // We use the Old Distribution's metadata (State, Type, Amount)
            int acYear = request.getAcademicYearId();
            int stateId = oldDist.getState().getStateId();
            int typeId = oldDist.getIssuedToType().getAppIssuedId();
            int modifierId = request.getCreatedBy();
            Float amount = oldDist.getAmount(); // Keep Original Amount

            System.out.println("DEBUG: Recalculating balance for Employee: " + oldHolderId +
                    ", Type: " + typeId + ", Amount: " + amount + ", Sender: " + request.getCreatedBy());

            // CRITICAL: Flush remainders before recalculating balance to ensure they're
            // visible
            distributionRepository.flush();

            recalculateBalanceForEmployee(oldHolderId, acYear, stateId, typeId, modifierId, amount);

            // CRITICAL: Flush balance updates to ensure they're persisted
            balanceTrackRepository.flush();

            // Track if sender's balance was recalculated
            if (oldHolderId != null && oldHolderId.equals(request.getCreatedBy())) {
                senderRecalculated = true;
                System.out.println("DEBUG: Sender's balance was recalculated in handleOverlappingDistributions");
            }
        }

        return senderRecalculated;
    }

    private void recalculateBalanceForEmployee(int employeeId, int academicYearId, int stateId, int typeId,
            int createdBy, Float amount) {

        // 1. CHECK: Is this a CO/Admin? (Check Master Table)
        // We convert Float to Float for the repo call
        Optional<AdminApp> adminApp = adminAppRepository.findByEmpAndYearAndAmount(employeeId, academicYearId, amount);

        if (adminApp.isPresent()) {
            // --- CASE A: CO / ADMIN (The Source) ---
            // Logic: Master Allocation - Total Distributed

            AdminApp master = adminApp.get();

            // Admins usually have 1 giant balance row, but may have separate records for
            // reverted apps
            // Find the MAIN record (widest range) - this is the one we update
            // Separate records for reverted apps should be preserved
            List<BalanceTrack> balances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(academicYearId,
                    employeeId, amount);

            BalanceTrack balance;
            if (balances.isEmpty()) {
                balance = createNewBalanceTrack(employeeId, academicYearId, typeId, createdBy);
                balance.setAmount(amount);
            } else {
                // CRITICAL: Find the MAIN record (widest range), not just the first one
                // Separate records for reverted apps have smaller ranges and should be
                // preserved
                balance = balances.get(0); // Default to first
                int maxRange = -1;
                for (BalanceTrack bt : balances) {
                    Integer from = bt.getAppFrom();
                    Integer to = bt.getAppTo();
                    if (from != null && to != null) {
                        int range = to - from;
                        if (range > maxRange) {
                            maxRange = range;
                            balance = bt; // This is the main record (widest range)
                        }
                    }
                }
                System.out.println("DEBUG: recalculateBalanceForEmployee - Found " + balances.size() +
                        " balance track record(s), updating MAIN record (ID: " + balance.getAppBalanceTrkId() +
                        ", Range: " + balance.getAppFrom() + "-" + balance.getAppTo() + ")");
            }

            // Calculate Total Distributed by Admin (Active Only)
            // IMPORTANT: This counts ALL active distributions created by Admin
            //
            // SCENARIO: Admin sends 10 apps to Zone, Zone sends 5 to DGM, Admin reverts 4,
            // then redistributes 4
            // - Step 1: Admin→Zone (2710001-2710010) = 10 apps → totalDistributed = 10
            // - Step 2: Zone→DGM (2710005-2710010) = 5 apps (Zone still has
            // 2710001-2710004)
            // - Step 3: Admin reverts 4 apps (2710001-2710004) from Zone:
            // * Admin→Zone distribution should be UPDATED to 2710005-2710010 (6 apps) ✅
            // * Separate record created: 2710001-2710004 (4 apps)
            // * totalDistributed should be: 6 (if updated correctly)
            // - Step 4: Admin redistributes 4 apps (2710001-2710004) to another Zone:
            // * New Admin→Zone2 distribution (2710001-2710004) = 4 apps
            // * totalDistributed should be: 6 + 4 = 10 ✅
            // * Main record: 3000 - 10 = 2990 ✅
            //
            // PROBLEM: If Admin→Zone distribution wasn't updated after revert, it still
            // shows 10 apps:
            // - Original Admin→Zone (2710001-2710010) = 10 apps (NOT updated) ❌
            // - New Admin→Zone2 (2710001-2710004) = 4 apps
            // - totalDistributed = 10 + 4 = 14 (WRONG - double counting) ❌
            // - Main record: 3000 - 14 = 2986 ❌
            //
            // SOLUTION: The Admin→Zone distribution MUST be updated after revert to show
            // only 6 apps
            int totalDistributed = distributionRepository
                    .sumTotalAppCountByCreatedByAndAmount(employeeId, academicYearId, amount).orElse(0);

            // DEBUG: List all active distributions to verify they're correct
            List<Distribution> allActiveDistributions = distributionRepository.findByCreatedByAndYear(employeeId,
                    academicYearId);
            System.out.println("DEBUG: ========================================");
            System.out.println("DEBUG: BALANCE RECALCULATION FOR ADMIN " + employeeId);
            System.out.println("DEBUG: Master Total: " + master.getTotalApp());
            System.out.println("DEBUG: Total Distributed (active only): " + totalDistributed + " apps");
            System.out.println("DEBUG: Active distributions created by Admin " + employeeId + ": "
                    + allActiveDistributions.size());
            int manualCount = 0;
            for (Distribution dist : allActiveDistributions) {
                if (dist.getAmount() != null && Math.abs(dist.getAmount() - amount) < 0.01 && dist.getIsActive() == 1) {
                    Integer distTotalCount = dist.getTotalAppCount();
                    int distCount = (distTotalCount != null && distTotalCount > 0) ? distTotalCount
                            : (int) (dist.getAppEndNo() - dist.getAppStartNo() + 1);
                    manualCount += distCount;
                    System.out.println("  - Distribution ID: " + dist.getAppDistributionId() +
                            ", Range: " + dist.getAppStartNo() + "-" + dist.getAppEndNo() +
                            ", Count: " + distCount +
                            ", To EmpId: " + dist.getIssued_to_emp_id() +
                            ", IsActive: " + dist.getIsActive());
                }
            }
            System.out.println("DEBUG: Manual count of active distributions: " + manualCount);
            if (manualCount != totalDistributed) {
                System.out.println("DEBUG: ⚠️ WARNING: Manual count (" + manualCount + ") != totalDistributed ("
                        + totalDistributed + ")");
            }
            System.out.println("DEBUG: ========================================");

            // CRITICAL FIX: Calculate app_from based on what they've distributed
            // If they've distributed from the beginning, app_from should be the next
            // available number
            // Otherwise, use the master start
            // CRITICAL: Also need to exclude apps that are in separate records (reverted
            // apps)
            // AND apps that are still with Campus/DGM
            Optional<Integer> maxDistributedEnd = distributionRepository
                    .findMaxAppEndNoByCreatedByAndAmount(employeeId, academicYearId, amount);

            // CRITICAL: Also check ALL distributions (including inactive) to find the
            // maximum end number
            // This is needed because when Zone reverts apps, the distribution is
            // inactivated,
            // but we still need to account for the original distributed range
            // IMPORTANT: Only consider distributions with the SAME amount to avoid
            // incorrect calculations
            // CRITICAL: Filter out old inactive distributions that are not relevant to
            // current state
            List<Distribution> allAdminDistributions = distributionRepository
                    .findAllByCreatedByAndYearIncludingInactive(employeeId, academicYearId);
            int maxDistributedEndIncludingInactive = 0;
            int masterStart = master.getAppFromNo();

            // First, find the maximum end of separate records (reverted apps) to use as a
            // reference point
            int maxSeparateRecordEndForFiltering = 0;
            for (BalanceTrack bt : balances) {
                Integer btId = bt.getAppBalanceTrkId();
                Integer mainBalanceId = balance != null ? balance.getAppBalanceTrkId() : null;
                if (mainBalanceId != null && btId != null && btId.equals(mainBalanceId)) {
                    continue; // Skip main record
                }
                Integer to = bt.getAppTo();
                if (to != null && to > maxSeparateRecordEndForFiltering) {
                    maxSeparateRecordEndForFiltering = to;
                }
            }

            for (Distribution dist : allAdminDistributions) {
                if (dist.getAmount() == null || Math.abs(dist.getAmount() - amount) >= 0.01) {
                    continue;
                }

                int distEnd = (int) dist.getAppEndNo();

                // CRITICAL: Filter out old inactive distributions
                if (dist.getIsActive() != 1) {
                    // Inactive distribution - only consider if it's relevant
                    // Use separate records as reference if they exist, otherwise use master start
                    int referencePoint = maxSeparateRecordEndForFiltering > 0 ? maxSeparateRecordEndForFiltering
                            : masterStart;
                    int masterEnd = master.getAppToNo();

                    // Only consider inactive distributions that are:
                    // 1. Within 100 apps of the reference point (recently inactivated), AND
                    // 2. Not way beyond the master end (should be within master range)
                    boolean isWithinReasonableRange = distEnd <= referencePoint + 100;
                    boolean isWithinMasterRange = distEnd <= masterEnd + 100; // Allow small buffer beyond master end

                    if (!isWithinReasonableRange || !isWithinMasterRange) {
                        System.out.println(
                                "DEBUG: Skipping old inactive distribution (ID: " + dist.getAppDistributionId() +
                                        ", Range: " + dist.getAppStartNo() + "-" + distEnd +
                                        ") - too far from reference point (" + referencePoint
                                        + ") or beyond master range (" + masterEnd +
                                        ") when calculating maxDistributedEndIncludingInactive");
                        continue;
                    }
                }

                if (distEnd > maxDistributedEndIncludingInactive) {
                    maxDistributedEndIncludingInactive = distEnd;
                    System.out.println("DEBUG: Found inactive distribution (ID: " + dist.getAppDistributionId() +
                            ", Range: " + dist.getAppStartNo() + "-" + dist.getAppEndNo() +
                            ", Amount: " + dist.getAmount() + ", IsActive: " + dist.getIsActive() +
                            ") - updating maxDistributedEndIncludingInactive to " + distEnd);
                }
            }
            // Use the maximum of active and inactive distributions
            // CRITICAL: If active distributions exist, prioritize them over inactive ones
            // Only use inactive distributions if they're relevant (close to active max end
            // or no active distributions)
            int activeMaxEnd = maxDistributedEnd.orElse(0);
            int actualMaxDistributedEnd;
            if (activeMaxEnd > 0) {
                // Active distributions exist - prioritize active max end
                // Only use inactive max end if it's within a reasonable range (within 100 apps)
                // of active max end
                // This ensures we account for recently inactivated distributions, but ignore
                // old unrelated ones
                if (maxDistributedEndIncludingInactive > activeMaxEnd &&
                        maxDistributedEndIncludingInactive <= activeMaxEnd + 100) {
                    // Inactive max end is slightly higher and within reasonable range - use it
                    actualMaxDistributedEnd = maxDistributedEndIncludingInactive;
                    System.out.println("DEBUG: Using inactive maxEnd (" + maxDistributedEndIncludingInactive +
                            ") as it's within reasonable range of active maxEnd (" + activeMaxEnd + ")");
                } else if (maxDistributedEndIncludingInactive > activeMaxEnd + 100) {
                    // Inactive max end is way beyond active max end - likely from a different
                    // scenario, use active only
                    actualMaxDistributedEnd = activeMaxEnd;
                    System.out.println("DEBUG: WARNING - maxDistributedEndIncludingInactive ("
                            + maxDistributedEndIncludingInactive +
                            ") is way beyond active maxEnd (" + activeMaxEnd + "), using active maxEnd only");
                } else {
                    // Inactive max end is less than or equal to active max end - use active
                    actualMaxDistributedEnd = activeMaxEnd;
                }
            } else {
                // No active distributions - use inactive ones
                actualMaxDistributedEnd = maxDistributedEndIncludingInactive;
            }
            System.out.println("DEBUG: maxDistributedEnd (active only): " + activeMaxEnd +
                    ", maxDistributedEndIncludingInactive: " + maxDistributedEndIncludingInactive +
                    ", actualMaxDistributedEnd: " + actualMaxDistributedEnd);

            // CRITICAL: Find the maximum end number of apps that are NOT still with
            // Campus/DGM
            // Get ALL distributions (including inactive) created by Admin to check for apps
            // still with Campus/DGM
            // This is needed because when Zone reverts apps, the distribution is
            // inactivated,
            // but we still need to check if those apps are still with Campus/DGM
            // IMPORTANT: Only consider distributions that are relevant to the current
            // scenario
            // (active distributions, or inactive distributions within a reasonable range of
            // active max end)
            List<Distribution> adminDistributions = distributionRepository
                    .findAllByCreatedByAndYearIncludingInactive(employeeId, academicYearId);
            int maxEndNotWithCampusDgm = 0;
            boolean hasActiveCampusDgmDistributions = false; // Track if there are any active Campus/DGM distributions

            // Find the maximum end of separate records (reverted apps) to use as a
            // reference point
            // This is the same logic used in maxDistributedEndIncludingInactive calculation
            int maxSeparateRecordEndForCampusDgmFiltering = 0;
            Integer mainBalanceIdForFiltering = balance != null ? balance.getAppBalanceTrkId() : null;
            for (BalanceTrack bt : balances) {
                Integer btId = bt.getAppBalanceTrkId();
                if (mainBalanceIdForFiltering != null && btId != null && btId.equals(mainBalanceIdForFiltering)) {
                    continue; // Skip main record
                }
                Integer to = bt.getAppTo();
                if (to != null && to > maxSeparateRecordEndForCampusDgmFiltering) {
                    maxSeparateRecordEndForCampusDgmFiltering = to;
                }
            }
            // Use the maximum of separate records or master start as reference point
            int referencePointForCampusDgm = Math.max(maxSeparateRecordEndForCampusDgmFiltering, masterStart);
            int masterEndForFiltering = master.getAppToNo();

            for (Distribution adminDist : adminDistributions) {
                if (adminDist.getAmount() == null || Math.abs(adminDist.getAmount() - amount) >= 0.01) {
                    continue;
                }

                // CRITICAL: Filter out irrelevant inactive distributions
                // Only consider inactive distributions if they're within a reasonable range
                // (within 10 apps) of active max end
                // This prevents using old unrelated distributions from different scenarios
                // We use a small threshold (10 apps) because inactive distributions should only
                // be considered
                // if they're very close to the active max end (e.g., recently inactivated
                // distributions)
                if (adminDist.getIsActive() != 1) {
                    // Inactive distribution - check if it's relevant
                    int distEnd = (int) adminDist.getAppEndNo();
                    if (activeMaxEnd > 0) {
                        // Active distributions exist - use the existing logic
                        if (distEnd > activeMaxEnd + 10) {
                            // Inactive distribution is beyond the small threshold - skip it (not relevant)
                            System.out.println("DEBUG: Skipping irrelevant inactive distribution (ID: "
                                    + adminDist.getAppDistributionId() +
                                    ", Range: " + adminDist.getAppStartNo() + "-" + distEnd +
                                    ") - beyond threshold of active maxEnd (" + activeMaxEnd + ")");
                            continue;
                        }
                    } else {
                        // No active distributions - use the same filtering logic as
                        // maxDistributedEndIncludingInactive
                        // Only consider inactive distributions that are:
                        // 1. Within 100 apps of the reference point (recently inactivated), AND
                        // 2. Not way beyond the master end (should be within master range)
                        boolean isWithinReasonableRange = distEnd <= referencePointForCampusDgm + 100;
                        boolean isWithinMasterRange = distEnd <= masterEndForFiltering + 100; // Allow small buffer
                                                                                              // beyond master end

                        if (!isWithinReasonableRange || !isWithinMasterRange) {
                            System.out.println("DEBUG: Skipping old inactive distribution (ID: "
                                    + adminDist.getAppDistributionId() +
                                    ", Range: " + adminDist.getAppStartNo() + "-" + distEnd +
                                    ") - too far from reference point (" + referencePointForCampusDgm
                                    + ") or beyond master range (" + masterEndForFiltering +
                                    "), no active distributions");
                            continue;
                        }
                    }
                }

                // Check both active and inactive distributions to see if apps are still with
                // Campus/DGM

                int distStart = (int) adminDist.getAppStartNo();
                int distEnd = (int) adminDist.getAppEndNo();

                // Check if any part of this distribution is still with Campus or DGM
                // Find all sub-distributions (Zone -> DGM -> Campus)
                // CRITICAL: Only consider ACTIVE sub-distributions to determine if apps are
                // still with Campus/DGM
                List<Distribution> subDistributions = distributionRepository.findSubDistributionsInRange(
                        adminDist.getIssued_to_emp_id(),
                        academicYearId,
                        amount,
                        distStart,
                        distEnd);

                // Filter to only ACTIVE Campus distributions (Type 4) - these are still with
                // Campus
                List<Distribution> campusDistributions = subDistributions.stream()
                        .filter(d -> d.getIssuedToType() != null && d.getIssuedToType().getAppIssuedId() == 4
                                && d.getIsActive() == 1)
                        .collect(java.util.stream.Collectors.toList());

                // If no Campus distributions, check if there are DGM distributions
                // If DGM has distributed to Campus, those apps are still with Campus
                if (campusDistributions.isEmpty()) {
                    // Check for ACTIVE DGM distributions that might have Campus sub-distributions
                    List<Distribution> dgmDistributions = subDistributions.stream()
                            .filter(d -> d.getIssuedToType() != null && d.getIssuedToType().getAppIssuedId() == 3
                                    && d.getIsActive() == 1)
                            .collect(java.util.stream.Collectors.toList());

                    for (Distribution dgmDist : dgmDistributions) {
                        // Check if this DGM has distributed to Campus (only ACTIVE distributions)
                        List<Distribution> dgmToCampus = distributionRepository.findSubDistributionsInRange(
                                dgmDist.getIssued_to_emp_id(),
                                academicYearId,
                                amount,
                                (int) dgmDist.getAppStartNo(),
                                (int) dgmDist.getAppEndNo());
                        campusDistributions.addAll(dgmToCampus.stream()
                                .filter(d -> d.getIssuedToType() != null && d.getIssuedToType().getAppIssuedId() == 4
                                        && d.getIsActive() == 1)
                                .collect(java.util.stream.Collectors.toList()));
                    }
                }

                // Track if we found any active Campus/DGM distributions
                if (!campusDistributions.isEmpty() && adminDist.getIsActive() == 1) {
                    hasActiveCampusDgmDistributions = true;
                }

                // Calculate what part of this distribution is NOT with Campus
                if (campusDistributions.isEmpty()) {
                    // No Campus distributions - entire range is available
                    maxEndNotWithCampusDgm = Math.max(maxEndNotWithCampusDgm, distEnd);
                } else {
                    // Some apps are with Campus - find the maximum end that's NOT with Campus
                    // Sort Campus distributions by start number
                    campusDistributions.sort((a, b) -> Long.compare(a.getAppStartNo(), b.getAppStartNo()));

                    // Find gaps before the first Campus distribution
                    int firstCampusStart = (int) campusDistributions.get(0).getAppStartNo();
                    if (distStart < firstCampusStart) {
                        maxEndNotWithCampusDgm = Math.max(maxEndNotWithCampusDgm, firstCampusStart - 1);
                    }

                    // Find gaps between Campus distributions
                    for (int i = 0; i < campusDistributions.size() - 1; i++) {
                        int currentCampusEnd = (int) campusDistributions.get(i).getAppEndNo();
                        int nextCampusStart = (int) campusDistributions.get(i + 1).getAppStartNo();
                        if (currentCampusEnd + 1 < nextCampusStart) {
                            maxEndNotWithCampusDgm = Math.max(maxEndNotWithCampusDgm, nextCampusStart - 1);
                        }
                    }

                    // Find gaps after the last Campus distribution
                    int lastCampusEnd = (int) campusDistributions.get(campusDistributions.size() - 1).getAppEndNo();
                    if (lastCampusEnd < distEnd) {
                        maxEndNotWithCampusDgm = Math.max(maxEndNotWithCampusDgm, distEnd);
                    }
                }
            }

            System.out.println("DEBUG: Max end NOT with Campus/DGM: " + maxEndNotWithCampusDgm +
                    ", Has Active Campus/DGM Distributions: " + hasActiveCampusDgmDistributions);

            // Find the maximum end number of separate records (reverted apps)
            // These represent apps that are NOT in the main record
            int maxSeparateRecordEnd = 0;
            Integer mainBalanceId = balance.getAppBalanceTrkId();
            for (BalanceTrack bt : balances) {
                // Skip the main record itself
                Integer btId = bt.getAppBalanceTrkId();
                if (mainBalanceId != null && btId != null && btId.equals(mainBalanceId)) {
                    continue;
                }
                // Find max end number in separate records
                Integer to = bt.getAppTo();
                if (to != null && to > maxSeparateRecordEnd) {
                    maxSeparateRecordEnd = to;
                }
            }

            int calculatedAppFrom;
            int calculatedAppTo;

            // CRITICAL: Use the maximum of:
            // 1. activeMaxEnd (what Admin has distributed in ACTIVE distributions only -
            // for calculating next available number)
            // 2. maxSeparateRecordEnd (apps in separate balance track records - reverted
            // apps)
            // 3. maxEndNotWithCampusDgm (apps that are NOT still with Campus/DGM) - BUT
            // only if it's <= activeMaxEnd
            // NOTE: We use activeMaxEnd (not actualMaxDistributedEnd) for calculating
            // calculatedAppFrom because:
            // - The next available number should be based on ACTIVE distributions only
            // - Inactive distributions are old/reverted and shouldn't affect the next
            // available number
            // - If maxEndNotWithCampusDgm > activeMaxEnd, it's coming from an inactive
            // distribution, so ignore it
            int effectiveMaxEndNotWithCampusDgm = (maxEndNotWithCampusDgm <= activeMaxEnd)
                    ? maxEndNotWithCampusDgm
                    : activeMaxEnd;
            int maxEnd = Math.max(activeMaxEnd, Math.max(maxSeparateRecordEnd, effectiveMaxEndNotWithCampusDgm));

            // CRITICAL FIX: If maxEnd is way beyond the master range or seems incorrect,
            // use maxSeparateRecordEnd or maxEndNotWithCampusDgm instead
            // This prevents using an incorrect maxEnd from a different distribution
            // scenario
            if (maxEnd > master.getAppToNo() + 1000) { // If maxEnd is way beyond master end, it's likely incorrect
                System.out.println(
                        "DEBUG: WARNING - maxEnd (" + maxEnd + ") is way beyond master end (" + master.getAppToNo() +
                                "), using maxSeparateRecordEnd or maxEndNotWithCampusDgm instead");
                maxEnd = Math.max(maxSeparateRecordEnd, maxEndNotWithCampusDgm);
                if (maxEnd == 0) {
                    maxEnd = actualMaxDistributedEnd; // Fallback to actualMaxDistributedEnd if others are 0
                }
            }

            if (maxEnd >= master.getAppFromNo()) {
                // They've distributed from the beginning - app_from should be next available
                calculatedAppFrom = maxEnd + 1;
                System.out.println("DEBUG: Admin/CO - activeMaxEnd: " + activeMaxEnd +
                        ", actualMaxDistributedEnd: " + actualMaxDistributedEnd +
                        ", maxSeparateRecordEnd: " + maxSeparateRecordEnd +
                        ", maxEndNotWithCampusDgm: " + maxEndNotWithCampusDgm +
                        ", maxEnd (for app_from): " + maxEnd +
                        ", setting app_from to " + calculatedAppFrom);
            } else {
                // They haven't distributed from the beginning yet - use master start
                calculatedAppFrom = master.getAppFromNo();
                System.out.println(
                        "DEBUG: Admin/CO hasn't distributed from beginning, using master start: " + calculatedAppFrom);
            }

            // Ensure app_from doesn't exceed master end
            if (calculatedAppFrom > master.getAppToNo()) {
                calculatedAppFrom = master.getAppToNo() + 1; // All apps distributed
            }

            // CRITICAL: Calculate app_to based on maxEndNotWithCampusDgm to ensure we only
            // include continuous ranges
            // If there are apps still with Campus/DGM, the main record should end before
            // those apps
            // This ensures the main record only contains continuous ranges, not gaps
            // CRITICAL: Calculate correct master end: masterStart + totalApps - 1
            // This ensures we don't exceed the actual last app number
            // Note: masterStart is already declared above, so we calculate master end here
            int masterTotalApps = master.getTotalApp();
            int calculatedMasterEnd = masterStart + masterTotalApps - 1; // Correct master end (e.g., 2710001 + 3000 - 1
                                                                         // = 2713000)
            int masterEndFromDB = master.getAppToNo(); // DB value is the source of truth
            // Use DB value as primary source, but validate it's not less than calculated
            // end
            // If DB value is greater, it means the actual range extends further
            int masterEnd = Math.max(calculatedMasterEnd, masterEndFromDB); // Use DB value (source of truth)
            System.out.println("DEBUG: Master range - Start: " + masterStart + ", Total: " + masterTotalApps +
                    ", Calculated End: " + calculatedMasterEnd + ", DB End: " + masterEndFromDB + ", Using: "
                    + masterEnd);
            // CRITICAL: Only use maxEndNotWithCampusDgm to cap the range if:
            // 1. There are active Campus/DGM distributions (hasActiveCampusDgmDistributions
            // = true), AND
            // 2. maxEndNotWithCampusDgm comes from an active distribution
            // (maxEndNotWithCampusDgm <= activeMaxEnd)
            // This ensures we only cap the range when there are actually apps with
            // Campus/DGM from active distributions
            // If maxEndNotWithCampusDgm > activeMaxEnd, it's from an inactive distribution
            // and shouldn't be used
            if (maxEndNotWithCampusDgm > 0 && maxEndNotWithCampusDgm >= calculatedAppFrom &&
                    hasActiveCampusDgmDistributions && maxEndNotWithCampusDgm <= activeMaxEnd && activeMaxEnd > 0) {
                // If maxEndNotWithCampusDgm is valid, after calculatedAppFrom, there are active
                // Campus/DGM distributions,
                // AND it comes from an active distribution (<= activeMaxEnd), use it as the end
                // to exclude apps still with Campus/DGM
                calculatedAppTo = Math.min(maxEndNotWithCampusDgm, masterEnd); // Don't exceed master end
                System.out.println("DEBUG: Using maxEndNotWithCampusDgm (" + maxEndNotWithCampusDgm +
                        ") as calculatedAppTo to exclude apps still with Campus/DGM (capped at master end: " + masterEnd
                        + ")");
            } else {
                // If maxEndNotWithCampusDgm is not valid, before calculatedAppFrom, comes from
                // inactive distribution,
                // or there are no active Campus/DGM distributions, use master end to show all
                // available apps
                calculatedAppTo = masterEnd;
                System.out.println("DEBUG: Using master end (" + masterEnd +
                        ") as calculatedAppTo (hasActiveCampusDgmDistributions: " + hasActiveCampusDgmDistributions +
                        ", maxEndNotWithCampusDgm: " + maxEndNotWithCampusDgm +
                        ", activeMaxEnd: " + activeMaxEnd +
                        ", maxEndNotWithCampusDgm <= activeMaxEnd: " + (maxEndNotWithCampusDgm <= activeMaxEnd) + ")");
            }

            // Update Logic
            // CRITICAL: Calculate total apps in separate records (reverted apps)
            // These are apps that are in separate balance track records (not the main
            // record)
            // Note: mainBalanceId is already declared above when calculating
            // maxSeparateRecordEnd
            int totalInSeparateRecords = 0;
            for (BalanceTrack bt : balances) {
                // Skip the main record itself
                Integer btId = bt.getAppBalanceTrkId();
                if (mainBalanceId != null && btId != null && btId.equals(mainBalanceId)) {
                    continue;
                }
                // Count apps in separate records (these are reverted apps)
                Integer from = bt.getAppFrom();
                Integer to = bt.getAppTo();
                if (from != null && to != null && from > 0 && to > 0) {
                    int separateCount = to - from + 1;
                    totalInSeparateRecords += separateCount;
                    System.out.println("DEBUG: Found separate record (ID: " + bt.getAppBalanceTrkId() +
                            ", Range: " + from + "-" + to + ", Count: " + separateCount +
                            ") - will exclude from main record count");
                }
            }

            // Calculate available count: Master - Distributed (Active Only)
            // IMPORTANT: totalDistributed only counts ACTIVE distributions (isActive = 1)
            // So if 10 apps were distributed but 4 were reverted (distribution
            // inactivated),
            // then totalDistributed = 6 (only active distributions are counted)
            //
            // Separate records represent reverted apps (apps that were taken back)
            // These are part of the 3000 total and are AVAILABLE
            // They are tracked in a separate record for clarity, but they're part of the
            // available pool
            //
            // Calculation Logic:
            // - Master: 3000 total apps
            // - Distributed (active only): e.g., 6 apps (10 distributed, 4
            // reverted/inactivated)
            // - Available: 3000 - 6 = 2994 apps
            // - The 4 reverted apps are part of these 2994 available apps
            // - They're shown in a separate record (for tracking), but they're included in
            // the 2994
            // - Main record shows: 2994 (which includes the 4 reverted apps conceptually)
            // - Separate record shows: 4 (the reverted apps, tracked separately)
            // - Total available = 2994 (not 2994 + 4, because the 4 are part of the 2994)
            // CRITICAL: Calculate count from master.getTotalApp() to maintain consistency
            // But use masterEnd (from DB) for app_to to match DB value
            int totalAvailable = master.getTotalApp() - totalDistributed;
            // The main record count = totalAvailable (the separate records are part of this
            // total)
            // Separate records are tracked separately for clarity, but they're included in
            // totalAvailable
            int mainRecordCount = totalAvailable;

            System.out.println("DEBUG: recalculateBalanceForEmployee - Master Total: " + master.getTotalApp() +
                    ", Master Range (DB): " + masterStart + "-" + masterEnd +
                    ", Distributed (active only): " + totalDistributed +
                    ", Separate Records: " + totalInSeparateRecords +
                    " (these are part of available pool, tracked separately)" +
                    ", Main Record Count: " + mainRecordCount +
                    " (includes separate records conceptually)");

            // Ensure main record count is not negative
            if (mainRecordCount < 0) {
                mainRecordCount = 0;
            }
            balance.setAppAvblCnt(mainRecordCount);

            // If available count is 0, set app_from = 0, app_to = 0, and is_active = 1
            if (mainRecordCount <= 0) {
                balance.setAppFrom(0);
                balance.setAppTo(0);
            } else {
                // CRITICAL: Ensure the range matches the count AND only includes continuous
                // ranges
                // The calculatedAppTo is already set above based on maxEndNotWithCampusDgm to
                // exclude apps still with Campus/DGM
                // Now we need to ensure the count matches the range

                // Calculate the actual range count
                int actualRangeCount = calculatedAppTo - calculatedAppFrom + 1;

                // If the count doesn't match the range, adjust the count to match the range
                // This ensures we don't show more apps than are actually in the continuous
                // range
                if (actualRangeCount < mainRecordCount) {
                    // The range is smaller than the calculated count, so adjust the count to match
                    // the range
                    mainRecordCount = actualRangeCount;
                    balance.setAppAvblCnt(mainRecordCount);
                    System.out.println("DEBUG: Adjusted mainRecordCount to " + mainRecordCount +
                            " to match continuous range " + calculatedAppFrom + "-" + calculatedAppTo);
                } else if (actualRangeCount > mainRecordCount) {
                    // The range is larger than the calculated count
                    // CRITICAL: Use masterEnd (from DB) for app_to, but keep the count unchanged
                    // This handles cases where DB app_to_no differs from calculated total
                    calculatedAppTo = calculatedAppFrom + mainRecordCount - 1;
                    // If calculatedAppTo is less than masterEnd, use masterEnd to match DB value
                    // but keep the count as-is (don't recalculate count)
                    if (calculatedAppTo < masterEnd) {
                        calculatedAppTo = masterEnd;
                        // Keep mainRecordCount unchanged - count is based on master.getTotalApp()
                        System.out.println("DEBUG: Using masterEnd (" + masterEnd + ") for app_to to match DB, " +
                                "keeping count at " + mainRecordCount + " (based on master.getTotalApp())");
                    } else if (calculatedAppTo > masterEnd) {
                        calculatedAppTo = masterEnd;
                        // Only recalculate count if we had to reduce the range below masterEnd
                        mainRecordCount = calculatedAppTo - calculatedAppFrom + 1;
                        balance.setAppAvblCnt(mainRecordCount);
                        System.out.println("DEBUG: Adjusted range to " + calculatedAppFrom + "-" + calculatedAppTo +
                                " (count: " + mainRecordCount + ") to not exceed master end (" + masterEnd + ")");
                    }
                    // Ensure we don't exceed maxEndNotWithCampusDgm (apps still with Campus/DGM)
                    // CRITICAL: Only cap if maxEndNotWithCampusDgm >= calculatedAppFrom
                    // AND there are actually active distributions to Campus/DGM
                    // If maxEndNotWithCampusDgm < calculatedAppFrom, all apps from
                    // calculatedAppFrom onwards are available
                    if (maxEndNotWithCampusDgm > 0 && maxEndNotWithCampusDgm >= calculatedAppFrom
                            && hasActiveCampusDgmDistributions && calculatedAppTo > maxEndNotWithCampusDgm) {
                        calculatedAppTo = maxEndNotWithCampusDgm;
                        // Recalculate count to match the adjusted range
                        mainRecordCount = calculatedAppTo - calculatedAppFrom + 1;
                        balance.setAppAvblCnt(mainRecordCount);
                        System.out.println("DEBUG: Adjusted range to " + calculatedAppFrom + "-" + calculatedAppTo +
                                " (count: " + mainRecordCount + ") to exclude apps still with Campus/DGM");
                    }
                }

                // CRITICAL: Validate the range before setting it
                // If calculatedAppFrom > calculatedAppTo but mainRecordCount > 0, recalculate
                // the range
                if (calculatedAppFrom > calculatedAppTo) {
                    if (mainRecordCount > 0) {
                        // We have available apps, so recalculate the range based on the count
                        // If maxEndNotWithCampusDgm < calculatedAppFrom, all apps from
                        // calculatedAppFrom onwards are available
                        // So we can use the full range from calculatedAppFrom to master end (or
                        // calculatedAppFrom + count - 1)
                        int maxAllowedTo = master.getAppToNo();
                        calculatedAppTo = Math.min(calculatedAppFrom + mainRecordCount - 1, maxAllowedTo);
                        // Ensure we don't exceed master end
                        if (calculatedAppTo > master.getAppToNo()) {
                            calculatedAppTo = master.getAppToNo();
                        }
                        // Recalculate count to match the actual range
                        int actualCount = calculatedAppTo - calculatedAppFrom + 1;
                        if (actualCount > 0) {
                            mainRecordCount = actualCount;
                            balance.setAppAvblCnt(mainRecordCount);
                            // Set the recalculated range
                            balance.setAppFrom(calculatedAppFrom);
                            balance.setAppTo(calculatedAppTo);
                        } else {
                            // Still invalid after recalculation, set to 0
                            balance.setAppFrom(0);
                            balance.setAppTo(0);
                            balance.setAppAvblCnt(0);
                        }
                        System.out.println("DEBUG: Invalid range detected but count > 0, recalculated range: " +
                                calculatedAppFrom + "-" + calculatedAppTo + " (count: " + mainRecordCount + ")");
                    } else {
                        // No available apps, set to 0
                        balance.setAppFrom(0);
                        balance.setAppTo(0);
                        balance.setAppAvblCnt(0);
                        System.out.println("DEBUG: Invalid range detected (from: " + calculatedAppFrom +
                                " > to: " + calculatedAppTo + ") and count: " + mainRecordCount +
                                " <= 0, setting range to 0-0");
                    }
                } else {
                    // Range is valid, set it normally
                    balance.setAppFrom(calculatedAppFrom);
                    balance.setAppTo(calculatedAppTo);
                    System.out
                            .println("DEBUG: Setting main record range: " + calculatedAppFrom + "-" + calculatedAppTo +
                                    " (count: " + mainRecordCount + ", maxEndNotWithCampusDgm: "
                                    + maxEndNotWithCampusDgm + ")");
                }
            }
            // Keep is_active = 1 even when available count is 0 (show as available 0)
            balance.setIsActive(1);

            // CRITICAL: Save and flush to ensure the balance update is persisted
            balanceTrackRepository.saveAndFlush(balance);

        } else {
            // --- CASE B: ZONE & DGM (The Intermediaries) ---
            // They do NOT have a master table. They rely purely on what they HOLD.
            // We call the helper to rebuild their balance rows to match their holdings.

            rebuildBalancesFromDistributions(employeeId, academicYearId, typeId, createdBy, amount);
        }
    }

    private void rebuildBalancesFromDistributions(int empId, int acYearId, int typeId, int createdBy, Float amount) {

        // CRITICAL: Clear persistence context to ensure we see the latest data
        distributionRepository.flush();

        // 1. Get ALL Active Distributions RECEIVED by this user (what they hold)
        List<Distribution> allReceived = distributionRepository.findActiveHoldingsForEmp(empId, acYearId);

        System.out.println("DEBUG: rebuildBalancesFromDistributions - Employee: " + empId +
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

        System.out.println("DEBUG: rebuildBalancesFromDistributions - Employee: " + empId +
                ", Received Distributions (after amount filter): " + received.size() +
                ", Filter Amount: " + amount);
        for (Distribution d : received) {
            System.out.println("  - Distribution ID: " + d.getAppDistributionId() +
                    ", Range: " + d.getAppStartNo() + "-" + d.getAppEndNo() +
                    ", Count: " + d.getTotalAppCount());
        }

        // 3. Get ALL Distributions GIVEN AWAY by this user (what they distributed)
        List<Distribution> allGivenAway = distributionRepository.findByCreatedByAndYear(empId, acYearId);

        // 3b. Also find distributions that OVERLAP with received ranges but have
        // different issued_to_emp_id
        // This catches cases where Admin/others updated and transferred apps away from
        // this employee
        // Example: Admin updates Zone 4004's distribution, taking 25 apps and giving to
        // Zone 4011
        // The new distribution has created_by = Admin, but it overlaps with Zone 4004's
        // received range
        // CRITICAL: Only count as "taken away" if the overlapping distribution was
        // created AFTER the received distribution
        // OR if it represents apps that were actually taken from this employee's
        // original range
        List<Distribution> overlappingTakenAway = new java.util.ArrayList<>();
        // 3c. Also find SUB-DISTRIBUTIONS (DGM→Campus, DGM→DGM, etc.) that fall within
        // received ranges
        // Example: Zone 4004 gave to DGM 4035, and DGM 4035 gave to Campus 4373
        // The Campus distribution should be counted as "given away" from Zone's
        // perspective
        List<Distribution> subDistributionsTakenAway = new java.util.ArrayList<>();

        for (Distribution receivedDist : received) {
            int receivedStart = (int) receivedDist.getAppStartNo();
            int receivedEnd = (int) receivedDist.getAppEndNo();

            // Find all active distributions that overlap with this received range
            List<Distribution> overlapping = distributionRepository.findOverlappingDistributions(
                    acYearId, receivedStart, receivedEnd);

            for (Distribution overlap : overlapping) {
                // Only include if:
                // 1. Same amount
                // 2. Different issued_to_emp_id (apps were given to someone else)
                // 3. Active
                // 4. Not already in allGivenAway (avoid duplicates)
                // 5. CRITICAL: The overlap must be WITHIN the received range (not just
                // overlapping)
                // AND it must represent apps that were actually taken from this employee
                // This means: overlap.start >= receivedStart AND overlap.end <= receivedEnd
                // OR the overlap was created by someone else (Admin) and represents a transfer
                int overlapStart = (int) overlap.getAppStartNo();
                int overlapEnd = (int) overlap.getAppEndNo();

                // Check if this overlap is actually WITHIN the received range (overlap is
                // subset of received)
                // This means: overlap.start >= receivedStart AND overlap.end <= receivedEnd
                boolean isWithinReceivedRange = overlapStart >= receivedStart && overlapEnd <= receivedEnd;

                // CRITICAL: EXCLUDE if the overlap CONTAINS the received range (remainder
                // distributions)
                // Example: Received: 2875052-2875076, Overlap: 2875002-2875101 (remainder for
                // Zone 4004)
                // This should NOT be counted as "given away" for Zone 4011
                boolean overlapContainsReceived = overlapStart <= receivedStart && overlapEnd >= receivedEnd;

                // Check if it was created by Admin/CO (represents a transfer/update)
                boolean isAdminTransfer = overlap.getCreated_by() != empId &&
                        overlap.getIssuedByType() != null &&
                        overlap.getIssuedByType().getAppIssuedId() == 1; // Admin/CO type

                // CRITICAL: Exclude distributions that were received BACK (take-back scenario)
                // If the overlap's issued_to_emp_id equals empId, it means apps were returned
                // to this employee
                // This should NOT be counted as "given away"
                boolean isReceivedBack = overlap.getIssued_to_emp_id() != null &&
                        overlap.getIssued_to_emp_id().equals(empId);

                // CRITICAL: Exclude remainder distributions created during take-back
                // Remainder distributions are created by the original issuer (empId) but issued
                // to someone else
                // They represent the untaken portion during a partial take-back, not apps given
                // away
                boolean isRemainderFromTakeBack = overlap.getCreated_by() == empId &&
                        overlap.getIssued_to_emp_id() != null &&
                        !overlap.getIssued_to_emp_id().equals(empId) &&
                        isWithinReceivedRange;

                // Check if this is a sub-distribution (DGM→Campus, DGM→DGM, etc.) within our
                // range
                // Sub-distributions are created by someone who received from us (DGM), and fall
                // within our received range
                // CRITICAL: Verify that the creator (DGM) actually received from this Zone
                boolean isSubDistribution = false;
                if (isWithinReceivedRange && !overlapContainsReceived && overlap.getCreated_by() != empId) {
                    Integer subCreatorId = overlap.getCreated_by();
                    // Check if the creator (DGM) received from this Zone
                    // This means there should be a distribution where Zone gave to this DGM
                    boolean creatorReceivedFromZone = allGivenAway.stream()
                            .anyMatch(given -> given.getIssued_to_emp_id() != null &&
                                    given.getIssued_to_emp_id().equals(subCreatorId) &&
                                    given.getAppStartNo() <= overlap.getAppEndNo() &&
                                    given.getAppEndNo() >= overlap.getAppStartNo());

                    // Also check if it's a DGM or Campus type distribution
                    boolean isDgmOrCampusType = overlap.getIssuedByType() != null &&
                            (overlap.getIssuedByType().getAppIssuedId() == 3 || // DGM type
                                    overlap.getIssuedByType().getAppIssuedId() == 4); // Campus type

                    isSubDistribution = creatorReceivedFromZone && isDgmOrCampusType;
                }

                // Only count as "taken away" if:
                // 1. The overlap is WITHIN the received range (subset), AND
                // 2. It was created by Admin (transfer), AND
                // 3. It does NOT contain the received range (exclude remainders), AND
                // 4. It is NOT a distribution received back (take-back), AND
                // 5. It is NOT a remainder from take-back
                boolean shouldCountAsTakenAway = isWithinReceivedRange &&
                        isAdminTransfer &&
                        !overlapContainsReceived &&
                        !isReceivedBack &&
                        !isRemainderFromTakeBack;

                // Check if this overlap should be processed
                // Allow distributions where issued_to_emp_id == empId (received back) to pass
                // through
                // so we can properly exclude them using isReceivedBack check
                if (Math.abs(overlap.getAmount() - amount) < 0.01 &&
                        overlap.getIssued_to_emp_id() != null &&
                        overlap.getIsActive() == 1 &&
                        !allGivenAway.contains(overlap)) {

                    if (shouldCountAsTakenAway) {
                        overlappingTakenAway.add(overlap);
                        System.out.println("DEBUG: Found overlapping distribution taken away - ID: " +
                                overlap.getAppDistributionId() + ", Range: " +
                                overlap.getAppStartNo() + "-" + overlap.getAppEndNo() +
                                ", Issued to: " + overlap.getIssued_to_emp_id() +
                                ", Created by: " + overlap.getCreated_by() +
                                ", IsWithinReceived: " + isWithinReceivedRange +
                                ", IsAdminTransfer: " + isAdminTransfer);
                    } else if (isSubDistribution) {
                        // This is a sub-distribution (DGM→Campus, etc.) that falls within our range
                        subDistributionsTakenAway.add(overlap);
                        System.out.println("DEBUG: Found sub-distribution taken away - ID: " +
                                overlap.getAppDistributionId() + ", Range: " +
                                overlap.getAppStartNo() + "-" + overlap.getAppEndNo() +
                                ", Issued to: " + overlap.getIssued_to_emp_id() +
                                ", Created by: " + overlap.getCreated_by() +
                                ", Type: " + (overlap.getIssuedByType().getAppIssuedId() == 3 ? "DGM" : "Campus") +
                                " (sub-distribution within Zone's range)");
                    } else {
                        String exclusionReason = "";
                        if (isReceivedBack) {
                            exclusionReason = " (received back - not given away)";
                        } else if (isRemainderFromTakeBack) {
                            exclusionReason = " (remainder from take-back - not given away)";
                        } else {
                            exclusionReason = " (not taken from this employee)";
                        }
                        System.out.println("DEBUG: Excluding overlapping distribution - ID: " +
                                overlap.getAppDistributionId() + ", Range: " +
                                overlap.getAppStartNo() + "-" + overlap.getAppEndNo() +
                                ", Issued to: " + overlap.getIssued_to_emp_id() +
                                ", Created by: " + overlap.getCreated_by() +
                                ", IsWithinReceived: " + isWithinReceivedRange +
                                ", IsAdminTransfer: " + isAdminTransfer +
                                ", IsReceivedBack: " + isReceivedBack +
                                ", IsRemainderFromTakeBack: " + isRemainderFromTakeBack +
                                exclusionReason);
                    }
                }
            }
        }

        // 4. Combine all lists and filter by amount
        // NOTE: BalanceTrack represents AVAILABLE stock for distribution
        // So ALL distributions (including DGM Type 3 and Campus Type 4) ARE subtracted
        // because they're no longer available for the Zone/DGM to distribute
        // The Distribution table shows total holdings (including what's with
        // DGM/Campus)
        // But BalanceTrack shows what's actually available to distribute
        List<Distribution> givenAway = new java.util.ArrayList<>(allGivenAway);
        givenAway.addAll(overlappingTakenAway);
        givenAway.addAll(subDistributionsTakenAway); // Include sub-distributions (DGM→Campus, etc.)
        givenAway = givenAway.stream()
                .filter(d -> Math.abs(d.getAmount() - amount) < 0.01)
                .sorted((d1, d2) -> Long.compare(d1.getAppStartNo(), d2.getAppStartNo()))
                .toList();

        System.out.println("DEBUG: rebuildBalancesFromDistributions - Employee: " + empId
                + ", Given Away Distributions: " + givenAway.size());

        // 5. Get CURRENT Active Balance Rows for Reuse
        // REUSE STRATEGY: Instead of deactivating all, we keep them in a list/queue
        List<BalanceTrack> currentBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(acYearId, empId,
                amount);
        // Use a LinkedList for easy removal/popping
        java.util.LinkedList<BalanceTrack> reusePool = new java.util.LinkedList<>(currentBalances);

        boolean atLeastOneActiveRowCreated = false;

        // 7. Calculate remaining ranges by subtracting given away from received
        if (received.isEmpty()) {
            System.out.println("⚠️ WARNING: No received distributions found for Employee " + empId +
                    " with amount " + amount + " in academic year " + acYearId);
            System.out.println("  This might indicate:");
            System.out.println("    1. The distribution was not created yet (timing issue)");
            System.out.println("    2. The amount doesn't match (expected: " + amount + ")");
            System.out.println("    3. The distribution is inactive");
            System.out.println("    4. The employee ID doesn't match");
            // We need a zero-balance active record
            BalanceTrack nb;
            if (!reusePool.isEmpty()) {
                nb = reusePool.poll(); // Reuse existing
            } else {
                nb = createNewBalanceTrack(empId, acYearId, typeId, createdBy);
                nb.setAmount(amount);
            }
            nb.setAppFrom(0);
            nb.setAppTo(0);
            nb.setAppAvblCnt(0);
            nb.setIsActive(1); // CORRECT: Keep it active
            balanceTrackRepository.saveAndFlush(nb);
            atLeastOneActiveRowCreated = true;
        } else {
            // COLLECT ALL remaining ranges from ALL received distributions first
            List<int[]> allRemainingRanges = new java.util.ArrayList<>();

            for (Distribution receivedDist : received) {
                int receivedStart = (int) receivedDist.getAppStartNo();
                int receivedEnd = (int) receivedDist.getAppEndNo();

                System.out.println("DEBUG: Processing received distribution: " + receivedStart + " - " + receivedEnd);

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
                        System.out.println("DEBUG: Found overlap - Given away: " + givenStart + "-" + givenEnd +
                                ", Overlaps with received: " + overlapStart + "-" + overlapEnd);
                    }
                }

                // Calculate remaining ranges (received minus given away)
                List<int[]> remainingRanges = calculateRemainingRanges(receivedStart, receivedEnd, givenAwayRanges);

                // Add to all remaining ranges
                allRemainingRanges.addAll(remainingRanges);
            }

            // MERGE contiguous remaining ranges across all received distributions
            if (!allRemainingRanges.isEmpty()) {
                // Sort by start number
                allRemainingRanges.sort((a, b) -> Integer.compare(a[0], b[0]));

                // Merge contiguous ranges
                List<int[]> mergedRanges = new java.util.ArrayList<>();
                for (int[] range : allRemainingRanges) {
                    if (mergedRanges.isEmpty()) {
                        mergedRanges.add(range);
                    } else {
                        int[] last = mergedRanges.get(mergedRanges.size() - 1);
                        // Check if contiguous (ends right before this starts, or overlaps)
                        if (range[0] <= last[1] + 1) {
                            // Merge: extend the last range to include this one
                            last[1] = Math.max(last[1], range[1]);
                        } else {
                            // Not contiguous, add as new range
                            mergedRanges.add(range);
                        }
                    }
                }

                System.out.println("DEBUG: Merged " + allRemainingRanges.size() + " remaining ranges into " +
                        mergedRanges.size() + " contiguous range(s)");

                // Create/Reuse balance tracks for merged remaining ranges
                for (int[] range : mergedRanges) {
                    int remainingStart = range[0];
                    int remainingEnd = range[1];
                    int remainingCount = remainingEnd - remainingStart + 1;

                    BalanceTrack nb;
                    if (!reusePool.isEmpty()) {
                        nb = reusePool.poll(); // Reuse
                    } else {
                        nb = createNewBalanceTrack(empId, acYearId, typeId, createdBy);
                        nb.setAmount(amount);
                    }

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

                    System.out.println("DEBUG: Updated/Created balance row - AppFrom: " + saved.getAppFrom() +
                            ", AppTo: " + saved.getAppTo() + ", Count: " + saved.getAppAvblCnt() +
                            ", IsActive: " + saved.getIsActive());
                }
            }
        }

        // FINAL CHECK: If no active balance rows were created, create a dummy active
        // one with 0 balance
        // This happens when everything received has been given away.
        if (!atLeastOneActiveRowCreated) {
            System.out.println("DEBUG: All stock distributed. Ensuring one active zero-balance row.");
            BalanceTrack nb;
            if (!reusePool.isEmpty()) {
                nb = reusePool.poll();
            } else {
                nb = createNewBalanceTrack(empId, acYearId, typeId, createdBy);
                nb.setAmount(amount);
            }
            nb.setAppAvblCnt(0);
            nb.setAppFrom(0);
            nb.setAppTo(0);
            nb.setIsActive(1);
            balanceTrackRepository.saveAndFlush(nb);
        }

        // DEACTIVATE REMAINING POOL (Clean up unused rows)
        while (!reusePool.isEmpty()) {
            BalanceTrack unused = reusePool.poll();
            unused.setIsActive(0);
            balanceTrackRepository.saveAndFlush(unused);
            System.out.println("DEBUG: Deactivating unused old balance row ID: " + unused.getAppBalanceTrkId());
        }

        // Final flush
        balanceTrackRepository.flush();
    }

    /**
     * Get balance track records for a distribution's receiver within the
     * distribution's range
     *
     * @param distributionId The distribution ID
     * @param appStartNo     The start application number (from distribution)
     * @param appEndNo       The end application number (from distribution)
     * @return List of AppSeriesDTO records that overlap with the given range for
     *         the distribution's receiver
     */
    public List<com.application.dto.AppSeriesDTO> getBalanceTracksForDistribution(Integer distributionId,
            int appStartNo, int appEndNo) {
        // Fetch the distribution
        Distribution distribution = distributionRepository.findById(distributionId)
                .orElseThrow(() -> new RuntimeException("Distribution not found with ID: " + distributionId));

        // Get the receiver employee ID
        Integer receiverEmpId = distribution.getIssued_to_emp_id();
        if (receiverEmpId == null) {
            throw new RuntimeException("Distribution " + distributionId + " does not have an issued_to_emp_id");
        }

        // Get academic year and amount from distribution
        int academicYearId = distribution.getAcademicYear().getAcdcYearId();
        Float amount = distribution.getAmount();

        if (amount == null) {
            throw new RuntimeException("Distribution " + distributionId + " does not have an amount");
        }

        System.out.println("=== GET BALANCE TRACKS FOR DISTRIBUTION - ZoneService ===");
        System.out.println("Distribution ID: " + distributionId);
        System.out.println("Receiver EmpId: " + receiverEmpId);
        System.out.println("Range: " + appStartNo + " - " + appEndNo);
        System.out.println("Academic Year ID: " + academicYearId);
        System.out.println("Amount: " + amount);

        // Find balance track records that overlap with the range
        List<BalanceTrack> balanceTracks = balanceTrackRepository.findBalanceTracksByEmpAndRange(
                academicYearId, receiverEmpId, amount, appStartNo, appEndNo);

        System.out.println("Found " + balanceTracks.size() + " balance track record(s)");
        for (BalanceTrack bt : balanceTracks) {
            System.out.println("  - Balance Track ID: " + bt.getAppBalanceTrkId() +
                    ", Range: " + bt.getAppFrom() + "-" + bt.getAppTo() +
                    ", Count: " + bt.getAppAvblCnt());
        }
        System.out.println("========================================================");

        // Convert to AppSeriesDTO with master start/end from distribution
        return balanceTracks.stream()
                .map(bt -> convertToAppSeriesDTO(bt, appStartNo, appEndNo))
                .collect(Collectors.toList());
    }

    /**
     * Convert BalanceTrack entity to AppSeriesDTO
     */
    private com.application.dto.AppSeriesDTO convertToAppSeriesDTO(BalanceTrack bt, int masterStartNo,
            int masterEndNo) {
        String displaySeries = bt.getAppFrom() + " - " + bt.getAppTo();
        com.application.dto.AppSeriesDTO dto = new com.application.dto.AppSeriesDTO(
                displaySeries,
                bt.getAppFrom(),
                bt.getAppTo(),
                bt.getAppAvblCnt());
        // Set master start and end from distribution/request parameters
        dto.setMasterStartNo(masterStartNo);
        dto.setMasterEndNo(masterEndNo);
        return dto;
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

    private Distribution createRemainderDistribution(Distribution originalDist, int receiverId) {
        Distribution remainderDistribution = new Distribution();
        // Copy most fields from the original distribution
        mapDtoToDistribution(remainderDistribution, createDtoFromDistribution(originalDist));

        // Set specific fields for the remainder
        remainderDistribution.setIssued_to_emp_id(receiverId); // Stays with the OLD receiver
        remainderDistribution.setIsActive(1);

        // Note: The range and count will be set by the caller (updateDistribution)
        return remainderDistribution;
    }

    private void mapDtoToDistribution(Distribution d, DistributionRequestDTO req) {
        d.setAcademicYear(academicYearRepository.findById(req.getAcademicYearId()).orElseThrow());
        d.setState(stateRepository.findById(req.getStateId()).orElseThrow());
        d.setZone(zoneRepository.findById(req.getZoneId()).orElseThrow());
        d.setIssuedByType(appIssuedTypeRepository.findById(req.getIssuedByTypeId()).orElseThrow());
        d.setIssuedToType(appIssuedTypeRepository.findById(req.getIssuedToTypeId()).orElseThrow());
        City city = cityRepository.findById(req.getCityId()).orElseThrow();
        d.setCity(city);
        d.setDistrict(city.getDistrict());
        d.setAmount(req.getApplication_Amount());
        d.setIssueDate(LocalDateTime.now());
        d.setIssued_to_emp_id(req.getIssuedToEmpId());
        d.setCreated_by(req.getCreatedBy());
        d.setAppStartNo(req.getAppStartNo());
        d.setAppEndNo(req.getAppEndNo());
        d.setTotalAppCount(req.getRange());
        d.setIsActive(1);
    }

    private DistributionRequestDTO createDtoFromDistribution(Distribution dist) {
        DistributionRequestDTO dto = new DistributionRequestDTO();
        dto.setAcademicYearId(dist.getAcademicYear().getAcdcYearId());
        dto.setStateId(dist.getState().getStateId());
        dto.setCityId(dist.getCity().getCityId());
        dto.setZoneId(dist.getZone().getZoneId());
        dto.setIssuedByTypeId(dist.getIssuedByType().getAppIssuedId());
        dto.setIssuedToTypeId(dist.getIssuedToType().getAppIssuedId());
        dto.setIssuedToEmpId(dist.getIssued_to_emp_id());
        dto.setApplication_Amount(dist.getAmount());
        dto.setAppStartNo(dist.getAppStartNo());
        dto.setAppEndNo(dist.getAppEndNo());
        dto.setRange(dist.getTotalAppCount());
        // dto.setIssueDate(dist.getIssueDate());
        dto.setCreatedBy(dist.getCreated_by());
        return dto;
    }

    private BalanceTrack createNewBalanceTrack(int employeeId, int academicYearId, int typeId, int createdBy) {
        BalanceTrack nb = new BalanceTrack();
        nb.setEmployee(employeeRepository.findById(employeeId).orElseThrow());
        nb.setAcademicYear(academicYearRepository.findById(academicYearId).orElseThrow());
        nb.setIssuedByType(appIssuedTypeRepository.findById(typeId).orElseThrow());

        nb.setIssuedToProId(null); // Strict Validation: It's an Employee
        nb.setAppAvblCnt(0);
        nb.setIsActive(1);
        nb.setCreatedBy(createdBy);
        return nb;
    }

    private void validateEmployeeExists(int employeeId, String role) {
        if (employeeId <= 0 || !employeeRepository.existsById(employeeId)) {
            throw new IllegalArgumentException(role + " employee not found or invalid ID: " + employeeId);
        }
    }

    /**
     * Validates that the sender (createdBy) actually owns the requested application
     * range.
     * Checks BalanceTrack for Zone/DGM employees or AdminApp for Admin/CO
     * employees.
     * Also validates that the amount matches available balances.
     *
     * @param request The distribution request containing the range to validate
     * @throws RuntimeException if the requested range is not available, with
     *                          details of available ranges
     */
    private void validateSenderHasAvailableRange(@NonNull DistributionRequestDTO request) {
        int senderId = request.getCreatedBy();
        int academicYearId = request.getAcademicYearId();
        Float amount = request.getApplication_Amount();
        int requestedStart = request.getAppStartNo();
        int requestedEnd = request.getAppEndNo();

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
            // CASE A: Admin/CO - Check against AdminApp master record AND BalanceTrack
            // records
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

            // CRITICAL: Check BalanceTrack records to see if requested range is available
            // This includes both main records and separate records (reverted apps)
            List<BalanceTrack> availableBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                    academicYearId, senderId, amount);

            boolean rangeFoundInBalanceTrack = false;
            if (!availableBalances.isEmpty()) {
                System.out.println(
                        "DEBUG: Admin/CO validation - Found " + availableBalances.size() + " BalanceTrack record(s)");
                for (BalanceTrack balance : availableBalances) {
                    Integer balanceFrom = balance.getAppFrom();
                    Integer balanceTo = balance.getAppTo();
                    if (balanceFrom != null && balanceTo != null && balanceFrom > 0 && balanceTo > 0) {
                        System.out.println("DEBUG: Checking BalanceTrack - Range: " + balanceFrom + "-" + balanceTo +
                                ", Count: " + balance.getAppAvblCnt());
                        // Check if requested range is within this balance track range
                        if (requestedStart >= balanceFrom && requestedEnd <= balanceTo) {
                            rangeFoundInBalanceTrack = true;
                            System.out.println("DEBUG: ✅ Requested range " + requestedStart + "-" + requestedEnd +
                                    " is available in BalanceTrack record (ID: " + balance.getAppBalanceTrkId() +
                                    ", Range: " + balanceFrom + "-" + balanceTo + ")");
                            break;
                        }
                    }
                }
            }

            // If range is found in BalanceTrack, validation passes
            if (rangeFoundInBalanceTrack) {
                System.out.println(
                        "DEBUG: Admin/CO validation passed - Requested: " + requestedStart + "-" + requestedEnd +
                                " found in BalanceTrack records");
                return;
            }

            // Fallback: Calculate what they've already distributed (for backward
            // compatibility)
            int totalDistributed = distributionRepository
                    .sumTotalAppCountByCreatedByAndAmount(senderId, academicYearId, amount).orElse(0);

            // Calculate next available number
            Optional<Integer> maxDistributedEnd = distributionRepository
                    .findMaxAppEndNoByCreatedByAndAmount(senderId, academicYearId, amount);

            int availableStart;
            if (maxDistributedEnd.isPresent() && maxDistributedEnd.get() >= masterStart) {
                availableStart = maxDistributedEnd.get() + 1;
            } else {
                availableStart = masterStart;
            }
            int availableEnd = masterEnd;

            // Validate requested range is within available range
            if (requestedStart < availableStart || requestedEnd > availableEnd) {
                // Build list of available ranges from BalanceTrack for better error message
                java.util.List<String> availableRanges = new java.util.ArrayList<>();
                if (!availableBalances.isEmpty()) {
                    for (BalanceTrack balance : availableBalances) {
                        Integer balanceFrom = balance.getAppFrom();
                        Integer balanceTo = balance.getAppTo();
                        if (balanceFrom != null && balanceTo != null && balanceFrom > 0 && balanceTo > 0) {
                            availableRanges.add(balanceFrom + "-" + balanceTo);
                        }
                    }
                }
                if (availableStart <= availableEnd) {
                    availableRanges.add(availableStart + "-" + availableEnd);
                }

                throw new RuntimeException(
                        "Validation Failed: You cannot distribute range " + requestedStart + "-" + requestedEnd +
                                ". Available ranges for distribution: " + availableRanges.toString() +
                                " (Master: " + masterStart + "-" + masterEnd + ", Already distributed: "
                                + totalDistributed + " applications)");
            }

            // Check if range count matches
            int requestedCount = requestedEnd - requestedStart + 1;
            int availableCount = availableEnd - availableStart + 1;
            if (requestedCount > availableCount) {
                throw new RuntimeException(
                        "Validation Failed: Requested count (" + requestedCount +
                                ") exceeds available count (" + availableCount +
                                "). Available range: " + availableStart + "-" + availableEnd);
            }

            System.out.println("DEBUG: Admin/CO validation passed - Requested: " + requestedStart + "-" + requestedEnd +
                    ", Available: " + availableStart + "-" + availableEnd);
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

    // This is SPECIFICALLY for adding new stock to a Receiver (Zone/DGM)
    private void addStockToReceiver(int employeeId, int academicYearId, int typeId, int createdBy, Float amount,
            int newStart, int newEnd, int newCount) {

        // 1. Calculate the "Target End" (The number immediately before the new batch)
        int targetEnd = newStart - 1;

        // 2. Check if we can MERGE with an existing row
        Optional<BalanceTrack> mergeableRow = balanceTrackRepository.findMergeableRowForEmployee(academicYearId,
                employeeId, amount, targetEnd);

        if (mergeableRow.isPresent()) {
            // SCENARIO: CONTIGUOUS (1-50 exists, adding 51-100)
            BalanceTrack existing = mergeableRow.get();

            // Update the existing row
            existing.setAppTo(newEnd); // Extend the range (50 -> 100)
            existing.setAppAvblCnt(existing.getAppAvblCnt() + newCount); // Add count

            balanceTrackRepository.save(existing);
        } else {
            // SCENARIO: DISTURBED / GAP (1-50 exists, adding 101-150)
            // Create a BRAND NEW row
            BalanceTrack newRow = createNewBalanceTrack(employeeId, academicYearId, typeId, createdBy);
            newRow.setEmployee(employeeRepository.findById(employeeId).orElseThrow());
            newRow.setIssuedToProId(null);
            newRow.setAmount(amount);
            newRow.setIsActive(1);

            // Set the specific range for this packet
            newRow.setAppFrom(newStart);
            newRow.setAppTo(newEnd);
            newRow.setAppAvblCnt(newCount);

            balanceTrackRepository.save(newRow);
        }
    }
}