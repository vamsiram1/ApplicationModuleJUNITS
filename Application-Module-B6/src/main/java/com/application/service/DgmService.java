// package com.application.service;

// import java.time.LocalDateTime;
// import java.util.ArrayList;
// import java.util.Collections;
// import java.util.List;
// import java.util.Optional;
// import java.util.stream.Collectors;

// import org.springframework.cache.annotation.Cacheable;
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;
// import com.application.dto.AppSeriesDTO;
// import com.application.dto.FormSubmissionDTO;
// import com.application.dto.GenericDropdownDTO;
// import com.application.dto.LocationAutoFillDTO;
// import com.application.entity.AdminApp;
// import com.application.entity.BalanceTrack;
// import com.application.entity.Campus;
// import com.application.entity.City;
// import com.application.entity.Dgm;
// import com.application.entity.Distribution;
// import com.application.entity.District;
// import com.application.entity.UserAdminView;
// import com.application.repository.AcademicYearRepository;
// import com.application.repository.AdminAppRepository;
// import com.application.repository.AppIssuedTypeRepository;
// import com.application.repository.BalanceTrackRepository;
// import com.application.repository.CampusRepository;
// import com.application.repository.CityRepository;
// import com.application.repository.DgmRepository;
// import com.application.repository.DistributionRepository;
// import com.application.repository.EmployeeRepository;
// import com.application.repository.UserAdminViewRepository;
// import com.application.repository.ZonalAccountantRepository;
// import com.application.repository.ZoneRepository;
// import com.application.repository.SCEmployeeRepository;
// import com.application.dto.EmployeeLocationDTO;
// import com.application.dto.DgmWithCampusesDTO;
// import com.application.entity.SCEmployeeEntity;
// import com.application.entity.State;
// import com.application.entity.Zone;

// import lombok.NonNull;
// import lombok.RequiredArgsConstructor;

// @Service
// @RequiredArgsConstructor
// public class DgmService {

//     private final AcademicYearRepository academicYearRepository;
//     private final CityRepository cityRepository;
//     private final ZoneRepository zoneRepository;
//     private final CampusRepository campusRepository;
//     private final AppIssuedTypeRepository appIssuedTypeRepository;
//     private final DistributionRepository distributionRepository;
//     private final EmployeeRepository employeeRepository;
//     private final BalanceTrackRepository balanceTrackRepository;
//     private final DgmRepository dgmRepository;
//     private final UserAdminViewRepository userAdminViewRepository;
//     private final ZonalAccountantRepository zonalAccountantRepository;
//     private final AdminAppRepository adminAppRepository;
//     private final SCEmployeeRepository scEmployeeRepository;

//     // --- Dropdown and Helper Methods with Caching ---
//     // @Cacheable("academicYears")
//     public List<GenericDropdownDTO> getAllAcademicYears() {
//         return academicYearRepository.findAll().stream()
//                 .map(year -> new GenericDropdownDTO(year.getAcdcYearId(), year.getAcademicYear()))
//                 .collect(Collectors.toList());
//     }

//     @Cacheable("cities")
//     public List<GenericDropdownDTO> getAllCities() {
//         final int ACTIVE_STATUS = 1;

//         return cityRepository.findByStatus(ACTIVE_STATUS).stream()
//                 .map(city -> new GenericDropdownDTO(city.getCityId(), city.getCityName())).collect(Collectors.toList());
//     }

//     // @Cacheable(cacheNames = "zonesByCity", key = "#cityId")
//     public List<GenericDropdownDTO> getZonesByCityId(int cityId) {
//         return zoneRepository.findByCityCityId(cityId).stream()
//                 .map(zone -> new GenericDropdownDTO(zone.getZoneId(), zone.getZoneName())).collect(Collectors.toList());
//     }

//     @Cacheable(cacheNames = "campusesByZone", key = "#zoneId")
//     public List<GenericDropdownDTO> getCampusesByZoneId(int zoneId) {
//         // Call the new repository method
//         return campusRepository.findActiveCampusesByZoneId(zoneId).stream()
//                 // .distinct() might be useful here to ensure unique campuses if a campus is
//                 // linked to multiple active zonal accountants in the same zone
//                 .distinct().map(campus -> new GenericDropdownDTO(campus.getCampusId(), campus.getCampusName()))
//                 .collect(Collectors.toList());
//     }

//     @Cacheable(cacheNames = "campusforzonalaccountant", key = "#empId")
//     public List<GenericDropdownDTO> getCampusesByEmployeeId(int empId) {
//         List<Integer> zoneIds = zonalAccountantRepository.findZoneIdByEmployeeId(empId);
//         if (zoneIds == null || zoneIds.isEmpty()) {
//             return Collections.emptyList();
//         }

//         return zoneIds.stream().flatMap(zoneId -> getCampusesByZoneId(zoneId).stream()).distinct()
//                 .collect(Collectors.toList());
//     }

//     public List<GenericDropdownDTO> getCampusesByEmployeeIdAndCategory(int empId, String category) {

//         List<Integer> zoneIds = zonalAccountantRepository.findZoneIdByEmployeeId(empId);

//         if (zoneIds == null || zoneIds.isEmpty()) {
//             return Collections.emptyList();
//         }

//         List<GenericDropdownDTO> allCampuses = zoneIds.stream()
//                 .flatMap(zoneId -> getCampusesByZoneId(zoneId).stream())
//                 .distinct()
//                 .collect(Collectors.toList());

//         // ============================
//         // 🔥 CATEGORY FILTERING LOGIC
//         // ============================
//         if (category == null || category.isEmpty()) {
//             return allCampuses; // no filter applied
//         }

//         String cat = category.trim().toLowerCase();

//         return allCampuses.stream()
//                 .filter(c -> {
//                     Campus campus = campusRepository.findById(c.getId()).orElse(null);
//                     if (campus == null || campus.getBusinessType() == null)
//                         return false;

//                     String type = campus.getBusinessType().getBusinessTypeName().toLowerCase();

//                     if (cat.equals("school")) {
//                         return type.contains("school");
//                     } else if (cat.equals("college")) {
//                         return type.contains("college");
//                     }
//                     return true;
//                 })
//                 .collect(Collectors.toList());
//     }

//     public List<GenericDropdownDTO> getActiveCampusesByEmpId(Integer empId) {
//         List<Dgm> dgms = dgmRepository.findByEmpId(empId);

//         // Map to GenericDropdownDTO — filtering only active campuses
//         return dgms.stream().filter(
//                 d -> d.getCampus() != null && d.getCampus().getIsActive() != null && d.getCampus().getIsActive() == 1)
//                 .map(d -> new GenericDropdownDTO(d.getCampus().getCampusId(), d.getCampus().getCampusName()))
//                 .collect(Collectors.toList());
//     }

//     public List<GenericDropdownDTO> getActiveCampusesByEmpIdAndCategory(Integer empId, String category) {

//         List<Dgm> dgms = dgmRepository.findByEmpId(empId);

//         // Step 1 → Get all active campuses for this DGM
//         List<GenericDropdownDTO> campusList = dgms.stream()
//                 .filter(d -> d.getCampus() != null &&
//                         d.getCampus().getIsActive() != null &&
//                         d.getCampus().getIsActive() == 1)
//                 .map(d -> new GenericDropdownDTO(
//                         d.getCampus().getCampusId(),
//                         d.getCampus().getCampusName()))
//                 .collect(Collectors.toList());

//         // Step 2 → If no category, return same as before
//         if (category == null || category.trim().isEmpty()) {
//             return campusList;
//         }

//         // Step 3 → Filter by category
//         String cat = category.trim().toLowerCase();

//         return campusList.stream()
//                 .filter(c -> matchBusinessType(c.getId(), cat)) // reused helper from earlier
//                 .collect(Collectors.toList());
//     }

//     public List<GenericDropdownDTO> getActiveCampusesByEmployeeId(int empId) {
//         List<Integer> zoneIds = zonalAccountantRepository.findZoneIdByEmployeeId(empId);
//         if (zoneIds == null || zoneIds.isEmpty()) {
//             return Collections.emptyList();
//         }

//         // Step 2: Get campus IDs for all zones
//         List<Integer> campusIds = dgmRepository.findCampusIdsByZoneIds(zoneIds);
//         if (campusIds == null || campusIds.isEmpty()) {
//             return Collections.emptyList();
//         }

//         // Step 3: Get only active campuses
//         return campusRepository.findActiveCampusesByIds(campusIds);
//     }

//     public List<GenericDropdownDTO> getActiveCampusesByEmployeeIdAndCategory(int empId, String category) {

//         // Step 1 → Find zones for this zonal accountant
//         List<Integer> zoneIds = zonalAccountantRepository.findZoneIdByEmployeeId(empId);
//         if (zoneIds == null || zoneIds.isEmpty()) {
//             return Collections.emptyList();
//         }

//         // Step 2 → Get campuses mapped under DGM for those zones
//         List<Integer> campusIds = dgmRepository.findCampusIdsByZoneIds(zoneIds);
//         if (campusIds == null || campusIds.isEmpty()) {
//             return Collections.emptyList();
//         }

//         // Step 3 → Get only active campuses (already returns GenericDropdownDTO)
//         List<GenericDropdownDTO> campuses = campusRepository.findActiveCampusesByIds(campusIds);

//         // Step 4 → If category not provided → return as is
//         if (category == null || category.trim().isEmpty()) {
//             return campuses;
//         }

//         // Step 5 → Filter by business type (school/college)
//         String cat = category.trim().toLowerCase();

//         return campuses.stream()
//                 .filter(c -> matchBusinessType(c.getId(), cat))
//                 .collect(Collectors.toList());
//     }

//     public List<GenericDropdownDTO> getDgmCampusesByZoneAndCategory(Integer zoneId, String category) {
//         Integer valid = zonalAccountantRepository.validateZone(zoneId);
//         if (valid == null || valid == 0) {
//             return Collections.emptyList();
//         }
//         List<Campus> campuses = dgmRepository.findCampusesByZone(zoneId);
//         if (campuses == null || campuses.isEmpty()) {
//             return Collections.emptyList();
//         }
//         List<Campus> filtered = campuses.stream()
//                 .filter(c -> filterByCategory(c, category))
//                 .collect(Collectors.toList());
//         return filtered.stream()
//                 .map(c -> new GenericDropdownDTO(c.getCampusId(), c.getCampusName()))
//                 .collect(Collectors.toList());
//     }

//     private boolean filterByCategory(Campus campus, String category) {

//         if (category == null || category.isBlank()) {
//             return true;
//         }

//         if (campus.getBusinessType() == null) {
//             return false;
//         }

//         String type = campus.getBusinessType().getBusinessTypeName().toLowerCase();

//         switch (category.toLowerCase()) {
//             case "school":
//                 return type.contains("school");
//             case "college":
//                 return type.contains("college");
//             default:
//                 return true;
//         }
//     }

//     private boolean matchBusinessType(Integer campusId, String category) {

//         Campus campus = campusRepository.findById(campusId).orElse(null);
//         if (campus == null || campus.getBusinessType() == null) {
//             return false;
//         }

//         String businessName = campus.getBusinessType().getBusinessTypeName().toLowerCase();

//         switch (category) {
//             case "school":
//                 return businessName.contains("school");
//             case "college":
//                 return businessName.contains("college");
//             default:
//                 return true; // Others → no filter
//         }
//     }

//     // @Cacheable("issuedToTypes")
//     public List<GenericDropdownDTO> getAllIssuedToTypes() {
//         return appIssuedTypeRepository.findAll().stream()
//                 .map(type -> new GenericDropdownDTO(type.getAppIssuedId(), type.getTypeName()))
//                 .collect(Collectors.toList());
//     }

//     @Cacheable(value = "mobileNumberByEmpId", key = "#empId")
//     public String getMobileNumberByEmpId(int empId) {
//         return employeeRepository.findMobileNoByEmpId(empId);
//     }

//     @Cacheable(cacheNames = "getDgmforCampus", key = "#campusId")
//     public List<GenericDropdownDTO> getDgmEmployeesForCampus(int campusId) {
//         // Find distinct DGM employees for that Campus, checking isActive = 1
//         // Filter by campusId directly with d.isActive = 1 and e.isActive = 1
//         return dgmRepository.findDistinctActiveEmployeesByCampusId(campusId);
//     }

//     public List<Double> getApplicationFees(int empId, int academicYearId) { // UPDATED SIGNATURE

//         // 1. Check AdminApp table first (UPDATED CALL)
//         List<Double> adminFees = adminAppRepository.findAmountsByEmpIdAndAcademicYear(empId, academicYearId);

//         // 2. If AdminApp has data, convert to Double and return
//         if (adminFees != null && !adminFees.isEmpty()) {
//             return adminFees.stream()
//                     .map(Double::valueOf)
//                     .collect(Collectors.toList());
//         }

//         // 3. If AdminApp is empty, check BalanceTrack table (UPDATED CALL)
//         List<Float> balanceFees = balanceTrackRepository.findAmountsByEmpIdAndAcademicYear(empId, academicYearId);

//         if (balanceFees != null && !balanceFees.isEmpty()) {
//             return balanceFees.stream()
//                     .map(Double::valueOf)
//                     .collect(Collectors.toList());
//         }

//         // 4. If both are empty, return an empty list
//         return Collections.emptyList();
//     }

//     public LocationAutoFillDTO getAutoPopulateData(int empId, String category) {

//         // 1️⃣ Only apply logic when category = "school"
//         if (!"school".equalsIgnoreCase(category)) {
//             return null;
//         }

//         // 2️⃣ Get active DGM record for employee
//         Dgm dgm = dgmRepository
//                 .findActiveDgm(empId, 1)
//                 .orElse(null);

//         if (dgm == null) {
//             return null;
//         }

//         // 3️⃣ DISTRICT (direct from Dgm table)
//         District district = dgm.getDistrict();

//         Integer districtId = district != null ? district.getDistrictId() : null;
//         String districtName = district != null ? district.getDistrictName() : null;

//         // 4️⃣ CITY (via Campus)
//         Campus campus = dgm.getCampus();
//         City city = (campus != null) ? campus.getCity() : null;

//         Integer cityId = city != null ? city.getCityId() : null;
//         String cityName = city != null ? city.getCityName() : null;

//         // 5️⃣ Return final DTO
//         return new LocationAutoFillDTO(cityId, cityName, districtId, districtName);
//     }

//     /**
//      * Get employee location details based on employee ID and campus category
//      * Checks if employee's cmps_category matches the provided category
//      * If match, returns campus, city, state, zone, and district information
//      */
//     public EmployeeLocationDTO getEmployeeLocationByCategory(int employeeId, String cmpsCategory) {
//         // 1. Get employee from view
//         List<SCEmployeeEntity> employees = scEmployeeRepository.findByEmpId(employeeId);
//         if (employees == null || employees.isEmpty()) {
//             return null;
//         }

//         SCEmployeeEntity employee = employees.get(0);

//         // 2. Check if cmps_category matches (case-insensitive)
//         String employeeCategory = employee.getCmpsCategory();
//         if (employeeCategory == null || !employeeCategory.equalsIgnoreCase(cmpsCategory)) {
//             return null; // Category doesn't match
//         }

//         // 3. Get campus ID and name from employee view
//         int campusId = employee.getEmpCampusId();
//         String campusName = employee.getCampusName();

//         if (campusId <= 0) {
//             return null; // Invalid campus ID
//         }

//         // 4. Get campus from database
//         Optional<Campus> campusOptional = campusRepository.findById(campusId);
//         if (campusOptional.isEmpty()) {
//             return null;
//         }

//         Campus campus = campusOptional.get();

//         // 5. Get city, state, zone from campus
//         City city = campus.getCity();
//         State state = campus.getState();
//         Zone zone = campus.getZone();

//         Integer cityId = city != null ? city.getCityId() : null;
//         String cityName = city != null ? city.getCityName() : null;

//         Integer stateId = state != null ? state.getStateId() : null;
//         String stateName = state != null ? state.getStateName() : null;

//         Integer zoneId = zone != null ? zone.getZoneId() : null;
//         String zoneName = zone != null ? zone.getZoneName() : null;

//         // 6. Get district from city
//         District district = city != null ? city.getDistrict() : null;
//         Integer districtId = district != null ? district.getDistrictId() : null;
//         String districtName = district != null ? district.getDistrictName() : null;

//         // 7. Return DTO with all information
//         return new EmployeeLocationDTO(
//                 campusId,
//                 campusName,
//                 cityId,
//                 cityName,
//                 stateId,
//                 stateName,
//                 zoneId,
//                 zoneName,
//                 districtId,
//                 districtName);
//     }

//     /**
//      * Get DGM names and their associated campuses based on employee ID
//      * Returns a list of DGM records with their campuses for the given employee
//      */
//     public List<DgmWithCampusesDTO> getDgmWithCampusesByEmployeeId(Integer employeeId) {
//         // 1. Check if the employee is a Zonal Accountant (Has mapped zones)
//         List<Integer> zoneIds = zonalAccountantRepository.findZoneIdByEmployeeId(employeeId);

//         List<Dgm> dgmRecords;

//         if (zoneIds != null && !zoneIds.isEmpty()) {
//             // CASE A: Zonal Accountant - Fetch all Active DGMs in those Zones
//             dgmRecords = dgmRepository.findActiveDgmByZoneIds(zoneIds);
//         } else {
//             // CASE B: DGM (or other) - Fetch DGM records for this employee specifically
//             dgmRecords = dgmRepository.findDgmWithCampusesByEmployeeId(employeeId);
//         }

//         if (dgmRecords == null || dgmRecords.isEmpty()) {
//             return new ArrayList<>();
//         }

//         // Group by DGM employee (since one employee can have multiple DGM records for
//         // different campuses)
//         // We'll create a map to group campuses by DGM employee
//         java.util.Map<Integer, DgmWithCampusesDTO> dgmMap = new java.util.HashMap<>();

//         for (Dgm dgm : dgmRecords) {
//             if (dgm.getEmployee() == null)
//                 continue;

//             Integer empId = dgm.getEmployee().getEmp_id();
//             String dgmName = dgm.getEmployee().getFirst_name() + " " + dgm.getEmployee().getLast_name();

//             // Get or create DGM entry
//             DgmWithCampusesDTO dto = dgmMap.get(empId);
//             if (dto == null) {
//                 dto = new DgmWithCampusesDTO();
//                 dto.setId(empId);
//                 dto.setName(dgmName);
//                 dto.setCmpsId(new ArrayList<>());
//                 dgmMap.put(empId, dto);
//             }

//             // Add campus ID to the list (avoid duplicates)
//             if (dgm.getCampus() != null) {
//                 Integer campusId = dgm.getCampus().getCampusId();

//                 // Check if campus ID already exists in the list
//                 if (!dto.getCmpsId().contains(campusId)) {
//                     dto.getCmpsId().add(campusId);
//                 }
//             }
//         }

//         return new ArrayList<>(dgmMap.values());
//     }

//     // public Optional<AppFromDTO> getAppFromByEmployeeAndYear(int employeeId, int
//     // academicYearId) {
//     // return balanceTrackRepository.getAppFromByEmployeeAndAcademicYear(employeeId,
//     // academicYearId);
//     //
//     // // OR if using the @Query method:
//     // // return
//     // balanceTrackRepository.getAppFromByEmployeeAndAcademicYear(employeeId,
//     // // academicYearId);
//     // }
//     //
//     //// @Cacheable(cacheNames = "getAppRange", key = "{#academicYearId,
//     // #employeeId}")
//     // public AppRangeDTO getAppRange(int empId, int academicYearId) {
//     // // Fetch distribution data
//     // AppDistributionDTO distDTO = distributionRepository
//     // .findActiveAppRangeByEmployeeAndAcademicYear(empId,
//     // academicYearId).orElse(null);
//     //
//     // // Fetch balance track data (now returns AppFromDTO with the ID)
//     // AppFromDTO fromDTO =
//     // balanceTrackRepository.getAppFromByEmployeeAndAcademicYear(empId,
//     // academicYearId)
//     // .orElse(null);
//     //
//     // if (distDTO == null && fromDTO == null) {
//     // return null;
//     // }
//     //
//     // // Merge results into a single DTO
//     // Integer appStartNo = distDTO != null ? distDTO.getAppStartNo() : null;
//     // Integer appEndNo = distDTO != null ? distDTO.getAppEndNo() : null;
//     //
//     // // Extract fields from the updated AppFromDTO
//     // Integer appFrom = fromDTO != null ? fromDTO.getAppFrom() : null;
//     // Integer appBalanceTrkId = fromDTO != null ? fromDTO.getAppBalanceTrkId() :
//     // null; // Extracted new ID
//     //
//     // // Use the updated AppRangeDTO constructor
//     // return new AppRangeDTO(appStartNo, appEndNo, appFrom, appBalanceTrkId);
//     // }
//     //
//     // public AppRangeDTO getAppRange(int empId, int academicYearId, Integer cityId)
//     // { // Updated signature
//     // // Fetch distribution data
//     // AppDistributionDTO distDTO = distributionRepository
//     // .findActiveAppRangeByEmployeeAndAcademicYear(empId, academicYearId, cityId)
//     // // Pass cityId
//     // .orElse(null);
//     //
//     // // Fetch balance track data (now returns AppFromDTO with the ID)
//     // AppFromDTO fromDTO =
//     // balanceTrackRepository.getAppFromByEmployeeAndAcademicYear(empId,
//     // academicYearId)
//     // .orElse(null);
//     //
//     // if (distDTO == null && fromDTO == null) {
//     // return null;
//     // }
//     //
//     // // Merge results into a single DTO
//     // Integer appStartNo = distDTO != null ? distDTO.getAppStartNo() : null;
//     // Integer appEndNo = distDTO != null ? distDTO.getAppEndNo() : null;
//     //
//     // // Extract fields from the updated AppFromDTO
//     // Integer appFrom = fromDTO != null ? fromDTO.getAppFrom() : null;
//     // Integer appBalanceTrkId = fromDTO != null ? fromDTO.getAppBalanceTrkId() :
//     // null; // Extracted new ID
//     //
//     // // Use the updated AppRangeDTO constructor
//     // return new AppRangeDTO(appStartNo, appEndNo, appFrom, appBalanceTrkId);
//     // }

//     // ... inside DgmService class ...

//     // Updated Method to use Double - First check BalanceTrack, then AdminApp (for
//     // employees only)
//     public List<AppSeriesDTO> getActiveSeriesForReceiver(int receiverId, int academicYearId, Double amount,
//             boolean isPro) {

//         // 1. FIRST: Try to fetch Series List from BalanceTrack with academicYearId
//         // filter
//         List<AppSeriesDTO> seriesList;
//         if (isPro) {
//             // For PRO: Only check BalanceTrack (AdminApp doesn't have PRO data)
//             seriesList = balanceTrackRepository.findSeriesByProIdYearAndAmount(receiverId, academicYearId, amount);

//             // If BalanceTrack has data, enrich with master info and return
//             if (seriesList != null && !seriesList.isEmpty()) {
//                 // Fetch Master Info from AdminApp
//                 List<AdminApp> masterRecords = adminAppRepository.findMasterRecordByYearAndAmount(
//                         academicYearId, amount);

//                 // Enrich DTOs with master info
//                 if (!masterRecords.isEmpty()) {
//                     AdminApp master = masterRecords.get(0);
//                     int mStart = master.getAppFromNo();
//                     int mEnd = master.getAppToNo();

//                     for (AppSeriesDTO dto : seriesList) {
//                         dto.setMasterStartNo(mStart);
//                         dto.setMasterEndNo(mEnd);
//                     }
//                 }
//             }
//             // Return BalanceTrack data or empty list for PRO
//             return seriesList != null ? seriesList : new ArrayList<>();

//         } else {
//             // For Employee: Check BalanceTrack first, then fallback to AdminApp
//             seriesList = balanceTrackRepository.findSeriesByEmpIdYearAndAmount(receiverId, academicYearId, amount);

//             // 2. If BalanceTrack has data, enrich with master info and return
//             if (seriesList != null && !seriesList.isEmpty()) {
//                 Integer mStart = null;
//                 Integer mEnd = null;

//                 // STEP 1: Check AdminApp first (only for Admins/CO)
//                 List<AdminApp> masterRecords = adminAppRepository.findMasterRecordByYearAndAmountAndEmployee(
//                         receiverId, academicYearId, amount);

//                 if (!masterRecords.isEmpty()) {
//                     // Admin/CO: Get master from AdminApp table
//                     AdminApp master = masterRecords.get(0);
//                     mStart = master.getAppFromNo();
//                     mEnd = master.getAppToNo();

//                     if (mStart == null || mEnd == null) {
//                         System.out.println("WARNING: AdminApp master record found for empId=" + receiverId +
//                                 ", yearId=" + academicYearId + ", amount=" + amount +
//                                 " but appFromNo or appToNo is null. appFromNo=" + mStart + ", appToNo=" + mEnd);
//                         mStart = null;
//                         mEnd = null;
//                     } else {
//                         System.out.println("INFO: Admin/CO employee - Master range from AdminApp: " +
//                                 mStart + " to " + mEnd + " (receiverId=" + receiverId + ")");
//                     }
//                 }

//                 // STEP 2: If AdminApp not found, get from Distribution table (for Zone/DGM
//                 // level)
//                 // Zone/DGM employees don't have AdminApp records, so match each series to its
//                 // distribution
//                 if (mStart == null || mEnd == null) {
//                     // Get ALL distributions (including inactive) to find original distribution
//                     // before split
//                     // Original distributions are marked inactive when split, but we need them for
//                     // master range
//                     List<Distribution> receivedDistributions = distributionRepository
//                             .findAllByIssuedToEmpIdAndAmountIncludingInactive(
//                                     receiverId, academicYearId, amount);

//                     if (!receivedDistributions.isEmpty()) {
//                         // For each series, find the ORIGINAL distribution that contains this series
//                         // range
//                         // (Not the remainder - the original distribution before it was split)
//                         for (AppSeriesDTO dto : seriesList) {
//                             // Find ALL distributions that contain this series range
//                             List<Distribution> containingDists = new ArrayList<>();
//                             for (Distribution dist : receivedDistributions) {
//                                 // Check if the series range falls within this distribution
//                                 // Series: dto.startNo to dto.endNo
//                                 // Distribution: dist.appStartNo to dist.appEndNo
//                                 if (dto.getStartNo() >= dist.getAppStartNo() && dto.getEndNo() <= dist.getAppEndNo()
//                                         && dist.getIsActive() == 1) {
//                                     containingDists.add(dist);
//                                     System.out.println("DEBUG: Series " + dto.getStartNo() + "-" + dto.getEndNo() +
//                                             " is contained in Distribution " + dist.getAppStartNo() + "-"
//                                             + dist.getAppEndNo() +
//                                             " (distId=" + dist.getAppDistributionId() + ", isActive="
//                                             + dist.getIsActive() +
//                                             ", range=" + (dist.getAppEndNo() - dist.getAppStartNo()) + ")");
//                                 }
//                             }

//                             System.out.println(
//                                     "DEBUG: Found " + containingDists.size() + " distributions containing series " +
//                                             dto.getStartNo() + "-" + dto.getEndNo());

//                             Distribution matchingDist = null;
//                             if (!containingDists.isEmpty()) {
//                                 // Among all distributions that contain this series, pick the ORIGINAL one
//                                 // Strategy: Find the one with the WIDEST range (largest end - start)
//                                 // Original distributions have wider ranges, remainders are smaller
//                                 // If ranges are equal, pick the one with LOWEST ID (earliest created)
//                                 matchingDist = containingDists.stream()
//                                         .max((d1, d2) -> {
//                                             // First compare by range width (end - start)
//                                             int range1 = d1.getAppEndNo() - d1.getAppStartNo();
//                                             int range2 = d2.getAppEndNo() - d2.getAppStartNo();
//                                             int rangeCompare = Integer.compare(range1, range2);
//                                             if (rangeCompare != 0) {
//                                                 return rangeCompare; // Wider range wins
//                                             }
//                                             // If ranges are equal, pick lower ID (earliest)
//                                             int id1 = d1.getAppDistributionId() != null ? d1.getAppDistributionId()
//                                                     : Integer.MAX_VALUE;
//                                             int id2 = d2.getAppDistributionId() != null ? d2.getAppDistributionId()
//                                                     : Integer.MAX_VALUE;
//                                             return Integer.compare(id2, id1); // Lower ID wins (reverse compare)
//                                         })
//                                         .orElse(null);
//                             }

//                             if (matchingDist != null) {
//                                 // Use the ORIGINAL distribution's range as master range for this series
//                                 dto.setMasterStartNo(matchingDist.getAppStartNo());
//                                 dto.setMasterEndNo(matchingDist.getAppEndNo());
//                                 System.out.println("INFO: Series " + dto.getStartNo() + "-" + dto.getEndNo() +
//                                         " matched to ORIGINAL Distribution " + matchingDist.getAppStartNo() + "-"
//                                         + matchingDist.getAppEndNo() +
//                                         " (distId=" + matchingDist.getAppDistributionId() + ")");
//                             } else {
//                                 // If no match found, use the first distribution as fallback
//                                 Distribution firstDist = receivedDistributions.get(0);
//                                 dto.setMasterStartNo(firstDist.getAppStartNo());
//                                 dto.setMasterEndNo(firstDist.getAppEndNo());
//                                 System.out.println("WARNING: No matching distribution found for series "
//                                         + dto.getStartNo() + "-" + dto.getEndNo() +
//                                         ", using first distribution as fallback: " + firstDist.getAppStartNo() + "-"
//                                         + firstDist.getAppEndNo());
//                             }
//                         }
//                     } else {
//                         System.out.println("WARNING: No distributions found for receiverId=" + receiverId +
//                                 ", academicYearId=" + academicYearId + ", amount=" + amount);
//                     }
//                 } else {
//                     // Admin/CO: Use same master range for all series
//                     for (AppSeriesDTO dto : seriesList) {
//                         dto.setMasterStartNo(mStart);
//                         dto.setMasterEndNo(mEnd);
//                     }
//                 }

//                 return seriesList;
//             }

//             // 3. If BalanceTrack is empty, fetch from AdminApp table (for employee)
//             List<AdminApp> adminAppRecords = adminAppRepository.findAllByEmpAndYearAndAmount(
//                     receiverId, academicYearId, amount);

//             // 4. Convert AdminApp records to AppSeriesDTO format
//             List<AppSeriesDTO> adminAppSeriesList = new ArrayList<>();
//             if (adminAppRecords != null && !adminAppRecords.isEmpty()) {
//                 for (AdminApp adminApp : adminAppRecords) {
//                     if (adminApp.getAppFromNo() != null && adminApp.getAppToNo() != null) {
//                         String displaySeries = adminApp.getAppFromNo() + " - " + adminApp.getAppToNo();
//                         int availableCount = adminApp.getTotalApp() != null ? adminApp.getTotalApp() : 0;

//                         AppSeriesDTO dto = new AppSeriesDTO(
//                                 displaySeries,
//                                 adminApp.getAppFromNo(),
//                                 adminApp.getAppToNo(),
//                                 availableCount);

//                         // Set master info (same as start/end for AdminApp)
//                         dto.setMasterStartNo(adminApp.getAppFromNo());
//                         dto.setMasterEndNo(adminApp.getAppToNo());

//                         adminAppSeriesList.add(dto);
//                     }
//                 }
//             }

//             return adminAppSeriesList;
//         }
//     }

//     public Integer getDistributionIdBySeries(int receiverId, int start, int end, Double amount, boolean isPro) {
//         if (isPro) {
//             return distributionRepository.findIdByProAndRange(receiverId, start, end, amount)
//                     .orElseThrow(() -> new RuntimeException("No Active Distribution found for this PRO range."));
//         } else {
//             return distributionRepository.findIdByEmpAndRange(receiverId, start, end, amount)
//                     .orElseThrow(() -> new RuntimeException("No Active Distribution found for this Employee range."));
//         }
//     }

//     // Generic helper to find the highest priority Role ID for ANY employee (Issuer
//     // or Receiver)
//     private int getRoleTypeIdByEmpId(int empId) {
//         List<UserAdminView> userRoles = userAdminViewRepository.findRolesByEmpId(empId);

//         if (userRoles.isEmpty()) {
//             // If the receiver has no role, they might be a basic employee.
//             // You might want a default ID (e.g., 4) or throw an error.
//             // For DGM Service, we expect them to be DGM (3).
//             throw new RuntimeException("No valid roles found for Employee ID: " + empId);
//         }

//         int highestPriorityTypeId = Integer.MAX_VALUE;
//         for (UserAdminView userView : userRoles) {
//             String roleName = userView.getRole_name().trim().toUpperCase();
//             int currentTypeId = switch (roleName) {
//                 case "ADMIN" -> 1;
//                 case "ZONAL ACCOUNTANT" -> 2;
//                 case "DGM" -> 3;
//                 // Add "PRO" or "AGENT" -> 4 if needed
//                 default -> -1;
//             };
//             if (currentTypeId != -1 && currentTypeId < highestPriorityTypeId) {
//                 highestPriorityTypeId = currentTypeId;
//             }
//         }

//         if (highestPriorityTypeId == Integer.MAX_VALUE) {
//             // Fallback or Error. If DGM service, maybe default to 3?
//             return 3; // Defaulting to DGM if role logic is strict
//         }
//         return highestPriorityTypeId;
//     }

//     private int getIssuedTypeByUserId(int userId) {
//         List<UserAdminView> userRoles = userAdminViewRepository.findRolesByEmpId(userId);
//         if (userRoles.isEmpty())
//             throw new RuntimeException("No roles found for ID: " + userId);

//         int highestPriorityTypeId = Integer.MAX_VALUE;
//         for (UserAdminView userView : userRoles) {
//             String roleName = userView.getRole_name().trim().toUpperCase();
//             int currentTypeId = switch (roleName) {
//                 case "ADMIN" -> 1;
//                 case "ZONAL ACCOUNTANT" -> 2;
//                 case "DGM" -> 3;
//                 default -> -1;
//             };
//             if (currentTypeId != -1 && currentTypeId < highestPriorityTypeId) {
//                 highestPriorityTypeId = currentTypeId;
//             }
//         }
//         return highestPriorityTypeId;
//     }

//     @Transactional
//     public synchronized void submitForm(@NonNull FormSubmissionDTO formDto) {
//         int issuerUserId = formDto.getUserId();
//         int receiverEmpId = formDto.getDgmEmployeeId();

//         // NEW VALIDATION: Check if sender actually owns the requested application range
//         // and amount
//         validateSenderHasAvailableRange(formDto);

//         // Validate Receiver is Active
//         com.application.entity.Employee receiverEmp = employeeRepository.findById(receiverEmpId)
//                 .orElseThrow(() -> new RuntimeException("Receiver Employee not found"));

//         if (receiverEmp.getIsActive() != 1) {
//             throw new RuntimeException("Transaction Failed: The selected Receiver is Inactive.");
//         }

//         // 1. AUTO-DETECT TYPES (Backend Logic)
//         int issuedById = getRoleTypeIdByEmpId(issuerUserId); // Who is sending?
//         int issuedToId = getRoleTypeIdByEmpId(receiverEmpId); // Who is receiving?

//         // 2. Check Overlaps
//         int startNo = Integer.parseInt(formDto.getApplicationNoFrom());
//         int endNo = Integer.parseInt(formDto.getApplicationNoTo());

//         // --- DUPLICATE CHECK START ---
//         // Prevents double submission for EXACT range
//         // List<Distribution> existing =
//         // distributionRepository.findOverlappingDistributions(
//         // formDto.getAcademicYearId(), startNo, endNo);
//         // If overlapping dists exist, we normally allow logic to handle splits.
//         // BUT strict duplicate check:
//         // logic handled by 'validateSenderHasAvailableRange' if synchronized.
//         // If we are synchronized, the first thread will move the apps. The second will
//         // fail validation.
//         // We will rely on synchronization + validation.

//         List<Distribution> overlappingDists = distributionRepository.findOverlappingDistributions(
//                 formDto.getAcademicYearId(), startNo, endNo);

//         if (!overlappingDists.isEmpty()) {
//             handleOverlappingDistributions(overlappingDists, formDto);
//         }

//         // 3. Create & Map (Pass BOTH types now)
//         Distribution distribution = new Distribution();
//         mapDtoToDistribution(distribution, formDto, issuedById, issuedToId);

//         distribution.setIssued_to_emp_id(receiverEmpId);
//         distribution.setIssued_to_pro_id(null);

//         // 4. Save & Flush
//         System.out.println("=== DISTRIBUTION SAVE (NEW) ===");
//         System.out.println("Operation: CREATE NEW DISTRIBUTION");
//         System.out.println("Range: " + distribution.getAppStartNo() + " - " + distribution.getAppEndNo());
//         System.out.println("Receiver EmpId: " + distribution.getIssued_to_emp_id());
//         System.out.println("Receiver ProId: " + distribution.getIssued_to_pro_id());
//         System.out.println("Amount: " + distribution.getAmount());
//         System.out.println("Created By: " + distribution.getCreated_by());
//         System.out.println("Academic Year: " + distribution.getAcademicYear().getAcdcYearId());
//         Distribution savedDist = distributionRepository.saveAndFlush(distribution);
//         System.out.println("Saved Distribution ID: " + savedDist.getAppDistributionId());
//         System.out.println("=================================");

//         // CRITICAL: Flush any pending remainders created in
//         // handleOverlappingDistributions
//         // This ensures they are visible when rebuilding the sender's balance
//         distributionRepository.flush();

//         // 5. Recalculate Balances
//         int stateId = savedDist.getState().getStateId();
//         Float amount = formDto.getApplication_Amount();

//         // A. Update Issuer (Sender) - CRITICAL: Always recalculate sender's balance
//         System.out.println("DEBUG DGM: Recalculating sender balance for issuer: " + issuerUserId);
//         recalculateBalanceForEmployee(issuerUserId, formDto.getAcademicYearId(), stateId, issuedById, issuerUserId,
//                 amount);

//         // CRITICAL: Flush balance updates to ensure they're persisted
//         balanceTrackRepository.flush();

//         // B. Update Receiver (Pass the calculated issuedToId)
//         addStockToReceiver(savedDist, formDto.getAcademicYearId(), issuedToId, issuerUserId, amount);
//     }

//     @Transactional
//     public void updateForm(@NonNull Integer distributionId, @NonNull FormSubmissionDTO formDto) {

//         // 1. Fetch Existing Record
//         Distribution existingDistribution = distributionRepository.findById(distributionId)
//                 .orElseThrow(() -> new RuntimeException("Distribution record not found with ID: " + distributionId));

//         // 2. Extract Immutable Data (Preserve Amount & State!)
//         Float originalAmount = existingDistribution.getAmount();
//         int issuerId = formDto.getUserId();
//         int academicYearId = formDto.getAcademicYearId();
//         int stateId = existingDistribution.getState().getStateId();

//         // 3. Identify Changes
//         int oldReceiverId = existingDistribution.getIssued_to_emp_id();
//         int newReceiverId = formDto.getDgmEmployeeId();
//         boolean isRecipientChanging = oldReceiverId != newReceiverId;

//         int oldStart = (int) existingDistribution.getAppStartNo();
//         int oldEnd = (int) existingDistribution.getAppEndNo();
//         int newStart = Integer.parseInt(formDto.getApplicationNoFrom());
//         int newEnd = Integer.parseInt(formDto.getApplicationNoTo());
//         boolean isRangeChanging = oldStart != newStart || oldEnd != newEnd;

//         // 4. AUTO-DETECT TYPES (Backend Logic)
//         // We calculate these from the UserAdminView, we do NOT trust the frontend.
//         int issuedById = getRoleTypeIdByEmpId(issuerId);
//         int issuedToId = getRoleTypeIdByEmpId(newReceiverId); // <--- Calculated Here

//         // -------------------------------------------------------
//         // STEP 5: ARCHIVE OLD & SAVE NEW
//         // -------------------------------------------------------

//         // A. Inactivate Old (Flush to ensure DB sees it as inactive immediately)
//         System.out.println("=== DISTRIBUTION UPDATE (INACTIVATE) ===");
//         System.out.println("Operation: INACTIVATE EXISTING DISTRIBUTION");
//         System.out.println("Distribution ID: " + existingDistribution.getAppDistributionId());
//         System.out.println(
//                 "Old Range: " + existingDistribution.getAppStartNo() + " - " + existingDistribution.getAppEndNo());
//         System.out.println("Old Receiver EmpId: " + existingDistribution.getIssued_to_emp_id());
//         System.out.println("Setting isActive = 0");
//         existingDistribution.setIsActive(0);
//         // Update timestamp when deactivating distribution
//         existingDistribution.setIssueDate(LocalDateTime.now());
//         distributionRepository.saveAndFlush(existingDistribution);
//         System.out.println("==========================================");

//         // B. Create New Record
//         Distribution newDist = new Distribution();
//         // Map basic fields (Date, Zone, etc.)
//         mapDtoToDistribution(newDist, formDto, issuedById, issuedToId);

//         // OVERRIDE with correct Logic:
//         newDist.setIssued_to_emp_id(newReceiverId); // DGM is always Employee
//         newDist.setIssued_to_pro_id(null);
//         newDist.setAmount(originalAmount); // CRITICAL: Preserve Original Amount

//         System.out.println("=== DISTRIBUTION UPDATE (CREATE NEW) ===");
//         System.out.println("Operation: CREATE NEW DISTRIBUTION (UPDATE)");
//         System.out.println("New Range: " + newDist.getAppStartNo() + " - " + newDist.getAppEndNo());
//         System.out.println("New Receiver EmpId: " + newDist.getIssued_to_emp_id());
//         System.out.println("Amount: " + newDist.getAmount());
//         System.out.println("Created By: " + newDist.getCreated_by());
//         distributionRepository.saveAndFlush(newDist); // Flush new record
//         System.out.println("New Distribution ID: " + newDist.getAppDistributionId());
//         System.out.println("==========================================");

//         // -------------------------------------------------------
//         // STEP 6: HANDLE REMAINDERS (If Range Shrank)
//         // -------------------------------------------------------
//         if (isRangeChanging) {
//             // Leftover BEFORE the new range -> Stays with OLD Receiver
//             if (oldStart < newStart) {
//                 createAndSaveRemainder(existingDistribution, oldStart, newStart - 1);
//             }
//             // Leftover AFTER the new range -> Stays with OLD Receiver
//             if (oldEnd > newEnd) {
//                 createAndSaveRemainder(existingDistribution, newEnd + 1, oldEnd);
//             }
//         }

//         // CRITICAL: Flush any pending remainders to ensure they are visible
//         distributionRepository.flush();

//         // -------------------------------------------------------
//         // STEP 7: RECALCULATE BALANCES
//         // -------------------------------------------------------

//         // A. Update Issuer (Zone Officer or CO) - CRITICAL: Always recalculate sender's
//         // balance
//         System.out.println("DEBUG DGM UPDATE: Recalculating sender balance for issuer: " + issuerId);
//         recalculateBalanceForEmployee(issuerId, academicYearId, stateId, issuedById, issuerId, originalAmount);

//         // CRITICAL: Flush balance updates to ensure they're persisted
//         balanceTrackRepository.flush();

//         // B. Update New Receiver (DGM)
//         // We use the calculated 'issuedToId' variable here
//         recalculateBalanceForEmployee(
//                 newReceiverId,
//                 academicYearId,
//                 stateId,
//                 issuedToId, // <--- FIX: Using local variable
//                 issuerId,
//                 originalAmount);

//         // C. Update Old Receiver (If changed)
//         if (isRecipientChanging) {
//             // We must find the Type ID of the old receiver to call the method correctly
//             // Use LIST check to avoid crashes
//             java.util.List<BalanceTrack> oldBalances = balanceTrackRepository
//                     .findActiveBalancesByEmpAndAmount(academicYearId, oldReceiverId, originalAmount);

//             if (!oldBalances.isEmpty()) {
//                 BalanceTrack oldBalance = oldBalances.get(0);
//                 int oldTypeId = oldBalance.getIssuedByType().getAppIssuedId();

//                 recalculateBalanceForEmployee(oldReceiverId, academicYearId, stateId, oldTypeId, issuerId,
//                         originalAmount);
//             }
//         }
//     }

//     // ---------------------------------------------------------
//     // Smart Gap Detection Logic
//     // ---------------------------------------------------------
//     private void addStockToReceiver(Distribution savedDist, int academicYearId, int typeId, int createdBy,
//             Float amount) {
//         int newStart = savedDist.getAppStartNo();
//         int newEnd = savedDist.getAppEndNo();
//         int newCount = savedDist.getTotalAppCount();
//         int targetEnd = newStart - 1;
//         int receiverId = savedDist.getIssued_to_emp_id(); // DGM is Employee

//         Optional<BalanceTrack> mergeableRow = balanceTrackRepository.findMergeableRowForEmployee(
//                 academicYearId, receiverId, amount, targetEnd);

//         if (mergeableRow.isPresent()) {
//             // MERGE
//             BalanceTrack existing = mergeableRow.get();
//             existing.setAppTo(newEnd);
//             existing.setAppAvblCnt(existing.getAppAvblCnt() + newCount);
//             balanceTrackRepository.save(existing);
//         } else {
//             // NEW ROW
//             BalanceTrack newRow = createNewBalanceTrack(receiverId, academicYearId, typeId, createdBy);
//             newRow.setAmount(amount);
//             newRow.setAppFrom(newStart);
//             newRow.setAppTo(newEnd);
//             newRow.setAppAvblCnt(newCount);
//             balanceTrackRepository.save(newRow);
//         }
//     }

//     private BalanceTrack createNewBalanceTrack(int id, int acYear, int typeId, int createdBy, boolean isPro) {
//         BalanceTrack nb = new BalanceTrack();
//         nb.setAcademicYear(academicYearRepository.findById(acYear).orElseThrow());
//         nb.setIssuedByType(appIssuedTypeRepository.findById(typeId).orElseThrow());
//         nb.setIsActive(1);
//         nb.setCreatedBy(createdBy);

//         // Strict Validation logic
//         if (isPro) {
//             nb.setIssuedToProId(id);
//             nb.setEmployee(null); // DB allows null now
//         } else {
//             nb.setEmployee(employeeRepository.findById(id).orElseThrow());
//             nb.setIssuedToProId(null);
//         }
//         return nb;
//     }

//     private void createAndSaveRemainder(Distribution originalDist, int start, int end) {
//         Distribution remainder = new Distribution();
//         mapExistingToNewDistribution(remainder, originalDist);
//         remainder.setIssued_to_emp_id(originalDist.getIssued_to_emp_id());
//         remainder.setAppStartNo(start);
//         remainder.setAppEndNo(end);
//         remainder.setTotalAppCount((end - start) + 1);
//         remainder.setIsActive(1);
//         remainder.setAmount(originalDist.getAmount());
//         System.out.println("=== DISTRIBUTION SAVE (REMAINDER) ===");
//         System.out.println("Operation: CREATE REMAINDER DISTRIBUTION");
//         System.out.println("Remainder Range: " + remainder.getAppStartNo() + " - " + remainder.getAppEndNo());
//         System.out.println("Original Dist ID: " + originalDist.getAppDistributionId());
//         System.out.println("Original Range: " + originalDist.getAppStartNo() + " - " + originalDist.getAppEndNo());
//         System.out.println("Receiver EmpId: " + remainder.getIssued_to_emp_id());
//         System.out.println("Amount: " + remainder.getAmount());
//         distributionRepository.saveAndFlush(remainder);
//         System.out.println("Remainder Distribution ID: " + remainder.getAppDistributionId());
//         System.out.println("======================================");
//     }

//     // --- PRIVATE HELPER METHODS ---

//     /**
//      * Revised to use inactivation and insertion instead of update/delete.
//      */
//     private void handleOverlappingDistributions(List<Distribution> overlappingDists, FormSubmissionDTO request) {
//         int newStart = Integer.parseInt(request.getApplicationNoFrom());
//         int newEnd = Integer.parseInt(request.getApplicationNoTo());

//         for (Distribution oldDist : overlappingDists) {
//             int oldReceiverId = oldDist.getIssued_to_emp_id();
//             if (oldReceiverId == request.getDgmEmployeeId())
//                 continue;

//             int oldStart = oldDist.getAppStartNo();
//             int oldEnd = oldDist.getAppEndNo();

//             // NEW LOGIC: Keep Distribution record completely unchanged (no inactivation, no
//             // remainders)
//             // Distribution table: Keep original record (1-100) as-is, active, unchanged
//             // BalanceTrack table: Will be updated via recalculateBalanceForEmployee to show
//             // remaining (51-100)
//             System.out.println("=== DISTRIBUTION (KEEP COMPLETELY UNCHANGED) ===");
//             System.out.println("Operation: KEEP DISTRIBUTION RECORD COMPLETELY UNCHANGED");
//             System.out.println("Distribution ID: " + oldDist.getAppDistributionId());
//             System.out.println("Original Range: " + oldStart + " - " + oldEnd + " (KEEPING AS-IS, NO CHANGES)");
//             System.out.println("New Distribution Range: " + newStart + " - " + newEnd);
//             System.out.println("Receiver EmpId: " + oldDist.getIssued_to_emp_id());
//             System.out
//                     .println("NOTE: Distribution record will NOT be modified at all (no inactivation, no remainders).");
//             System.out.println("NOTE: Only BalanceTrack will be updated to show remaining range (51-100).");

//             // Keep original distribution record completely unchanged - no modifications at
//             // all
//             // No inactivation, no remainder creation
//             // BalanceTrack will be calculated based on what's actually available

//             System.out.println("==============================================");

//             // CRITICAL: Flush remainders before recalculating balance
//             distributionRepository.flush();

//             // Recalculate Balance for Victim
//             recalculateBalanceForEmployee(
//                     oldReceiverId,
//                     request.getAcademicYearId(),
//                     oldDist.getState().getStateId(),
//                     oldDist.getIssuedToType().getAppIssuedId(),
//                     request.getUserId(),
//                     oldDist.getAmount());

//             // CRITICAL: Flush balance updates
//             balanceTrackRepository.flush();
//         }
//     }

//     // 2. Recalculate Logic (Updated for Amount & AdminApp)
//     private void recalculateBalanceForEmployee(int employeeId, int academicYearId, int stateId, int typeId,
//             int createdBy, Float amount) {

//         // 1. CHECK: Is this a CO/Admin? (Check Master Table)
//         Optional<AdminApp> adminApp = adminAppRepository.findByEmpAndYearAndAmount(
//                 employeeId, academicYearId, amount);

//         if (adminApp.isPresent()) {
//             // --- CASE A: CO / ADMIN (The Source) ---
//             AdminApp master = adminApp.get();

//             // FIX: Handle LIST return type
//             List<BalanceTrack> balances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
//                     academicYearId, employeeId, amount);

//             BalanceTrack balance;
//             if (balances.isEmpty()) {
//                 balance = createNewBalanceTrack(employeeId, academicYearId, typeId, createdBy);
//                 balance.setAmount(amount);
//             } else {
//                 // Admins act as a single bucket, so we pick the first one
//                 balance = balances.get(0);
//             }

//             int totalDistributed = distributionRepository.sumTotalAppCountByCreatedByAndAmount(
//                     employeeId, academicYearId, amount).orElse(0);

//             // CRITICAL FIX: Calculate app_from based on what they've distributed
//             // If they've distributed from the beginning, app_from should be the next
//             // available number
//             // Otherwise, use the master start
//             Optional<Integer> maxDistributedEnd = distributionRepository
//                     .findMaxAppEndNoByCreatedByAndAmount(employeeId, academicYearId, amount);

//             int calculatedAppFrom;
//             if (maxDistributedEnd.isPresent() && maxDistributedEnd.get() >= master.getAppFromNo()) {
//                 // They've distributed from the beginning - app_from should be next available
//                 calculatedAppFrom = maxDistributedEnd.get() + 1;
//                 System.out.println("DEBUG DGM: Admin/CO distributed up to " + maxDistributedEnd.get() +
//                         ", setting app_from to " + calculatedAppFrom);
//             } else {
//                 // They haven't distributed from the beginning yet - use master start
//                 calculatedAppFrom = master.getAppFromNo();
//                 System.out.println("DEBUG DGM: Admin/CO hasn't distributed from beginning, using master start: "
//                         + calculatedAppFrom);
//             }

//             // Ensure app_from doesn't exceed master end
//             if (calculatedAppFrom > master.getAppToNo()) {
//                 calculatedAppFrom = master.getAppToNo() + 1; // All apps distributed
//             }

//             int availableCount = master.getTotalApp() - totalDistributed;
//             balance.setAppAvblCnt(availableCount);

//             // If available count is 0, set app_from = 0, app_to = 0, and is_active = 1
//             if (availableCount <= 0) {
//                 balance.setAppFrom(0);
//                 balance.setAppTo(0);
//             } else {
//                 balance.setAppFrom(calculatedAppFrom); // Use calculated start (next available or master start)
//                 balance.setAppTo(master.getAppToNo());
//             }
//             // Keep is_active = 1 even when available count is 0 (show as available 0)
//             balance.setIsActive(1);

//             balanceTrackRepository.saveAndFlush(balance);

//         } else {
//             // --- CASE B: INTERMEDIARIES (Zone/DGM) ---
//             // Rebuilds rows to match gaps exactly
//             rebuildBalancesFromDistributions(
//                     employeeId,
//                     academicYearId,
//                     typeId,
//                     createdBy,
//                     amount // <--- Ensure you convert Float to Double here
//             );
//         }
//     }

//     // --- HELPER: Rebuild Balance Rows (Calculates Available by Subtracting Given
//     // Away) ---
//     // NEW LOGIC: Calculate available balance by subtracting what was given away
//     // from what was received
//     private void rebuildBalancesFromDistributions(int empId, int acYearId, int typeId, int createdBy, Float amount) {

//         // CRITICAL: Clear persistence context
//         distributionRepository.flush();

//         // 1. Get ALL Active Distributions RECEIVED by this user
//         List<Distribution> allReceived = distributionRepository.findActiveHoldingsForEmp(empId, acYearId);

//         // 2. Filter by Amount
//         List<Distribution> received = allReceived.stream()
//                 .filter(d -> d.getAmount() != null && Math.abs(d.getAmount() - amount) < 0.01)
//                 .sorted((d1, d2) -> Long.compare(d1.getAppStartNo(), d2.getAppStartNo()))
//                 .toList();

//         // 3. Get ALL Distributions GIVEN AWAY by this user
//         List<Distribution> allGivenAway = distributionRepository.findByCreatedByAndYear(empId, acYearId);

//         // 4. Filter given away by amount
//         List<Distribution> givenAway = allGivenAway.stream()
//                 .filter(d -> d.getAmount() != null && Math.abs(d.getAmount() - amount) < 0.01)
//                 .sorted((d1, d2) -> Long.compare(d1.getAppStartNo(), d2.getAppStartNo()))
//                 .toList();

//         // 5. Get CURRENT Active Balance Rows for Reuse
//         // REUSE STRATEGY: Instead of deactivating all, we keep them in a list/queue
//         List<BalanceTrack> currentBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(acYearId, empId,
//                 amount);
//         // Use a LinkedList for easy removal/popping
//         java.util.LinkedList<BalanceTrack> reusePool = new java.util.LinkedList<>(currentBalances);

//         boolean atLeastOneActiveRowCreated = false;

//         // 7. Calculate remaining ranges
//         if (received.isEmpty()) {
//             System.out.println("WARNING DGM: No received distributions found for Employee " + empId + " with amount "
//                     + amount);
//             // We need a zero-balance active record
//             BalanceTrack nb;
//             if (!reusePool.isEmpty()) {
//                 nb = reusePool.poll(); // Reuse existing
//             } else {
//                 nb = createNewBalanceTrack(empId, acYearId, typeId, createdBy);
//                 nb.setAmount(amount);
//             }
//             nb.setAppFrom(0);
//             nb.setAppTo(0);
//             nb.setAppAvblCnt(0);
//             nb.setIsActive(1); // CORRECT: Keep it active
//             balanceTrackRepository.saveAndFlush(nb);
//             atLeastOneActiveRowCreated = true;
//         } else {
//             for (Distribution receivedDist : received) {
//                 int receivedStart = (int) receivedDist.getAppStartNo();
//                 int receivedEnd = (int) receivedDist.getAppEndNo();

//                 // Find overlapping given away ranges
//                 List<int[]> givenAwayRanges = new java.util.ArrayList<>();
//                 for (Distribution given : givenAway) {
//                     int givenStart = (int) given.getAppStartNo();
//                     int givenEnd = (int) given.getAppEndNo();
//                     if (givenStart <= receivedEnd && givenEnd >= receivedStart) {
//                         int overlapStart = Math.max(givenStart, receivedStart);
//                         int overlapEnd = Math.min(givenEnd, receivedEnd);
//                         givenAwayRanges.add(new int[] { overlapStart, overlapEnd });
//                     }
//                 }

//                 // Calculate remaining ranges
//                 List<int[]> remainingRanges = calculateRemainingRanges(receivedStart, receivedEnd, givenAwayRanges);

//                 // Create/Reuse balance tracks for remaining ranges
//                 for (int[] range : remainingRanges) {
//                     int remainingStart = range[0];
//                     int remainingEnd = range[1];
//                     int remainingCount = remainingEnd - remainingStart + 1;

//                     BalanceTrack nb;
//                     if (!reusePool.isEmpty()) {
//                         nb = reusePool.poll(); // Reuse
//                     } else {
//                         nb = createNewBalanceTrack(empId, acYearId, typeId, createdBy);
//                         nb.setAmount(amount);
//                     }

//                     nb.setAppAvblCnt(remainingCount);
//                     if (remainingCount <= 0) {
//                         nb.setAppFrom(0);
//                         nb.setAppTo(0);
//                     } else {
//                         nb.setAppFrom(remainingStart);
//                         nb.setAppTo(remainingEnd);
//                     }
//                     nb.setIsActive(1);

//                     balanceTrackRepository.saveAndFlush(nb);
//                     atLeastOneActiveRowCreated = true;

//                     System.out.println("DEBUG DGM: Updated/Created balance row - ID: " + nb.getAppBalanceTrkId() +
//                             ", Range: " + nb.getAppFrom() + "-" + nb.getAppTo());
//                 }
//             }
//         }

//         // FINAL CHECK: If after processing everything, we have NO active rows (all
//         // stock given away)
//         if (!atLeastOneActiveRowCreated) {
//             System.out.println("DEBUG DGM: All stock distributed. Ensuring one active zero-balance row.");
//             BalanceTrack nb;
//             if (!reusePool.isEmpty()) {
//                 nb = reusePool.poll();
//             } else {
//                 nb = createNewBalanceTrack(empId, acYearId, typeId, createdBy);
//                 nb.setAmount(amount);
//             }
//             nb.setAppAvblCnt(0);
//             nb.setAppFrom(0);
//             nb.setAppTo(0);
//             nb.setIsActive(1);
//             balanceTrackRepository.saveAndFlush(nb);
//         }

//         // DEACTIVATE REMAINING POOL (Clean up unused rows)
//         while (!reusePool.isEmpty()) {
//             BalanceTrack unused = reusePool.poll();
//             unused.setIsActive(0);
//             balanceTrackRepository.saveAndFlush(unused);
//             System.out.println("DEBUG DGM: Deactivating unused old balance row ID: " + unused.getAppBalanceTrkId());
//         }

//         // Final flush
//         balanceTrackRepository.flush();
//         System.out.println("DEBUG DGM: Rebuilt balance rows for employee " + empId + " with amount " + amount);
//     }

//     // Helper method to calculate remaining ranges after subtracting given away
//     // ranges
//     private List<int[]> calculateRemainingRanges(int start, int end, List<int[]> givenAwayRanges) {
//         List<int[]> remaining = new java.util.ArrayList<>();

//         if (givenAwayRanges.isEmpty()) {
//             // Nothing given away, entire range remains
//             remaining.add(new int[] { start, end });
//             return remaining;
//         }

//         // Sort given away ranges by start
//         givenAwayRanges.sort((a, b) -> Integer.compare(a[0], b[0]));

//         // Merge overlapping given away ranges
//         List<int[]> merged = new java.util.ArrayList<>();
//         for (int[] range : givenAwayRanges) {
//             if (merged.isEmpty()) {
//                 merged.add(range);
//             } else {
//                 int[] last = merged.get(merged.size() - 1);
//                 if (range[0] <= last[1] + 1) {
//                     // Merge overlapping or adjacent ranges
//                     last[1] = Math.max(last[1], range[1]);
//                 } else {
//                     merged.add(range);
//                 }
//             }
//         }

//         // Calculate remaining ranges
//         int currentStart = start;
//         for (int[] given : merged) {
//             if (currentStart < given[0]) {
//                 // There's a gap before this given away range
//                 remaining.add(new int[] { currentStart, given[0] - 1 });
//             }
//             currentStart = Math.max(currentStart, given[1] + 1);
//         }

//         // Add remaining range after last given away
//         if (currentStart <= end) {
//             remaining.add(new int[] { currentStart, end });
//         }

//         return remaining;
//     }

//     /**
//      * Helper to create a new active Distribution record based on an existing one
//      * but setting the new IssuedToEmpId (the old receiver) and setting IsActive=1.
//      */
//     private Distribution createRemainderDistribution(Distribution originalDist, int receiverId) {
//         Distribution remainderDistribution = new Distribution();
//         // Copy most fields from the original distribution
//         mapExistingToNewDistribution(remainderDistribution, originalDist);

//         // Set specific fields for the remainder
//         remainderDistribution.setIssued_to_emp_id(receiverId); // Stays with the OLD receiver
//         remainderDistribution.setIsActive(1);

//         // Note: The range and count will be set by the caller
//         return remainderDistribution;
//     }

//     // FIX: Added 4th parameter 'int issuedToId'
//     private void mapDtoToDistribution(Distribution distribution, FormSubmissionDTO formDto, int issuedById,
//             int issuedToId) {

//         int appNoFrom = Integer.parseInt(formDto.getApplicationNoFrom());
//         int appNoTo = Integer.parseInt(formDto.getApplicationNoTo());

//         // Map Basic Fields
//         academicYearRepository.findById(formDto.getAcademicYearId()).ifPresent(distribution::setAcademicYear);
//         zoneRepository.findById(formDto.getZoneId()).ifPresent(distribution::setZone);
//         campusRepository.findById(formDto.getCampusId()).ifPresent(distribution::setCampus);

//         cityRepository.findById(formDto.getCityId()).ifPresent(city -> {
//             distribution.setCity(city);
//             if (city.getDistrict() != null) {
//                 distribution.setDistrict(city.getDistrict());
//                 if (city.getDistrict().getState() != null) {
//                     distribution.setState(city.getDistrict().getState());
//                 }
//             }
//         });

//         // --- FIX: Use the passed arguments for Types ---
//         appIssuedTypeRepository.findById(issuedById).ifPresent(distribution::setIssuedByType);
//         appIssuedTypeRepository.findById(issuedToId).ifPresent(distribution::setIssuedToType);
//         // ----------------------------------------------

//         distribution.setAppStartNo(appNoFrom);
//         distribution.setAppEndNo(appNoTo);
//         distribution.setTotalAppCount(formDto.getRange());
//         distribution.setAmount(formDto.getApplication_Amount());

//         // Fix for Date (Always use Now to prevent nulls)
//         distribution.setIssueDate(LocalDateTime.now());

//         distribution.setIsActive(1);
//         distribution.setCreated_by(formDto.getUserId());

//         // Note: We set issued_to_emp_id in the main method, not here.
//     }

//     private void mapExistingToNewDistribution(Distribution newDist, Distribution oldDist) {
//         // ... (Copy standard fields) ...
//         newDist.setAcademicYear(oldDist.getAcademicYear());
//         newDist.setState(oldDist.getState());
//         newDist.setDistrict(oldDist.getDistrict());
//         newDist.setCity(oldDist.getCity());
//         newDist.setZone(oldDist.getZone());
//         newDist.setCampus(oldDist.getCampus());
//         newDist.setIssuedByType(oldDist.getIssuedByType());
//         newDist.setIssuedToType(oldDist.getIssuedToType());
//         newDist.setIssued_to_emp_id(oldDist.getIssued_to_emp_id());
//         newDist.setAppStartNo(oldDist.getAppStartNo());
//         newDist.setAppEndNo(oldDist.getAppEndNo());
//         newDist.setTotalAppCount(oldDist.getTotalAppCount());
//         // Set current timestamp for new distribution
//         newDist.setIssueDate(LocalDateTime.now());
//         newDist.setIsActive(1);
//         newDist.setCreated_by(oldDist.getCreated_by());
//     }

//     private BalanceTrack createNewBalanceTrack(int employeeId, int academicYearId, int typeId, int createdBy) {
//         BalanceTrack nb = new BalanceTrack();
//         nb.setEmployee(employeeRepository.findById(employeeId).orElseThrow());
//         nb.setAcademicYear(academicYearRepository.findById(academicYearId).orElseThrow());
//         nb.setIssuedByType(appIssuedTypeRepository.findById(typeId).orElseThrow());
//         nb.setAppAvblCnt(0);
//         nb.setIsActive(1);
//         nb.setCreatedBy(createdBy);
//         nb.setIssuedToProId(null); // Strict Validation for Employee
//         return nb;
//     }

//     /**
//      * Validates that the sender (userId) actually owns the requested application
//      * range.
//      * Checks BalanceTrack for Zone/DGM employees or AdminApp for Admin/CO
//      * employees.
//      * Also validates that the amount matches available balances.
//      *
//      * @param formDto The form submission DTO containing the range to validate
//      * @throws RuntimeException if the requested range is not available, with
//      *                          details of available ranges
//      */
//     private void validateSenderHasAvailableRange(@NonNull FormSubmissionDTO formDto) {
//         int senderId = formDto.getUserId();
//         int academicYearId = formDto.getAcademicYearId();
//         Float amount = formDto.getApplication_Amount();
//         int requestedStart = Integer.parseInt(formDto.getApplicationNoFrom());
//         int requestedEnd = Integer.parseInt(formDto.getApplicationNoTo());

//         // Validate amount is provided and positive
//         if (amount == null) {
//             throw new RuntimeException("Validation Failed: Application Amount cannot be null.");
//         }
//         if (amount < 0) {
//             throw new RuntimeException("Validation Failed: Application Amount cannot be negative. Provided: " + amount);
//         }

//         // Validate range is valid
//         if (requestedStart > requestedEnd) {
//             throw new RuntimeException("Invalid range: Start number (" + requestedStart +
//                     ") cannot be greater than End number (" + requestedEnd + ")");
//         }

//         // Check if sender is Admin/CO (has AdminApp record)
//         Optional<AdminApp> adminApp = adminAppRepository.findByEmpAndYearAndAmount(
//                 senderId, academicYearId, amount);

//         if (adminApp.isPresent()) {
//             // CASE A: Admin/CO - Check against AdminApp master record
//             AdminApp master = adminApp.get();

//             // Validate amount matches AdminApp record
//             Double masterAmount = master.getApp_amount();
//             Integer masterFee = master.getApp_fee();
//             boolean amountMatches = false;

//             if (masterAmount != null && Math.abs(masterAmount - amount) < 0.01) {
//                 amountMatches = true;
//             } else if (masterFee != null && Math.abs(masterFee - amount) < 0.01) {
//                 amountMatches = true;
//             }

//             if (!amountMatches) {
//                 throw new RuntimeException(
//                         "Validation Failed: Requested amount (" + amount +
//                                 ") does not match Admin/CO master record. " +
//                                 "Master Amount: " + (masterAmount != null ? masterAmount : "null") +
//                                 ", Master Fee: " + (masterFee != null ? masterFee : "null"));
//             }

//             int masterStart = master.getAppFromNo();
//             int masterEnd = master.getAppToNo();

//             // Calculate what they've already distributed
//             int totalDistributed = distributionRepository
//                     .sumTotalAppCountByCreatedByAndAmount(senderId, academicYearId, amount).orElse(0);

//             // Calculate next available number
//             Optional<Integer> maxDistributedEnd = distributionRepository
//                     .findMaxAppEndNoByCreatedByAndAmount(senderId, academicYearId, amount);

//             int availableStart;
//             if (maxDistributedEnd.isPresent() && maxDistributedEnd.get() >= masterStart) {
//                 availableStart = maxDistributedEnd.get() + 1;
//             } else {
//                 availableStart = masterStart;
//             }
//             int availableEnd = masterEnd;

//             // Validate requested range is within available range
//             if (requestedStart < availableStart || requestedEnd > availableEnd) {
//                 throw new RuntimeException(
//                         "Validation Failed: You cannot distribute range " + requestedStart + "-" + requestedEnd +
//                                 ". Available range for distribution: " + availableStart + "-" + availableEnd +
//                                 " (Master: " + masterStart + "-" + masterEnd + ", Already distributed: "
//                                 + totalDistributed + " applications)");
//             }

//             // Check if range count matches
//             int requestedCount = requestedEnd - requestedStart + 1;
//             int availableCount = availableEnd - availableStart + 1;
//             if (requestedCount > availableCount) {
//                 throw new RuntimeException(
//                         "Validation Failed: Requested count (" + requestedCount +
//                                 ") exceeds available count (" + availableCount +
//                                 "). Available range: " + availableStart + "-" + availableEnd);
//             }

//             System.out.println("DEBUG: Admin/CO validation passed - Requested: " + requestedStart + "-" + requestedEnd +
//                     ", Available: " + availableStart + "-" + availableEnd);
//             return;
//         }

//         // CASE B: Zone/DGM - Check against BalanceTrack
//         List<BalanceTrack> availableBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
//                 academicYearId, senderId, amount);

//         if (availableBalances.isEmpty()) {
//             // Check if employee has balances with different amounts
//             List<Float> availableAmounts = balanceTrackRepository.findAmountsByEmpIdAndAcademicYear(senderId,
//                     academicYearId);
//             if (availableAmounts != null && !availableAmounts.isEmpty()) {
//                 StringBuilder amountsList = new StringBuilder();
//                 for (Float amt : availableAmounts) {
//                     if (amountsList.length() > 0) {
//                         amountsList.append(", ");
//                     }
//                     amountsList.append(amt);
//                 }
//                 throw new RuntimeException(
//                         "Validation Failed: You have no available applications with amount " + amount +
//                                 " to distribute. Available amounts for this employee: " + amountsList.toString() +
//                                 ". Employee ID: " + senderId + ", Academic Year: " + academicYearId);
//             } else {
//                 throw new RuntimeException(
//                         "Validation Failed: You have no available applications to distribute. " +
//                                 "Employee ID: " + senderId + ", Academic Year: " + academicYearId + ", Amount: "
//                                 + amount);
//             }
//         }

//         // Validate amount matches the balance track amounts
//         boolean amountMatches = false;
//         for (BalanceTrack balance : availableBalances) {
//             if (balance.getAmount() != null && Math.abs(balance.getAmount() - amount) < 0.01) {
//                 amountMatches = true;
//                 break;
//             }
//         }

//         if (!amountMatches) {
//             StringBuilder amountsList = new StringBuilder();
//             for (BalanceTrack balance : availableBalances) {
//                 if (amountsList.length() > 0) {
//                     amountsList.append(", ");
//                 }
//                 amountsList.append(balance.getAmount());
//             }
//             throw new RuntimeException(
//                     "Validation Failed: Requested amount (" + amount +
//                             ") does not match any available balance. Available amounts: " + amountsList.toString());
//         }

//         // Check if requested range falls within any available balance range
//         boolean rangeFound = false;
//         StringBuilder availableRanges = new StringBuilder();

//         for (BalanceTrack balance : availableBalances) {
//             int balanceStart = balance.getAppFrom();
//             int balanceEnd = balance.getAppTo();
//             int balanceCount = balance.getAppAvblCnt();

//             if (availableRanges.length() > 0) {
//                 availableRanges.append(", ");
//             }
//             availableRanges.append(balanceStart).append("-").append(balanceEnd).append(" (Count: ").append(balanceCount)
//                     .append(")");

//             // Check if entire requested range is within this balance range
//             if (requestedStart >= balanceStart && requestedEnd <= balanceEnd) {
//                 // Check if there's enough count available
//                 if (requestedEnd - requestedStart + 1 <= balanceCount) {
//                     rangeFound = true;
//                     System.out.println(
//                             "DEBUG: Range validation passed - Requested: " + requestedStart + "-" + requestedEnd +
//                                     ", Found in Balance: " + balanceStart + "-" + balanceEnd + " (Available: "
//                                     + balanceCount + ")");
//                     break;
//                 }
//             }
//         }

//         if (!rangeFound) {
//             throw new RuntimeException(
//                     "Validation Failed: You cannot distribute range " + requestedStart + "-" + requestedEnd +
//                             ". Available ranges: " + availableRanges.toString() +
//                             ". Please select a range from the available ranges above.");
//         }
//     }

// }

package com.application.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.application.dto.AppSeriesDTO;
import com.application.dto.FormSubmissionDTO;
import com.application.dto.GenericDropdownDTO;
import com.application.dto.LocationAutoFillDTO;
import com.application.entity.AdminApp;
import com.application.entity.BalanceTrack;
import com.application.entity.Campus;
import com.application.entity.City;
import com.application.entity.Dgm;
import com.application.entity.Distribution;
import com.application.entity.District;
import com.application.entity.UserAdminView;
import com.application.repository.AcademicYearRepository;
import com.application.repository.AdminAppRepository;
import com.application.repository.AppIssuedTypeRepository;
import com.application.repository.BalanceTrackRepository;
import com.application.repository.CampusRepository;
import com.application.repository.CityRepository;
import com.application.repository.DgmRepository;
import com.application.repository.DistributionRepository;
import com.application.repository.EmployeeRepository;
import com.application.repository.UserAdminViewRepository;
import com.application.repository.ZonalAccountantRepository;
import com.application.repository.ZoneRepository;
import com.application.repository.SCEmployeeRepository;
import com.application.dto.EmployeeLocationDTO;
import com.application.dto.DgmWithCampusesDTO;
import com.application.entity.SCEmployeeEntity;
import com.application.entity.State;
import com.application.entity.Zone;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DgmService {

    private final AcademicYearRepository academicYearRepository;
    private final CityRepository cityRepository;
    private final ZoneRepository zoneRepository;
    private final CampusRepository campusRepository;
    private final AppIssuedTypeRepository appIssuedTypeRepository;
    private final DistributionRepository distributionRepository;
    private final EmployeeRepository employeeRepository;
    private final BalanceTrackRepository balanceTrackRepository;
    private final DgmRepository dgmRepository;
    private final UserAdminViewRepository userAdminViewRepository;
    private final ZonalAccountantRepository zonalAccountantRepository;
    private final AdminAppRepository adminAppRepository;
    private final SCEmployeeRepository scEmployeeRepository;

    // --- Dropdown and Helper Methods with Caching ---
    // @Cacheable("academicYears")
    public List<GenericDropdownDTO> getAllAcademicYears() {
        return academicYearRepository.findAll().stream()
                .map(year -> new GenericDropdownDTO(year.getAcdcYearId(), year.getAcademicYear()))
                .collect(Collectors.toList());
    }

    @Cacheable("cities")
    public List<GenericDropdownDTO> getAllCities() {
        final int ACTIVE_STATUS = 1;

        return cityRepository.findByStatus(ACTIVE_STATUS).stream()
                .map(city -> new GenericDropdownDTO(city.getCityId(), city.getCityName())).collect(Collectors.toList());
    }

    // @Cacheable(cacheNames = "zonesByCity", key = "#cityId")
    public List<GenericDropdownDTO> getZonesByCityId(int cityId) {
        return zoneRepository.findByCityCityId(cityId).stream()
                .map(zone -> new GenericDropdownDTO(zone.getZoneId(), zone.getZoneName())).collect(Collectors.toList());
    }

    @Cacheable(cacheNames = "campusesByZone", key = "#zoneId")
    public List<GenericDropdownDTO> getCampusesByZoneId(int zoneId) {
        // Query directly from Campus table where zone_id matches and is_active = 1
        // This ensures we get all active campuses in the zone, not just those linked to
        // ZonalAccountant records
        return campusRepository.findByZoneZoneId(zoneId).stream()
                .distinct()
                .map(campus -> new GenericDropdownDTO(campus.getCampusId(), campus.getCampusName()))
                .collect(Collectors.toList());
    }

    /**
     * Helper method to get zone IDs for an employee
     * Priority: 1. Employee view (direct source of truth), 2. ZonalAccountant table
     * (fallback)
     */
    private List<Integer> getZoneIdsForEmployee(int empId) {
        // First, check employee view directly (source of truth)
        List<SCEmployeeEntity> employees = scEmployeeRepository.findByEmpId(empId);
        if (employees != null && !employees.isEmpty()) {
            SCEmployeeEntity employee = employees.get(0);
            // If employee is a ZONAL ACCOUNTANT and has zone_id, use it directly
            if (employee.getDesignationName() != null &&
                    employee.getDesignationName().trim().equalsIgnoreCase("ZONAL ACCOUNTANT") &&
                    employee.getZoneId() > 0) {
                return java.util.Collections.singletonList(employee.getZoneId());
            }
        }

        // Fallback: Check ZonalAccountant table (for cases where employee view might
        // not have the data)
        List<Integer> zoneIds = zonalAccountantRepository.findZoneIdByEmployeeId(empId);
        return (zoneIds != null && !zoneIds.isEmpty()) ? zoneIds : Collections.emptyList();
    }

    @Cacheable(cacheNames = "campusforzonalaccountant", key = "#empId")
    public List<GenericDropdownDTO> getCampusesByEmployeeId(int empId) {
        List<Integer> zoneIds = getZoneIdsForEmployee(empId);

        if (zoneIds.isEmpty()) {
            return Collections.emptyList();
        }

        return zoneIds.stream()
                .flatMap(zoneId -> getCampusesByZoneId(zoneId).stream())
                .distinct()
                .collect(Collectors.toList());
    }

    public List<GenericDropdownDTO> getCampusesByEmployeeIdAndCategory(int empId, String category) {
        List<Integer> zoneIds = getZoneIdsForEmployee(empId);

        if (zoneIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<GenericDropdownDTO> allCampuses = zoneIds.stream()
                .flatMap(zoneId -> getCampusesByZoneId(zoneId).stream())
                .distinct()
                .collect(Collectors.toList());

        // ============================
        // 🔥 CATEGORY FILTERING LOGIC
        // ============================
        if (category == null || category.isEmpty()) {
            return allCampuses; // no filter applied
        }

        String cat = category.trim().toLowerCase();

        // Validate category - ignore invalid values like "[object object]" from
        // frontend errors
        if (cat.contains("[object") || cat.equals("object") || cat.length() > 20) {
            // Invalid category value, return all campuses without filtering
            return allCampuses;
        }

        return allCampuses.stream()
                .filter(c -> {
                    Campus campus = campusRepository.findById(c.getId()).orElse(null);
                    if (campus == null || campus.getBusinessType() == null)
                        return false;

                    String type = campus.getBusinessType().getBusinessTypeName().toLowerCase();

                    if (cat.equals("school")) {
                        return type.contains("school");
                    } else if (cat.equals("college")) {
                        return type.contains("college");
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    public List<GenericDropdownDTO> getActiveCampusesByEmpId(Integer empId) {
        List<Dgm> dgms = dgmRepository.findByEmpId(empId);

        // Map to GenericDropdownDTO — filtering only active campuses
        return dgms.stream().filter(
                d -> d.getCampus() != null && d.getCampus().getIsActive() != null && d.getCampus().getIsActive() == 1)
                .map(d -> new GenericDropdownDTO(d.getCampus().getCampusId(), d.getCampus().getCampusName()))
                .collect(Collectors.toList());
    }

    public List<GenericDropdownDTO> getActiveCampusesByEmpIdAndCategory(Integer empId, String category) {

        List<Dgm> dgms = dgmRepository.findByEmpId(empId);

        // Step 1 → Get all active campuses for this DGM
        List<GenericDropdownDTO> campusList = dgms.stream()
                .filter(d -> d.getCampus() != null &&
                        d.getCampus().getIsActive() != null &&
                        d.getCampus().getIsActive() == 1)
                .map(d -> new GenericDropdownDTO(
                        d.getCampus().getCampusId(),
                        d.getCampus().getCampusName()))
                .collect(Collectors.toList());

        // Step 2 → If no category, return same as before
        if (category == null || category.trim().isEmpty()) {
            return campusList;
        }

        // Step 3 → Filter by category
        String cat = category.trim().toLowerCase();

        return campusList.stream()
                .filter(c -> matchBusinessType(c.getId(), cat)) // reused helper from earlier
                .collect(Collectors.toList());
    }

    public List<GenericDropdownDTO> getActiveCampusesByEmployeeId(int empId) {
        List<Integer> zoneIds = getZoneIdsForEmployee(empId);

        if (zoneIds.isEmpty()) {
            return Collections.emptyList();
        }

        // Step 2: Get campus IDs for all zones
        List<Integer> campusIds = dgmRepository.findCampusIdsByZoneIds(zoneIds);
        if (campusIds == null || campusIds.isEmpty()) {
            return Collections.emptyList();
        }

        // Step 3: Get only active campuses
        return campusRepository.findActiveCampusesByIds(campusIds);
    }

    public List<GenericDropdownDTO> getActiveCampusesByEmployeeIdAndCategory(int empId, String category) {
        // Step 1 → Find zones for this zonal accountant
        List<Integer> zoneIds = getZoneIdsForEmployee(empId);

        if (zoneIds.isEmpty()) {
            return Collections.emptyList();
        }

        // Step 2 → Get campuses mapped under DGM for those zones
        List<Integer> campusIds = dgmRepository.findCampusIdsByZoneIds(zoneIds);
        if (campusIds == null || campusIds.isEmpty()) {
            return Collections.emptyList();
        }

        // Step 3 → Get only active campuses (already returns GenericDropdownDTO)
        List<GenericDropdownDTO> campuses = campusRepository.findActiveCampusesByIds(campusIds);

        // Step 4 → If category not provided → return as is
        if (category == null || category.trim().isEmpty()) {
            return campuses;
        }

        // Step 5 → Filter by business type (school/college)
        String cat = category.trim().toLowerCase();

        // Validate category - ignore invalid values like "[object object]" from
        // frontend errors
        if (cat.contains("[object") || cat.equals("object") || cat.length() > 20) {
            // Invalid category value, return all campuses without filtering
            return campuses;
        }

        return campuses.stream()
                .filter(c -> matchBusinessType(c.getId(), cat))
                .collect(Collectors.toList());
    }

    public List<GenericDropdownDTO> getDgmCampusesByZoneAndCategory(Integer zoneId, String category) {
        Integer valid = zonalAccountantRepository.validateZone(zoneId);
        if (valid == null || valid == 0) {
            return Collections.emptyList();
        }
        List<Campus> campuses = dgmRepository.findCampusesByZone(zoneId);
        if (campuses == null || campuses.isEmpty()) {
            return Collections.emptyList();
        }
        List<Campus> filtered = campuses.stream()
                .filter(c -> filterByCategory(c, category))
                .collect(Collectors.toList());
        return filtered.stream()
                .map(c -> new GenericDropdownDTO(c.getCampusId(), c.getCampusName()))
                .collect(Collectors.toList());
    }

    private boolean filterByCategory(Campus campus, String category) {

        if (category == null || category.isBlank()) {
            return true;
        }

        String cat = category.trim().toLowerCase();

        // Validate category - ignore invalid values like "[object object]" from
        // frontend errors
        if (cat.contains("[object") || cat.equals("object") || cat.length() > 20) {
            // Invalid category value, return true to include all campuses
            return true;
        }

        if (campus.getBusinessType() == null) {
            return false;
        }

        String type = campus.getBusinessType().getBusinessTypeName().toLowerCase();

        switch (cat) {
            case "school":
                return type.contains("school");
            case "college":
                return type.contains("college");
            default:
                return true;
        }
    }

    private boolean matchBusinessType(Integer campusId, String category) {
        if (category == null || category.isBlank()) {
            return true;
        }

        String cat = category.trim().toLowerCase();

        // Validate category - ignore invalid values like "[object object]" from
        // frontend errors
        if (cat.contains("[object") || cat.equals("object") || cat.length() > 20) {
            // Invalid category value, return true to include all campuses
            return true;
        }

        Campus campus = campusRepository.findById(campusId).orElse(null);
        if (campus == null || campus.getBusinessType() == null) {
            return false;
        }

        String businessName = campus.getBusinessType().getBusinessTypeName().toLowerCase();

        switch (cat) {
            case "school":
                return businessName.contains("school");
            case "college":
                return businessName.contains("college");
            default:
                return true; // Others → no filter
        }
    }

    // @Cacheable("issuedToTypes")
    public List<GenericDropdownDTO> getAllIssuedToTypes() {
        return appIssuedTypeRepository.findAll().stream()
                .map(type -> new GenericDropdownDTO(type.getAppIssuedId(), type.getTypeName()))
                .collect(Collectors.toList());
    }

    @Cacheable(value = "mobileNumberByEmpId", key = "#empId")
    public String getMobileNumberByEmpId(int empId) {
        return employeeRepository.findMobileNoByEmpId(empId);
    }

    @Cacheable(cacheNames = "getDgmforCampus", key = "#campusId")
    public List<GenericDropdownDTO> getDgmEmployeesForCampus(int campusId) {
        // Find distinct DGM employees for that Campus, checking isActive = 1
        // Filter by campusId directly with d.isActive = 1 and e.isActive = 1
        return dgmRepository.findDistinctActiveEmployeesByCampusId(campusId);
    }

    public List<Double> getApplicationFees(int empId, int academicYearId) { // UPDATED SIGNATURE

        // 1. Check AdminApp table first (UPDATED CALL)
        List<Double> adminFees = adminAppRepository.findAmountsByEmpIdAndAcademicYear(empId, academicYearId);

        // 2. If AdminApp has data, convert to Double and return
        if (adminFees != null && !adminFees.isEmpty()) {
            return adminFees.stream()
                    .map(Double::valueOf)
                    .collect(Collectors.toList());
        }

        // 3. If AdminApp is empty, check BalanceTrack table (UPDATED CALL)
        List<Float> balanceFees = balanceTrackRepository.findAmountsByEmpIdAndAcademicYear(empId, academicYearId);

        if (balanceFees != null && !balanceFees.isEmpty()) {
            return balanceFees.stream()
                    .map(Double::valueOf)
                    .collect(Collectors.toList());
        }

        // 4. If both are empty, return an empty list
        return Collections.emptyList();
    }

    public LocationAutoFillDTO getAutoPopulateData(int empId, String category) {

        // 1️⃣ Only apply logic when category = "school"
        if (!"school".equalsIgnoreCase(category)) {
            return null;
        }

        // 2️⃣ Get active DGM record for employee
        Dgm dgm = dgmRepository
                .findActiveDgm(empId, 1)
                .orElse(null);

        if (dgm == null) {
            return null;
        }

        // 3️⃣ DISTRICT (direct from Dgm table)
        District district = dgm.getDistrict();

        Integer districtId = district != null ? district.getDistrictId() : null;
        String districtName = district != null ? district.getDistrictName() : null;

        // 4️⃣ CITY (via Campus)
        Campus campus = dgm.getCampus();
        City city = (campus != null) ? campus.getCity() : null;

        Integer cityId = city != null ? city.getCityId() : null;
        String cityName = city != null ? city.getCityName() : null;

        // 5️⃣ Return final DTO
        return new LocationAutoFillDTO(cityId, cityName, districtId, districtName);
    }

    /**
     * Get employee location details based on employee ID and campus category
     * Checks if employee's cmps_category matches the provided category
     * If match, returns campus, city, state, zone, and district information
     */
    public EmployeeLocationDTO getEmployeeLocationByCategory(int employeeId, String cmpsCategory) {
        // 1. Get employee from view
        List<SCEmployeeEntity> employees = scEmployeeRepository.findByEmpId(employeeId);
        if (employees == null || employees.isEmpty()) {
            return null;
        }

        SCEmployeeEntity employee = employees.get(0);

        // 2. Check if cmps_category matches (case-insensitive)
        String employeeCategory = employee.getCmpsCategory();
        if (employeeCategory == null || !employeeCategory.equalsIgnoreCase(cmpsCategory)) {
            return null; // Category doesn't match
        }

        // 3. Get campus ID and name from employee view
        int campusId = employee.getEmpCampusId();
        String campusName = employee.getCampusName();

        if (campusId <= 0) {
            return null; // Invalid campus ID
        }

        // 4. Get campus from database
        Optional<Campus> campusOptional = campusRepository.findById(campusId);
        if (campusOptional.isEmpty()) {
            return null;
        }

        Campus campus = campusOptional.get();

        // 5. Get city, state, zone from campus
        City city = campus.getCity();
        State state = campus.getState();
        Zone zone = campus.getZone();

        Integer cityId = city != null ? city.getCityId() : null;
        String cityName = city != null ? city.getCityName() : null;

        Integer stateId = state != null ? state.getStateId() : null;
        String stateName = state != null ? state.getStateName() : null;

        Integer zoneId = zone != null ? zone.getZoneId() : null;
        String zoneName = zone != null ? zone.getZoneName() : null;

        // 6. Get district from city
        District district = city != null ? city.getDistrict() : null;
        Integer districtId = district != null ? district.getDistrictId() : null;
        String districtName = district != null ? district.getDistrictName() : null;

        // 7. Return DTO with all information
        return new EmployeeLocationDTO(
                campusId,
                campusName,
                cityId,
                cityName,
                stateId,
                stateName,
                zoneId,
                zoneName,
                districtId,
                districtName);
    }

    /**
     * Get DGM names and their associated campuses based on employee ID
     * Returns a list of DGM records with their campuses for the given employee
     */
    public List<DgmWithCampusesDTO> getDgmWithCampusesByEmployeeId(Integer employeeId) {
        // 1. Get zone IDs for this employee (checks employee view first, then
        // ZonalAccountant table)
        List<Integer> zoneIds = getZoneIdsForEmployee(employeeId);

        List<Dgm> dgmRecords;

        if (zoneIds != null && !zoneIds.isEmpty()) {
            // CASE A: Zonal Accountant - Fetch all Active DGMs in those Zones
            System.out.println("DEBUG: Fetching active DGMs for zones: " + zoneIds);
            dgmRecords = dgmRepository.findActiveDgmByZoneIds(zoneIds);
            System.out.println("DEBUG: Found " + (dgmRecords != null ? dgmRecords.size() : 0) + " active DGM records");
        } else {
            // CASE B: DGM (or other) - Fetch DGM records for this employee specifically
            System.out.println("DEBUG: Fetching DGM records for employee: " + employeeId);
            dgmRecords = dgmRepository.findDgmWithCampusesByEmployeeId(employeeId);
            System.out.println(
                    "DEBUG: Found " + (dgmRecords != null ? dgmRecords.size() : 0) + " DGM records for employee");
        }

        if (dgmRecords == null || dgmRecords.isEmpty()) {
            System.out.println("DEBUG: No DGM records found, returning empty list");
            return new ArrayList<>();
        }

        // Group by DGM employee (since one employee can have multiple DGM records for
        // different campuses)
        // We'll create a map to group campuses by DGM employee
        java.util.Map<Integer, DgmWithCampusesDTO> dgmMap = new java.util.HashMap<>();

        for (Dgm dgm : dgmRecords) {
            if (dgm.getEmployee() == null)
                continue;

            Integer empId = dgm.getEmployee().getEmp_id();
            String dgmName = dgm.getEmployee().getFirst_name() + " " + dgm.getEmployee().getLast_name();

            // Get or create DGM entry
            DgmWithCampusesDTO dto = dgmMap.get(empId);
            if (dto == null) {
                dto = new DgmWithCampusesDTO();
                dto.setId(empId);
                dto.setName(dgmName);
                dto.setCmpsId(new ArrayList<>());
                dgmMap.put(empId, dto);
            }

            // Add campus ID to the list (avoid duplicates)
            if (dgm.getCampus() != null) {
                Integer campusId = dgm.getCampus().getCampusId();

                // Check if campus ID already exists in the list
                if (!dto.getCmpsId().contains(campusId)) {
                    dto.getCmpsId().add(campusId);
                }
            }
        }

        return new ArrayList<>(dgmMap.values());
    }

    // public Optional<AppFromDTO> getAppFromByEmployeeAndYear(int employeeId, int
    // academicYearId) {
    // return balanceTrackRepository.getAppFromByEmployeeAndAcademicYear(employeeId,
    // academicYearId);
    //
    // // OR if using the @Query method:
    // // return
    // balanceTrackRepository.getAppFromByEmployeeAndAcademicYear(employeeId,
    // // academicYearId);
    // }
    //
    //// @Cacheable(cacheNames = "getAppRange", key = "{#academicYearId,
    // #employeeId}")
    // public AppRangeDTO getAppRange(int empId, int academicYearId) {
    // // Fetch distribution data
    // AppDistributionDTO distDTO = distributionRepository
    // .findActiveAppRangeByEmployeeAndAcademicYear(empId,
    // academicYearId).orElse(null);
    //
    // // Fetch balance track data (now returns AppFromDTO with the ID)
    // AppFromDTO fromDTO =
    // balanceTrackRepository.getAppFromByEmployeeAndAcademicYear(empId,
    // academicYearId)
    // .orElse(null);
    //
    // if (distDTO == null && fromDTO == null) {
    // return null;
    // }
    //
    // // Merge results into a single DTO
    // Integer appStartNo = distDTO != null ? distDTO.getAppStartNo() : null;
    // Integer appEndNo = distDTO != null ? distDTO.getAppEndNo() : null;
    //
    // // Extract fields from the updated AppFromDTO
    // Integer appFrom = fromDTO != null ? fromDTO.getAppFrom() : null;
    // Integer appBalanceTrkId = fromDTO != null ? fromDTO.getAppBalanceTrkId() :
    // null; // Extracted new ID
    //
    // // Use the updated AppRangeDTO constructor
    // return new AppRangeDTO(appStartNo, appEndNo, appFrom, appBalanceTrkId);
    // }
    //
    // public AppRangeDTO getAppRange(int empId, int academicYearId, Integer cityId)
    // { // Updated signature
    // // Fetch distribution data
    // AppDistributionDTO distDTO = distributionRepository
    // .findActiveAppRangeByEmployeeAndAcademicYear(empId, academicYearId, cityId)
    // // Pass cityId
    // .orElse(null);
    //
    // // Fetch balance track data (now returns AppFromDTO with the ID)
    // AppFromDTO fromDTO =
    // balanceTrackRepository.getAppFromByEmployeeAndAcademicYear(empId,
    // academicYearId)
    // .orElse(null);
    //
    // if (distDTO == null && fromDTO == null) {
    // return null;
    // }
    //
    // // Merge results into a single DTO
    // Integer appStartNo = distDTO != null ? distDTO.getAppStartNo() : null;
    // Integer appEndNo = distDTO != null ? distDTO.getAppEndNo() : null;
    //
    // // Extract fields from the updated AppFromDTO
    // Integer appFrom = fromDTO != null ? fromDTO.getAppFrom() : null;
    // Integer appBalanceTrkId = fromDTO != null ? fromDTO.getAppBalanceTrkId() :
    // null; // Extracted new ID
    //
    // // Use the updated AppRangeDTO constructor
    // return new AppRangeDTO(appStartNo, appEndNo, appFrom, appBalanceTrkId);
    // }

    // ... inside DgmService class ...

    // Updated Method to use Double - First check BalanceTrack, then AdminApp (for
    // employees only)
    public List<AppSeriesDTO> getActiveSeriesForReceiver(int receiverId, int academicYearId, Double amount,
            boolean isPro) {

        // 1. FIRST: Try to fetch Series List from BalanceTrack with academicYearId
        // filter
        List<AppSeriesDTO> seriesList;
        if (isPro) {
            // For PRO: Only check BalanceTrack (AdminApp doesn't have PRO data)
            seriesList = balanceTrackRepository.findSeriesByProIdYearAndAmount(receiverId, academicYearId, amount);

            // If BalanceTrack has data, enrich with master info and return
            if (seriesList != null && !seriesList.isEmpty()) {
                // CRITICAL: If BalanceTrack shows 0-0 (zero balance), set master range to 0-0
                // as well
                boolean allZeroBalance = true;
                for (AppSeriesDTO dto : seriesList) {
                    if (dto.getStartNo() != 0 || dto.getEndNo() != 0 || dto.getAvailableCount() != 0) {
                        allZeroBalance = false;
                        break;
                    }
                }

                if (allZeroBalance) {
                    // All series are 0-0, set master range to 0-0 for all
                    System.out.println(
                            "DEBUG getActiveSeriesForReceiver (PRO): All BalanceTrack records are 0-0, setting master range to 0-0");
                    for (AppSeriesDTO dto : seriesList) {
                        dto.setMasterStartNo(0);
                        dto.setMasterEndNo(0);
                    }
                } else {
                    // Fetch Master Info from AdminApp
                    List<AdminApp> masterRecords = adminAppRepository.findMasterRecordByYearAndAmount(
                            academicYearId, amount);

                    // Enrich DTOs with master info
                    if (!masterRecords.isEmpty()) {
                        AdminApp master = masterRecords.get(0);
                        int mStart = master.getAppFromNo();
                        int mEnd = master.getAppToNo();

                        for (AppSeriesDTO dto : seriesList) {
                            // CRITICAL: If this series is 0-0 (zero balance), set master range to 0-0
                            if (dto.getStartNo() == 0 && dto.getEndNo() == 0 && dto.getAvailableCount() == 0) {
                                dto.setMasterStartNo(0);
                                dto.setMasterEndNo(0);
                                System.out.println("DEBUG: Series is 0-0, setting master range to 0-0 (PRO path)");
                            } else {
                                dto.setMasterStartNo(mStart);
                                dto.setMasterEndNo(mEnd);
                            }
                        }
                    }
                }
            }
            // Return BalanceTrack data or empty list for PRO
            return seriesList != null ? seriesList : new ArrayList<>();

        } else {
            // For Employee: Check BalanceTrack first, then fallback to AdminApp
            seriesList = balanceTrackRepository.findSeriesByEmpIdYearAndAmount(receiverId, academicYearId, amount);

            System.out.println("DEBUG getActiveSeriesForReceiver: receiverId=" + receiverId +
                    ", academicYearId=" + academicYearId + ", amount=" + amount +
                    ", BalanceTrack series count: " + (seriesList != null ? seriesList.size() : 0));
            if (seriesList != null && !seriesList.isEmpty()) {
                for (AppSeriesDTO dto : seriesList) {
                    System.out.println("  - BalanceTrack series: " + dto.getStartNo() + "-" + dto.getEndNo() +
                            ", availableCount=" + dto.getAvailableCount());
                }
            }

            // 2. If BalanceTrack has data, enrich with master info and return
            if (seriesList != null && !seriesList.isEmpty()) {
                // CRITICAL: If BalanceTrack shows 0-0 (zero balance), set master range to 0-0
                // as well
                // Don't fetch from AdminApp/Distribution when there are no available apps
                boolean allZeroBalance = true;
                for (AppSeriesDTO dto : seriesList) {
                    if (dto.getStartNo() != 0 || dto.getEndNo() != 0 || dto.getAvailableCount() != 0) {
                        allZeroBalance = false;
                        break;
                    }
                }

                if (allZeroBalance) {
                    // All series are 0-0, set master range to 0-0 for all
                    System.out.println(
                            "DEBUG getActiveSeriesForReceiver: All BalanceTrack records are 0-0, setting master range to 0-0");
                    for (AppSeriesDTO dto : seriesList) {
                        dto.setMasterStartNo(0);
                        dto.setMasterEndNo(0);
                    }
                    return seriesList;
                }

                Integer mStart = null;
                Integer mEnd = null;

                // STEP 1: Check AdminApp first (only for Admins/CO)
                List<AdminApp> masterRecords = adminAppRepository.findMasterRecordByYearAndAmountAndEmployee(
                        receiverId, academicYearId, amount);

                System.out.println("DEBUG getActiveSeriesForReceiver: AdminApp master records found: " +
                        (masterRecords != null ? masterRecords.size() : 0));

                if (!masterRecords.isEmpty()) {
                    // Admin/CO: Get master from AdminApp table
                    AdminApp master = masterRecords.get(0);
                    mStart = master.getAppFromNo();
                    mEnd = master.getAppToNo();

                    if (mStart == null || mEnd == null) {
                        System.out.println("WARNING: AdminApp master record found for empId=" + receiverId +
                                ", yearId=" + academicYearId + ", amount=" + amount +
                                " but appFromNo or appToNo is null. appFromNo=" + mStart + ", appToNo=" + mEnd);
                        mStart = null;
                        mEnd = null;
                    } else {
                        System.out.println("INFO: Admin/CO employee - Master range from AdminApp: " +
                                mStart + " to " + mEnd + " (receiverId=" + receiverId + ")");
                    }
                }

                // STEP 2: If AdminApp not found, get from Distribution table (for Zone/DGM
                // level)
                // Zone/DGM employees don't have AdminApp records, so match each series to its
                // distribution
                if (mStart == null || mEnd == null) {
                    System.out.println(
                            "DEBUG getActiveSeriesForReceiver: AdminApp not found, checking Distribution table for receiverId="
                                    + receiverId);
                    // Get ALL distributions (including inactive) to find original distribution
                    // before split
                    // Original distributions are marked inactive when split, but we need them for
                    // master range
                    List<Distribution> receivedDistributions = distributionRepository
                            .findAllByIssuedToEmpIdAndAmountIncludingInactive(
                                    receiverId, academicYearId, amount);

                    System.out.println("DEBUG getActiveSeriesForReceiver: Distribution records found: " +
                            (receivedDistributions != null ? receivedDistributions.size() : 0));

                    if (!receivedDistributions.isEmpty()) {
                        // For each series, find the ORIGINAL distribution that contains this series
                        // range
                        // (Not the remainder - the original distribution before it was split)
                        for (AppSeriesDTO dto : seriesList) {
                            // CRITICAL: If this series is 0-0 (zero balance), set master range to 0-0 and
                            // skip
                            if (dto.getStartNo() == 0 && dto.getEndNo() == 0 && dto.getAvailableCount() == 0) {
                                dto.setMasterStartNo(0);
                                dto.setMasterEndNo(0);
                                System.out.println(
                                        "DEBUG: Series is 0-0, setting master range to 0-0 (skipping Distribution lookup)");
                                continue;
                            }

                            // Find ALL distributions that contain this series range
                            List<Distribution> containingDists = new ArrayList<>();
                            for (Distribution dist : receivedDistributions) {
                                // Check if the series range falls within this distribution
                                // Series: dto.startNo to dto.endNo
                                // Distribution: dist.appStartNo to dist.appEndNo
                                if (dto.getStartNo() >= dist.getAppStartNo() && dto.getEndNo() <= dist.getAppEndNo()
                                        && dist.getIsActive() == 1) {
                                    containingDists.add(dist);
                                    System.out.println("DEBUG: Series " + dto.getStartNo() + "-" + dto.getEndNo() +
                                            " is contained in Distribution " + dist.getAppStartNo() + "-"
                                            + dist.getAppEndNo() +
                                            " (distId=" + dist.getAppDistributionId() + ", isActive="
                                            + dist.getIsActive() +
                                            ", range=" + (dist.getAppEndNo() - dist.getAppStartNo()) + ")");
                                }
                            }

                            System.out.println(
                                    "DEBUG: Found " + containingDists.size() + " distributions containing series " +
                                            dto.getStartNo() + "-" + dto.getEndNo());

                            Distribution matchingDist = null;
                            if (!containingDists.isEmpty()) {
                                // Among all distributions that contain this series, pick the ORIGINAL one
                                // Strategy: Find the one with the WIDEST range (largest end - start)
                                // Original distributions have wider ranges, remainders are smaller
                                // If ranges are equal, pick the one with LOWEST ID (earliest created)
                                matchingDist = containingDists.stream()
                                        .max((d1, d2) -> {
                                            // First compare by range width (end - start)
                                            int range1 = d1.getAppEndNo() - d1.getAppStartNo();
                                            int range2 = d2.getAppEndNo() - d2.getAppStartNo();
                                            int rangeCompare = Integer.compare(range1, range2);
                                            if (rangeCompare != 0) {
                                                return rangeCompare; // Wider range wins
                                            }
                                            // If ranges are equal, pick lower ID (earliest)
                                            int id1 = d1.getAppDistributionId() != null ? d1.getAppDistributionId()
                                                    : Integer.MAX_VALUE;
                                            int id2 = d2.getAppDistributionId() != null ? d2.getAppDistributionId()
                                                    : Integer.MAX_VALUE;
                                            return Integer.compare(id2, id1); // Lower ID wins (reverse compare)
                                        })
                                        .orElse(null);
                            }

                            if (matchingDist != null) {
                                // Use the ORIGINAL distribution's range as master range for this series
                                dto.setMasterStartNo(matchingDist.getAppStartNo());
                                dto.setMasterEndNo(matchingDist.getAppEndNo());
                                System.out.println("INFO: Series " + dto.getStartNo() + "-" + dto.getEndNo() +
                                        " matched to ORIGINAL Distribution " + matchingDist.getAppStartNo() + "-"
                                        + matchingDist.getAppEndNo() +
                                        " (distId=" + matchingDist.getAppDistributionId() + ")");
                            } else {
                                // If no match found, use the first distribution as fallback
                                Distribution firstDist = receivedDistributions.get(0);
                                dto.setMasterStartNo(firstDist.getAppStartNo());
                                dto.setMasterEndNo(firstDist.getAppEndNo());
                                System.out.println("WARNING: No matching distribution found for series "
                                        + dto.getStartNo() + "-" + dto.getEndNo() +
                                        ", using first distribution as fallback: " + firstDist.getAppStartNo() + "-"
                                        + firstDist.getAppEndNo());
                            }
                        }
                    } else {
                        System.out.println("WARNING: No distributions found for receiverId=" + receiverId +
                                ", academicYearId=" + academicYearId + ", amount=" + amount);
                        // If no distributions found and series is 0-0, set master range to 0-0
                        for (AppSeriesDTO dto : seriesList) {
                            if (dto.getStartNo() == 0 && dto.getEndNo() == 0 && dto.getAvailableCount() == 0) {
                                dto.setMasterStartNo(0);
                                dto.setMasterEndNo(0);
                                System.out.println(
                                        "DEBUG: Series is 0-0, setting master range to 0-0 (no distributions found)");
                            }
                        }
                    }
                } else {
                    // Admin/CO: Use same master range for all series (except 0-0 series)
                    for (AppSeriesDTO dto : seriesList) {
                        // CRITICAL: If this series is 0-0 (zero balance), set master range to 0-0
                        if (dto.getStartNo() == 0 && dto.getEndNo() == 0 && dto.getAvailableCount() == 0) {
                            dto.setMasterStartNo(0);
                            dto.setMasterEndNo(0);
                            System.out.println("DEBUG: Series is 0-0, setting master range to 0-0 (Admin/CO path)");
                        } else {
                            dto.setMasterStartNo(mStart);
                            dto.setMasterEndNo(mEnd);
                        }
                    }
                }

                // Log final result
                System.out.println("DEBUG getActiveSeriesForReceiver: Final series list with master ranges:");
                for (AppSeriesDTO dto : seriesList) {
                    String source = mStart != null ? "AdminApp" : "Distribution";
                    System.out.println("  - Series: " + dto.getStartNo() + "-" + dto.getEndNo() +
                            " (available=" + dto.getAvailableCount() +
                            "), Master: " + dto.getMasterStartNo() + "-" + dto.getMasterEndNo() +
                            " (source: " + source + ")");
                }

                return seriesList;
            }

            // 3. If BalanceTrack is empty, fetch from AdminApp table (for employee)
            List<AdminApp> adminAppRecords = adminAppRepository.findAllByEmpAndYearAndAmount(
                    receiverId, academicYearId, amount);

            // 4. Convert AdminApp records to AppSeriesDTO format
            List<AppSeriesDTO> adminAppSeriesList = new ArrayList<>();
            if (adminAppRecords != null && !adminAppRecords.isEmpty()) {
                for (AdminApp adminApp : adminAppRecords) {
                    if (adminApp.getAppFromNo() != null && adminApp.getAppToNo() != null) {
                        String displaySeries = adminApp.getAppFromNo() + " - " + adminApp.getAppToNo();
                        int availableCount = adminApp.getTotalApp() != null ? adminApp.getTotalApp() : 0;

                        AppSeriesDTO dto = new AppSeriesDTO(
                                displaySeries,
                                adminApp.getAppFromNo(),
                                adminApp.getAppToNo(),
                                availableCount);

                        // Set master info (same as start/end for AdminApp)
                        dto.setMasterStartNo(adminApp.getAppFromNo());
                        dto.setMasterEndNo(adminApp.getAppToNo());

                        adminAppSeriesList.add(dto);
                    }
                }
            }

            return adminAppSeriesList;
        }
    }

    public Integer getDistributionIdBySeries(int receiverId, int start, int end, Double amount, boolean isPro) {
        if (isPro) {
            return distributionRepository.findIdByProAndRange(receiverId, start, end, amount)
                    .orElseThrow(() -> new RuntimeException("No Active Distribution found for this PRO range."));
        } else {
            return distributionRepository.findIdByEmpAndRange(receiverId, start, end, amount)
                    .orElseThrow(() -> new RuntimeException("No Active Distribution found for this Employee range."));
        }
    }

    // Generic helper to find the highest priority Role ID for ANY employee (Issuer
    // or Receiver)
    private int getRoleTypeIdByEmpId(int empId) {
        List<UserAdminView> userRoles = userAdminViewRepository.findRolesByEmpId(empId);

        if (userRoles.isEmpty()) {
            // If the receiver has no role, they might be a basic employee.
            // You might want a default ID (e.g., 4) or throw an error.
            // For DGM Service, we expect them to be DGM (3).
            throw new RuntimeException("No valid roles found for Employee ID: " + empId);
        }

        int highestPriorityTypeId = Integer.MAX_VALUE;
        for (UserAdminView userView : userRoles) {
            String roleName = userView.getRole_name().trim().toUpperCase();
            int currentTypeId = switch (roleName) {
                case "ADMIN" -> 1;
                case "ZONAL ACCOUNTANT" -> 2;
                case "DGM" -> 3;
                // Add "PRO" or "AGENT" -> 4 if needed
                default -> -1;
            };
            if (currentTypeId != -1 && currentTypeId < highestPriorityTypeId) {
                highestPriorityTypeId = currentTypeId;
            }
        }

        if (highestPriorityTypeId == Integer.MAX_VALUE) {
            // Fallback or Error. If DGM service, maybe default to 3?
            return 3; // Defaulting to DGM if role logic is strict
        }
        return highestPriorityTypeId;
    }

    private int getIssuedTypeByUserId(int userId) {
        List<UserAdminView> userRoles = userAdminViewRepository.findRolesByEmpId(userId);
        if (userRoles.isEmpty())
            throw new RuntimeException("No roles found for ID: " + userId);

        int highestPriorityTypeId = Integer.MAX_VALUE;
        for (UserAdminView userView : userRoles) {
            String roleName = userView.getRole_name().trim().toUpperCase();
            int currentTypeId = switch (roleName) {
                case "ADMIN" -> 1;
                case "ZONAL ACCOUNTANT" -> 2;
                case "DGM" -> 3;
                default -> -1;
            };
            if (currentTypeId != -1 && currentTypeId < highestPriorityTypeId) {
                highestPriorityTypeId = currentTypeId;
            }
        }
        return highestPriorityTypeId;
    }

    @Transactional
    public synchronized void submitForm(@NonNull FormSubmissionDTO formDto) {
        int issuerUserId = formDto.getUserId();
        int receiverEmpId = formDto.getDgmEmployeeId();

        // NEW VALIDATION: Check if sender actually owns the requested application range
        // and amount
        validateSenderHasAvailableRange(formDto);

        // Validate Receiver is Active
        com.application.entity.Employee receiverEmp = employeeRepository.findById(receiverEmpId)
                .orElseThrow(() -> new RuntimeException("Receiver Employee not found"));

        if (receiverEmp.getIsActive() != 1) {
            throw new RuntimeException("Transaction Failed: The selected Receiver is Inactive.");
        }

        // 1. AUTO-DETECT TYPES (Backend Logic)
        int issuedById = getRoleTypeIdByEmpId(issuerUserId); // Who is sending?
        int issuedToId = getRoleTypeIdByEmpId(receiverEmpId); // Who is receiving?

        // 2. Check Overlaps
        int startNo = Integer.parseInt(formDto.getApplicationNoFrom());
        int endNo = Integer.parseInt(formDto.getApplicationNoTo());
        List<Distribution> overlappingDists = distributionRepository.findOverlappingDistributions(
                formDto.getAcademicYearId(), startNo, endNo);

        if (!overlappingDists.isEmpty()) {
            handleOverlappingDistributions(overlappingDists, formDto);
        }

        // 3. Create & Map (Pass BOTH types now)
        Distribution distribution = new Distribution();
        mapDtoToDistribution(distribution, formDto, issuedById, issuedToId);

        distribution.setIssued_to_emp_id(receiverEmpId);
        distribution.setIssued_to_pro_id(null);

        // --- REMAINDER CREATION LOGIC DISABLED FOR POST ---
        // DISABLED: Remainder creation should only happen during PUT (update)
        // operations, not POST (create)
        // When Zone distributes to DGM via POST, the parent distribution (Admin→Zone)
        // remains unchanged
        // The original 100 count stays as-is. Remainders are only created when Admin
        // updates the distribution.
        //
        // Original logic commented out:
        // List<Distribution> parentCandidates =
        // distributionRepository.findParentContainingRange(
        // issuerUserId, formDto.getAcademicYearId(), formDto.getApplication_Amount(),
        // startNo, endNo);
        // Optional<Distribution> parentOpt = parentCandidates.stream().findFirst();
        // if (parentOpt.isPresent()) {
        // Distribution parent = parentOpt.get();
        // parent.setIsActive(0);
        // // Create remainders...
        // }
        // --- REMAINDER CREATION LOGIC DISABLED FOR POST ---

        // 4. Save & Flush
        System.out.println("=== DISTRIBUTION SAVE (NEW) ===");
        System.out.println("Operation: CREATE NEW DISTRIBUTION");
        System.out.println("Range: " + distribution.getAppStartNo() + " - " + distribution.getAppEndNo());
        System.out.println("Receiver EmpId: " + distribution.getIssued_to_emp_id());
        System.out.println("Receiver ProId: " + distribution.getIssued_to_pro_id());
        System.out.println("Amount: " + distribution.getAmount());
        System.out.println("Created By: " + distribution.getCreated_by());
        System.out.println("Academic Year: " + distribution.getAcademicYear().getAcdcYearId());
        Distribution savedDist = distributionRepository.saveAndFlush(distribution);
        System.out.println("Saved Distribution ID: " + savedDist.getAppDistributionId());
        System.out.println("=================================");

        // CRITICAL: Flush any pending remainders created in
        // handleOverlappingDistributions
        // This ensures they are visible when rebuilding the sender's balance
        distributionRepository.flush();

        // 5. Recalculate Balances
        int stateId = savedDist.getState().getStateId();
        Float amount = formDto.getApplication_Amount();

        // CRITICAL: Before recalculating balance, check if Admin is redistributing
        // reverted apps
        // If so, remove or reduce the reverted balance track records that are being
        // redistributed
        Optional<AdminApp> adminApp = adminAppRepository.findByEmpAndYearAndAmount(
                issuerUserId, formDto.getAcademicYearId(), amount);
        if (adminApp.isPresent() && issuedById == 1) {
            // Admin is redistributing - check for reverted balance track records
            List<BalanceTrack> allBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                    formDto.getAcademicYearId(), issuerUserId, amount);

            // Find the main record (widest range) to exclude it from reverted records check
            BalanceTrack mainRecord = null;
            int maxRange = -1;
            for (BalanceTrack bt : allBalances) {
                Integer from = bt.getAppFrom();
                Integer to = bt.getAppTo();
                if (from != null && to != null && from > 0 && to > 0) {
                    int range = to - from;
                    if (range > maxRange) {
                        maxRange = range;
                        mainRecord = bt;
                    }
                }
            }

            int distStart = savedDist.getAppStartNo();
            int distEnd = savedDist.getAppEndNo();

            for (BalanceTrack revertedBalance : allBalances) {
                // Skip the main record - only process reverted records (smaller ranges)
                if (mainRecord != null && revertedBalance.getAppBalanceTrkId() == mainRecord.getAppBalanceTrkId()) {
                    continue;
                }

                Integer revertedFrom = revertedBalance.getAppFrom();
                Integer revertedTo = revertedBalance.getAppTo();

                // Check if this reverted balance track record overlaps with the distributed
                // range
                if (revertedFrom != null && revertedTo != null && revertedFrom > 0 && revertedTo > 0) {
                    boolean overlaps = (revertedFrom <= distEnd && revertedTo >= distStart);

                    if (overlaps) {
                        // Calculate overlap
                        int overlapStart = Math.max(revertedFrom, distStart);
                        int overlapEnd = Math.min(revertedTo, distEnd);
                        int overlapCount = overlapEnd - overlapStart + 1;
                        int revertedCount = revertedTo - revertedFrom + 1;

                        if (overlapCount == revertedCount) {
                            // Complete overlap - remove the reverted balance track record
                            System.out
                                    .println("=== REMOVING REVERTED BALANCE TRACK (COMPLETE OVERLAP) - DgmService ===");
                            System.out.println("Reverted Balance Track ID: " + revertedBalance.getAppBalanceTrkId());
                            System.out.println("Range: " + revertedFrom + "-" + revertedTo);
                            System.out.println("Distributed Range: " + distStart + "-" + distEnd);
                            System.out.println("Removing reverted record - apps are being redistributed");
                            revertedBalance.setIsActive(0);
                            balanceTrackRepository.saveAndFlush(revertedBalance);
                            System.out.println("============================================================");
                        } else {
                            // Partial overlap - reduce the reverted balance track record
                            System.out
                                    .println("=== REDUCING REVERTED BALANCE TRACK (PARTIAL OVERLAP) - DgmService ===");
                            System.out.println("Reverted Balance Track ID: " + revertedBalance.getAppBalanceTrkId());
                            System.out.println("Original Range: " + revertedFrom + "-" + revertedTo);
                            System.out.println("Distributed Range: " + distStart + "-" + distEnd);
                            System.out.println(
                                    "Overlap: " + overlapStart + "-" + overlapEnd + " (" + overlapCount + " apps)");

                            // Calculate remaining ranges
                            java.util.List<int[]> remainingRanges = new java.util.ArrayList<>();
                            if (revertedFrom < overlapStart) {
                                remainingRanges.add(new int[] { revertedFrom, overlapStart - 1 });
                            }
                            if (revertedTo > overlapEnd) {
                                remainingRanges.add(new int[] { overlapEnd + 1, revertedTo });
                            }

                            if (remainingRanges.isEmpty()) {
                                // No remaining range - inactivate
                                revertedBalance.setIsActive(0);
                                System.out.println("No remaining range - inactivating reverted record");
                            } else if (remainingRanges.size() == 1) {
                                // Single remaining range - update the record
                                revertedBalance.setAppFrom(remainingRanges.get(0)[0]);
                                revertedBalance.setAppTo(remainingRanges.get(0)[1]);
                                revertedBalance
                                        .setAppAvblCnt(remainingRanges.get(0)[1] - remainingRanges.get(0)[0] + 1);
                                System.out.println("Updated reverted record to: " + remainingRanges.get(0)[0] + "-"
                                        + remainingRanges.get(0)[1]);
                            } else {
                                // Multiple remaining ranges - inactivate original and create new records
                                revertedBalance.setIsActive(0);
                                for (int[] range : remainingRanges) {
                                    BalanceTrack newReverted = createNewBalanceTrack(issuerUserId,
                                            formDto.getAcademicYearId(), issuedById, issuerUserId);
                                    newReverted.setAmount(amount);
                                    newReverted.setAppFrom(range[0]);
                                    newReverted.setAppTo(range[1]);
                                    newReverted.setAppAvblCnt(range[1] - range[0] + 1);
                                    balanceTrackRepository.save(newReverted);
                                    System.out.println("Created new reverted record: " + range[0] + "-" + range[1]);
                                }
                            }
                            balanceTrackRepository.saveAndFlush(revertedBalance);
                            System.out.println("============================================================");
                        }
                    }
                }
            }

            // CRITICAL: Flush balance track changes BEFORE recalculating
            // This ensures inactivated reverted records are not counted in the
            // recalculation
            balanceTrackRepository.flush();
        }

        // A. Update Issuer (Sender) - CRITICAL: Always recalculate sender's balance
        System.out.println("DEBUG DGM: Recalculating sender balance for issuer: " + issuerUserId);
        recalculateBalanceForEmployee(issuerUserId, formDto.getAcademicYearId(), stateId, issuedById, issuerUserId,
                amount);

        // CRITICAL: Flush balance updates to ensure they're persisted
        balanceTrackRepository.flush();

        // B. Update Receiver (Pass the calculated issuedToId)
        addStockToReceiver(savedDist, formDto.getAcademicYearId(), issuedToId, issuerUserId, amount);
    }

    @Transactional
    public void updateForm(@NonNull Integer distributionId, @NonNull FormSubmissionDTO formDto) {

        // 1. Fetch Existing Record
        Distribution existingDistribution = distributionRepository.findById(distributionId)
                .orElseThrow(() -> new RuntimeException("Distribution record not found with ID: " + distributionId));

        // 2. Extract Immutable Data (Preserve Amount & State!)
        Float originalAmount = existingDistribution.getAmount();
        int issuerId = formDto.getUserId();
        int academicYearId = formDto.getAcademicYearId();
        int stateId = existingDistribution.getState() != null ? existingDistribution.getState().getStateId() : 0;
        if (stateId == 0) {
            throw new RuntimeException("State information is missing for distribution ID: " + distributionId);
        }

        // 3. Identify Changes
        Integer oldReceiverId = existingDistribution.getIssued_to_emp_id();
        int newReceiverId = formDto.getDgmEmployeeId();
        boolean isRecipientChanging = oldReceiverId != newReceiverId;

        // Get campus IDs for validation
        // IMPORTANT: Use campus from distribution/formDto, NOT from employee's campus
        Integer oldCampusId = existingDistribution.getCampus() != null ? existingDistribution.getCampus().getCampusId()
                : null;

        // Get new campus ID from the form (this is the campus being selected in the
        // update)
        Integer newCampusId = formDto.getCampusId() > 0 ? formDto.getCampusId() : null;

        // 3a. CHECK FOR TAKE-BACK SCENARIO
        // Take-back happens in two cases:
        // 1. If newReceiverId matches the original issuer
        // (existingDistribution.getCreated_by())
        // 2. If newReceiverId matches the current holder AND same campus - return to
        // original creator
        Integer originalIssuerId = existingDistribution.getCreated_by();
        boolean isTakeBackToCreator = (newReceiverId == originalIssuerId);
        boolean isSameReceiverUpdate = (oldReceiverId != null && oldReceiverId == newReceiverId &&
                newCampusId != null && oldCampusId != null &&
                newCampusId.equals(oldCampusId));
        boolean isTakeBack = isTakeBackToCreator || isSameReceiverUpdate;

        if (isTakeBack) {
            System.out.println("=== TAKE-BACK SCENARIO DETECTED - DgmService ===");
            if (isTakeBackToCreator) {
                System.out.println("Type: TAKE-BACK TO ORIGINAL CREATOR");
                System.out.println("Original Issuer (taking back to): " + originalIssuerId);
            } else if (isSameReceiverUpdate) {
                System.out.println("Type: SAME RECEIVER UPDATE - RETURNING TO ORIGINAL CREATOR");
                System.out.println("Current Holder (same as new receiver): " + oldReceiverId);
                System.out.println("Same Campus: " + oldCampusId);
                System.out.println("Returning to Original Creator: " + originalIssuerId);
            }
            System.out.println("Current Holder (giving back from): " + oldReceiverId);
            System.out.println(
                    "Range: " + existingDistribution.getAppStartNo() + " - " + existingDistribution.getAppEndNo());
            System.out.println("Amount: " + originalAmount);

            // Validate: Only the original issuer can take back (for direct take-back)
            if (isTakeBackToCreator && issuerId != originalIssuerId) {
                throw new RuntimeException("Take-back denied: Only the original issuer can take back applications. " +
                        "Original issuer ID: " + originalIssuerId + ", Current user ID: " + issuerId);
            }

            // Validate: Check if range is valid (should not exceed what was originally
            // distributed)
            int rawRequestedStart = Integer.parseInt(formDto.getApplicationNoFrom());
            int rawRequestedEnd = Integer.parseInt(formDto.getApplicationNoTo());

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

            // TAKE-BACK LOGIC: Check for sub-distributions (DGM→Campus) and combine counts
            // If DGM has distributed to Campus, update DGM's distribution to show combined
            // total

            // Check if current holder (DGM) has distributed to Campus within the DGM's
            // distribution range
            List<Distribution> allCampusDistributions = new java.util.ArrayList<>();
            if (oldReceiverId != null && existingDistribution.getIssuedToType() != null &&
                    existingDistribution.getIssuedToType().getAppIssuedId() == 3) { // DGM type
                // Find ALL sub-distributions (DGM→Campus) that fall within the DGM's
                // distribution range
                // Use the DGM's full distribution range, not just the take-back range
                allCampusDistributions = distributionRepository.findSubDistributionsInRange(
                        oldReceiverId,
                        existingDistribution.getAcademicYear().getAcdcYearId(),
                        originalAmount,
                        existingStart, // Use DGM's full range
                        existingEnd); // Use DGM's full range

                // Filter to only Campus distributions (Type 4) within DGM's range
                allCampusDistributions = allCampusDistributions.stream()
                        .filter(sub -> sub.getIssuedToType() != null &&
                                sub.getIssuedToType().getAppIssuedId() == 4 && // Campus type
                                sub.getAppStartNo() >= existingStart &&
                                sub.getAppEndNo() <= existingEnd)
                        .collect(java.util.stream.Collectors.toList());
            }

            // If there are Campus distributions, update DGM's distribution to show new
            // combined total
            if (!allCampusDistributions.isEmpty()) {
                System.out.println(
                        "=== TAKE-BACK: Found " + allCampusDistributions.size() + " Campus sub-distribution(s) ===");

                int dgmStart = (int) existingDistribution.getAppStartNo();
                int dgmEnd = (int) existingDistribution.getAppEndNo();

                // Calculate remaining DGM range after take-back
                java.util.List<int[]> remainingDgmRanges = new java.util.ArrayList<>();

                // Portion BEFORE take-back range
                // Exclude requestedStart from remainder (take-back starts at requestedStart)
                if (dgmStart < requestedStart) {
                    remainingDgmRanges.add(new int[] { dgmStart, requestedStart - 1 });
                }

                // Portion AFTER take-back range
                if (dgmEnd > requestedEnd) {
                    remainingDgmRanges.add(new int[] { requestedEnd + 1, dgmEnd });
                }

                // Calculate remaining DGM apps count
                int remainingDgmCount = 0;
                for (int[] range : remainingDgmRanges) {
                    remainingDgmCount += (range[1] - range[0] + 1);
                }

                // Find Campus distributions that are NOT in the take-back range (still active)
                int activeCampusCount = 0;
                java.util.List<Distribution> campusToInactivate = new java.util.ArrayList<>();

                for (Distribution campusDist : allCampusDistributions) {
                    int campusStart = (int) campusDist.getAppStartNo();
                    int campusEnd = (int) campusDist.getAppEndNo();

                    // Check if Campus range overlaps with take-back range
                    boolean overlapsWithTakeBack = campusStart <= requestedEnd && campusEnd >= requestedStart;

                    if (overlapsWithTakeBack) {
                        // Campus distribution overlaps with take-back - will be inactivated
                        campusToInactivate.add(campusDist);
                        System.out.println("  Campus Distribution ID: " + campusDist.getAppDistributionId() +
                                ", Range: " + campusStart + "-" + campusEnd +
                                " overlaps with take-back range - will be inactivated");
                    } else {
                        // Campus distribution is NOT in take-back range - remains active
                        activeCampusCount += campusDist.getTotalAppCount();
                        System.out.println("  Campus Distribution ID: " + campusDist.getAppDistributionId() +
                                ", Range: " + campusStart + "-" + campusEnd +
                                ", Count: " + campusDist.getTotalAppCount() +
                                " - remains active (not in take-back range)");
                    }
                }

                // DGM distribution should only show what DGM holds, not what Campus holds
                // The "combined total" was incorrectly including Campus apps, causing
                // double-counting
                // DGM distribution total = only remaining DGM apps (Campus apps are tracked
                // separately)
                int newCombinedTotal = remainingDgmCount;

                // Check if remaining DGM range is contiguous (single range)
                boolean isContiguousRemainder = remainingDgmRanges.size() == 1;

                if (isContiguousRemainder && remainingDgmCount > 0) {
                    // Single contiguous remaining range - update original DGM distribution
                    int newDgmStart = remainingDgmRanges.get(0)[0];
                    int newDgmEnd = remainingDgmRanges.get(0)[1];

                    System.out.println("=== UPDATING DGM DISTRIBUTION - DgmService ===");
                    System.out.println("DGM Distribution ID: " + existingDistribution.getAppDistributionId());
                    System.out.println("Original Range: " + dgmStart + "-" + dgmEnd);
                    System.out.println("Take-Back Range: " + requestedStart + "-" + requestedEnd);
                    System.out.println("Remaining DGM Apps: " + remainingDgmCount);
                    System.out.println("Active Campus Apps: " + activeCampusCount
                            + " (tracked separately, not included in DGM total)");
                    System.out.println(
                            "New DGM Total: " + newCombinedTotal + " (only remaining DGM apps, excluding Campus)");
                    System.out.println("New DGM Range: " + newDgmStart + "-" + newDgmEnd);

                    // Update DGM's original distribution to show remaining DGM apps only
                    // Note: Campus apps are tracked in separate Campus distributions, not included
                    // here
                    existingDistribution.setAppStartNo(newDgmStart);
                    existingDistribution.setAppEndNo(newDgmEnd);
                    existingDistribution.setTotalAppCount(newCombinedTotal);
                    existingDistribution.setIsActive(1); // Keep active
                    existingDistribution.setIssueDate(LocalDateTime.now());
                    distributionRepository.saveAndFlush(existingDistribution);
                    System.out.println("✅ DGM Distribution updated with remaining DGM apps: " + newCombinedTotal);
                    System.out.println("=====================================================");
                } else if (remainingDgmCount > 0) {
                    // Non-contiguous remaining ranges - inactivate original and create remainders
                    System.out.println("=== INACTIVATING DGM DISTRIBUTION (NON-CONTIGUOUS REMAINDER) - DgmService ===");
                    System.out.println("DGM Distribution ID: " + existingDistribution.getAppDistributionId());
                    System.out.println(
                            "Remaining ranges are non-contiguous - will create separate remainder distributions");
                    existingDistribution.setIsActive(0);
                    existingDistribution.setIssueDate(LocalDateTime.now());
                    distributionRepository.saveAndFlush(existingDistribution);
                    System.out.println("DGM Distribution inactivated - creating remainder distributions for DGM");

                    // Create remainder distributions for each non-contiguous remaining range
                    // These represent the apps that DGM still holds (not with Campus, not taken
                    // back)
                    for (int[] range : remainingDgmRanges) {
                        Distribution dgmRemainder = new Distribution();
                        dgmRemainder.setAcademicYear(existingDistribution.getAcademicYear());
                        dgmRemainder.setState(existingDistribution.getState());
                        dgmRemainder.setCity(existingDistribution.getCity());
                        dgmRemainder.setZone(existingDistribution.getZone());
                        dgmRemainder.setDistrict(existingDistribution.getDistrict());
                        dgmRemainder.setCampus(existingDistribution.getCampus());
                        dgmRemainder.setIssuedByType(existingDistribution.getIssuedByType());
                        dgmRemainder.setIssuedToType(existingDistribution.getIssuedToType());
                        dgmRemainder.setCreated_by(existingDistribution.getCreated_by()); // Original creator
                                                                                          // (Zone/Admin)
                        dgmRemainder.setIssueDate(LocalDateTime.now());
                        dgmRemainder.setAmount(existingDistribution.getAmount());
                        dgmRemainder.setIssued_to_emp_id(oldReceiverId); // DGM (current holder)
                        dgmRemainder.setIssued_to_pro_id(null);
                        dgmRemainder.setAppStartNo(range[0]);
                        dgmRemainder.setAppEndNo(range[1]);
                        dgmRemainder.setTotalAppCount(range[1] - range[0] + 1);
                        dgmRemainder.setIsActive(1); // Active - DGM still holds these apps

                        System.out.println("=== CREATING DGM REMAINDER DISTRIBUTION - DgmService ===");
                        System.out.println("Remainder Range: " + range[0] + " - " + range[1]);
                        System.out.println("Total Count: " + dgmRemainder.getTotalAppCount() + " apps");
                        System.out.println(
                                "Receiver EmpId: " + dgmRemainder.getIssued_to_emp_id() + " (DGM - stays with DGM)");
                        System.out.println("Created By: " + dgmRemainder.getCreated_by() + " (original creator)");
                        distributionRepository.saveAndFlush(dgmRemainder);
                        System.out.println("DGM Remainder Distribution ID: " + dgmRemainder.getAppDistributionId());
                        System.out.println("============================================================");
                    }
                    System.out.println("=====================================================");
                } else {
                    // No remaining DGM range - all was taken back
                    System.out.println("=== INACTIVATING DGM DISTRIBUTION (ALL TAKEN BACK) - DgmService ===");
                    System.out.println("DGM Distribution ID: " + existingDistribution.getAppDistributionId());
                    System.out.println("All DGM apps were taken back - inactivating distribution");
                    existingDistribution.setIsActive(0);
                    existingDistribution.setIssueDate(LocalDateTime.now());
                    distributionRepository.saveAndFlush(existingDistribution);
                    System.out.println("DGM Distribution inactivated");
                    System.out.println("=====================================================");
                }

                // DO NOT CREATE NEW DISTRIBUTION RECORD - Only update BalanceTrack directly
                System.out
                        .println("=== TAKE-BACK: Updating BalanceTrack only (NO Distribution record) - DgmService ===");
                System.out.println("Range: " + requestedStart + " - " + requestedEnd);
                System.out.println("Count: " + (requestedEnd - requestedStart + 1) + " apps");
                System.out.println("Receiver (Zone): " + originalIssuerId);
                System.out.println("NOTE: BalanceTrack will be updated during balance recalculation");
                System.out.println("===========================================================");

                // Inactivate only Campus distributions that overlap with take-back range
                for (Distribution campusDist : campusToInactivate) {
                    System.out
                            .println("=== INACTIVATING CAMPUS DISTRIBUTION (OVERLAPS WITH TAKE-BACK) - DgmService ===");
                    System.out.println("Campus Distribution ID: " + campusDist.getAppDistributionId());
                    System.out.println("Range: " + campusDist.getAppStartNo() + "-" + campusDist.getAppEndNo());

                    // CRITICAL: Before inactivating Campus distribution, check for Campus
                    // sub-distributions
                    // (Campus → PRO or Campus → another Campus) and handle them
                    Integer campusEmpId = campusDist.getIssued_to_emp_id();
                    if (campusEmpId != null) {
                        // Find all sub-distributions from this Campus (Campus → PRO, Campus → another
                        // Campus)
                        List<Distribution> campusSubDistributions = distributionRepository.findSubDistributionsInRange(
                                campusEmpId,
                                existingDistribution.getAcademicYear().getAcdcYearId(),
                                existingDistribution.getAmount(),
                                (int) campusDist.getAppStartNo(),
                                (int) campusDist.getAppEndNo());

                        if (!campusSubDistributions.isEmpty()) {
                            System.out.println(
                                    "  Found " + campusSubDistributions.size() + " Campus sub-distribution(s)");
                            for (Distribution campusSubDist : campusSubDistributions) {
                                int subStart = (int) campusSubDist.getAppStartNo();
                                int subEnd = (int) campusSubDist.getAppEndNo();

                                // Check if Campus sub-distribution overlaps with take-back range
                                boolean subOverlapsWithTakeBack = subStart <= requestedEnd && subEnd >= requestedStart;

                                if (subOverlapsWithTakeBack) {
                                    // Campus sub-distribution overlaps with take-back - inactivate it
                                    System.out.println("    Inactivating Campus sub-distribution ID: " +
                                            campusSubDist.getAppDistributionId() +
                                            ", Range: " + subStart + "-" + subEnd +
                                            " (overlaps with take-back range)");
                                    campusSubDist.setIsActive(0);
                                    campusSubDist.setIssueDate(LocalDateTime.now());
                                    distributionRepository.saveAndFlush(campusSubDist);
                                } else {
                                    // Campus sub-distribution does NOT overlap - keep it active
                                    System.out.println("    Keeping Campus sub-distribution ID: " +
                                            campusSubDist.getAppDistributionId() +
                                            ", Range: " + subStart + "-" + subEnd +
                                            " active (does not overlap with take-back range)");
                                }
                            }
                        }
                    }

                    campusDist.setIsActive(0);
                    campusDist.setIssueDate(LocalDateTime.now());
                    distributionRepository.saveAndFlush(campusDist);
                    System.out.println("Campus Distribution inactivated");
                    System.out.println("=======================================");
                }

                // CRITICAL: Also check Campus distributions that remain active for their
                // sub-distributions
                // These sub-distributions should remain visible in the distribution table
                for (Distribution campusDist : allCampusDistributions) {
                    if (!campusToInactivate.contains(campusDist)) {
                        // This Campus distribution remains active - check its sub-distributions
                        Integer campusEmpId = campusDist.getIssued_to_emp_id();
                        if (campusEmpId != null) {
                            List<Distribution> campusSubDistributions = distributionRepository
                                    .findSubDistributionsInRange(
                                            campusEmpId,
                                            existingDistribution.getAcademicYear().getAcdcYearId(),
                                            existingDistribution.getAmount(),
                                            (int) campusDist.getAppStartNo(),
                                            (int) campusDist.getAppEndNo());

                            if (!campusSubDistributions.isEmpty()) {
                                System.out.println("=== CAMPUS SUB-DISTRIBUTIONS (REMAIN ACTIVE) - DgmService ===");
                                System.out.println("Campus Distribution ID: " + campusDist.getAppDistributionId() +
                                        ", Range: " + campusDist.getAppStartNo() + "-" + campusDist.getAppEndNo());
                                System.out.println("  Found " + campusSubDistributions.size() +
                                        " active Campus sub-distribution(s) - these remain visible in distribution table");
                                for (Distribution campusSubDist : campusSubDistributions) {
                                    if (campusSubDist.getIsActive() == 1) {
                                        System.out.println("    - Campus Sub-Distribution ID: " +
                                                campusSubDist.getAppDistributionId() +
                                                ", Range: " + campusSubDist.getAppStartNo() + "-" +
                                                campusSubDist.getAppEndNo() +
                                                ", Issued To: " + campusSubDist.getIssued_to_emp_id() +
                                                " (remains active)");
                                    }
                                }
                                System.out.println("============================================================");
                            }
                        }
                    }
                }
            } else {
                // No sub-distributions, just inactivate the DGM distribution
                System.out.println("=== DISTRIBUTION TAKE-BACK (INACTIVATE) - DgmService ===");
                System.out.println("Operation: INACTIVATE DISTRIBUTION (TAKE-BACK)");
                System.out.println("Distribution ID: " + existingDistribution.getAppDistributionId());
                System.out.println(
                        "Range: " + existingDistribution.getAppStartNo() + " - " + existingDistribution.getAppEndNo());
                System.out.println("Returning to Original Issuer ID: " + originalIssuerId);
                existingDistribution.setIsActive(0);
                existingDistribution.setIssueDate(LocalDateTime.now());
                distributionRepository.saveAndFlush(existingDistribution);
                System.out.println("=====================================================");

                // DO NOT CREATE NEW DISTRIBUTION RECORD - Only update BalanceTrack directly
                System.out
                        .println("=== TAKE-BACK: Updating BalanceTrack only (NO Distribution record) - DgmService ===");
                System.out.println("Range: " + requestedStart + " - " + requestedEnd);
                System.out.println("Count: " + (requestedEnd - requestedStart + 1) + " apps");
                System.out.println("Receiver (Zone): " + originalIssuerId);
                System.out.println("NOTE: BalanceTrack will be updated during balance recalculation");
                System.out.println("===========================================================");
            }

            // Calculate what DGM still holds after take-back (including Campus
            // distributions)
            // This needs to be done before remainder creation
            int acYearForCalc = existingDistribution.getAcademicYear().getAcdcYearId();
            List<Distribution> dgmToCampusDistributionsForRemainder = new java.util.ArrayList<>();
            if (oldReceiverId != null) {
                dgmToCampusDistributionsForRemainder = distributionRepository.findSubDistributionsInRange(
                        oldReceiverId,
                        acYearForCalc,
                        originalAmount,
                        originalStart,
                        originalEnd);
                // Filter to only Campus distributions (Type 4)
                dgmToCampusDistributionsForRemainder = dgmToCampusDistributionsForRemainder.stream()
                        .filter(d -> d.getIssuedToType() != null &&
                                d.getIssuedToType().getAppIssuedId() == 4)
                        .collect(java.util.stream.Collectors.toList());
            }

            // CRITICAL: First, try to find and update the original Zone distribution record
            // This must be done BEFORE creating remainder to avoid double-counting
            // If Zone distribution is found and updated, we should NOT create a remainder
            int acYear = existingDistribution.getAcademicYear().getAcdcYearId();

            // Declare remainder ranges early so we can clear them if Zone distribution is
            // found
            java.util.List<int[]> remainderRangesBefore = new java.util.ArrayList<>(); // Stays with current holder
            java.util.List<int[]> remainderRangesAfter = new java.util.ArrayList<>(); // Goes back to creator

            // Find the Zone distribution record that was issued to DGM (oldReceiverId)
            // and contains the DGM's distribution range (Zone → DGM distribution)
            List<Distribution> zoneDistributions = distributionRepository.findByCreatedByAndYear(
                    originalIssuerId, acYear);
            Distribution originalZoneDist = null;
            for (Distribution zoneDist : zoneDistributions) {
                if (zoneDist.getIssued_to_emp_id() != null &&
                        zoneDist.getIssued_to_emp_id().equals(oldReceiverId) &&
                        zoneDist.getAmount() != null &&
                        Math.abs(zoneDist.getAmount() - originalAmount) < 0.01 &&
                        zoneDist.getAppStartNo() <= originalStart &&
                        zoneDist.getAppEndNo() >= originalEnd) {
                    originalZoneDist = zoneDist;
                    break;
                }
            }

            // CRITICAL: Also check for existing distributions ISSUED TO Zone
            // (originalIssuerId)
            // that contain the reverted range. If found, we should update that instead of
            // creating a new one.
            // Example: Admin (4532) → Zone (4008), 2710001-2710010 already exists.
            // When DGM reverts 2710001-2710004, we should update that existing
            // distribution,
            // not create a new remainder distribution.
            Distribution existingZoneDistribution = null;
            if (originalIssuerId != null) {
                List<Distribution> distributionsToZone = distributionRepository
                        .findActiveByIssuedToEmpIdAndAmountOrderByStart(
                                originalIssuerId, acYear, originalAmount);
                for (Distribution distToZone : distributionsToZone) {
                    // Check if this distribution contains the reverted range
                    if (distToZone.getAppStartNo() <= requestedStart &&
                            distToZone.getAppEndNo() >= requestedEnd) {
                        existingZoneDistribution = distToZone;
                        System.out.println("✅ Found existing distribution TO Zone " + originalIssuerId +
                                " (ID: " + distToZone.getAppDistributionId() +
                                ", Range: " + distToZone.getAppStartNo() + "-" + distToZone.getAppEndNo() +
                                ") that contains reverted range " + requestedStart + "-" + requestedEnd);
                        System.out.println("   Will update this distribution instead of creating a new remainder");
                        break;
                    }
                }
            }

            // Calculate what DGM still holds after take-back
            // This includes: original range - take-back range
            // First, find what DGM distributed to Campus within the original range
            List<Distribution> dgmToCampusDistributions = new java.util.ArrayList<>();
            if (oldReceiverId != null) {
                dgmToCampusDistributions = distributionRepository.findSubDistributionsInRange(
                        oldReceiverId,
                        acYear,
                        originalAmount,
                        originalStart,
                        originalEnd);
                // Filter to only Campus distributions (Type 4)
                dgmToCampusDistributions = dgmToCampusDistributions.stream()
                        .filter(d -> d.getIssuedToType() != null &&
                                d.getIssuedToType().getAppIssuedId() == 4)
                        .collect(java.util.stream.Collectors.toList());
            }

            // Calculate remaining range for Zone distribution
            // CRITICAL FIX: When DGM reverts apps back to Zone, the Zone distribution
            // should show ONLY the reverted range
            // NOT the remainder after (which is still with Campus)
            // Example: Original 2710001-2710010, DGM reverts 2710001-2710004, Campus has
            // 2710005-2710010
            // Zone distribution should be 2710001-2710004 (reverted apps), NOT
            // 2710005-2710010 (still with Campus)
            java.util.List<int[]> zoneRemainingRanges = new java.util.ArrayList<>();

            // CRITICAL: When DGM reverts apps back to Zone, the Zone distribution should
            // only include the reverted range
            // The remainder after (if any) should NOT be included if it's still with Campus
            // Add the reverted range (take-back range) to zoneRemainingRanges
            zoneRemainingRanges.add(new int[] { requestedStart, requestedEnd });

            // Check if there's a remainder after the revert that is NOT with Campus
            int remainingStart = originalStart;
            int remainingEnd = originalEnd;

            // Check for portion AFTER the take-back range (if any)
            // CRITICAL: Only add remainder after if those apps are NOT with Campus
            // If apps are with Campus, they should NOT be included in Zone distribution
            if (remainingEnd > requestedEnd) {
                int remainderAfterStart = requestedEnd + 1;
                int remainderAfterEnd = remainingEnd;

                // Check if this remainder range is with Campus
                boolean isWithCampus = false;
                for (Distribution campusDist : dgmToCampusDistributions) {
                    int campusStart = (int) campusDist.getAppStartNo();
                    int campusEnd = (int) campusDist.getAppEndNo();
                    // If remainder range overlaps with Campus distribution, it's with Campus
                    if (remainderAfterStart <= campusEnd && remainderAfterEnd >= campusStart) {
                        isWithCampus = true;
                        System.out.println("  ⚠️ Remainder after (" + remainderAfterStart + "-" + remainderAfterEnd +
                                ") is with Campus (" + campusStart + "-" + campusEnd
                                + ") - NOT adding to Zone distribution");
                        break;
                    }
                }

                if (!isWithCampus) {
                    zoneRemainingRanges.add(new int[] { remainderAfterStart, remainderAfterEnd });
                    System.out.println("  ✅ Adding remainder (after) to Zone distribution: " + remainderAfterStart
                            + " - " + remainderAfterEnd);
                }
            }

            // Check for portion BEFORE the take-back range (if any)
            if (remainingStart < requestedStart) {
                int remainderBeforeStart = remainingStart;
                int remainderBeforeEnd = requestedStart - 1;

                // Check if this remainder range is with Campus
                boolean isWithCampus = false;
                for (Distribution campusDist : dgmToCampusDistributions) {
                    int campusStart = (int) campusDist.getAppStartNo();
                    int campusEnd = (int) campusDist.getAppEndNo();
                    // If remainder range overlaps with Campus distribution, it's with Campus
                    if (remainderBeforeStart <= campusEnd && remainderBeforeEnd >= campusStart) {
                        isWithCampus = true;
                        System.out.println("  ⚠️ Remainder before (" + remainderBeforeStart + "-" + remainderBeforeEnd +
                                ") is with Campus (" + campusStart + "-" + campusEnd
                                + ") - NOT adding to Zone distribution");
                        break;
                    }
                }

                if (!isWithCampus) {
                    zoneRemainingRanges.add(new int[] { remainderBeforeStart, remainderBeforeEnd });
                    System.out.println("  ✅ Adding remainder (before) to Zone distribution: " + remainderBeforeStart
                            + " - " + remainderBeforeEnd);
                }
            }

            // Update Zone distribution record if found
            if (originalZoneDist != null) {
                System.out.println("=== UPDATING ORIGINAL ZONE DISTRIBUTION RECORD - DgmService ===");
                System.out.println("Original Zone Distribution ID: " + originalZoneDist.getAppDistributionId());
                System.out.println(
                        "Original Range: " + originalZoneDist.getAppStartNo() + " - " + originalZoneDist.getAppEndNo());
                System.out.println("Take-Back Range: " + requestedStart + " - " + requestedEnd);
                System.out.println("DGM Campus Distributions Count: " + dgmToCampusDistributions.size());
                if (!dgmToCampusDistributions.isEmpty()) {
                    for (Distribution campus : dgmToCampusDistributions) {
                        System.out.println("  - Campus Distribution: " + campus.getAppStartNo() + "-"
                                + campus.getAppEndNo() + " (excluded from Zone range)");
                    }
                }

                // Calculate new range: ONLY include reverted range and remainders NOT with
                // Campus
                if (!zoneRemainingRanges.isEmpty()) {
                    // Sort ranges by start number
                    zoneRemainingRanges.sort((a, b) -> Integer.compare(a[0], b[0]));

                    // Merge all remaining ranges into one contiguous range if possible
                    int newZoneStart = zoneRemainingRanges.get(0)[0];
                    int newZoneEnd = zoneRemainingRanges.get(zoneRemainingRanges.size() - 1)[1];

                    // If ranges are contiguous, merge them
                    boolean isContiguous = true;
                    for (int i = 0; i < zoneRemainingRanges.size() - 1; i++) {
                        if (zoneRemainingRanges.get(i)[1] + 1 != zoneRemainingRanges.get(i + 1)[0]) {
                            isContiguous = false;
                            break;
                        }
                    }

                    if (isContiguous && zoneRemainingRanges.size() > 1) {
                        // Merge contiguous ranges
                        newZoneStart = zoneRemainingRanges.get(0)[0];
                        newZoneEnd = zoneRemainingRanges.get(zoneRemainingRanges.size() - 1)[1];
                    } else if (zoneRemainingRanges.size() == 1) {
                        // Single range
                        newZoneStart = zoneRemainingRanges.get(0)[0];
                        newZoneEnd = zoneRemainingRanges.get(0)[1];
                    }

                    originalZoneDist.setAppStartNo(newZoneStart);
                    originalZoneDist.setAppEndNo(newZoneEnd);
                    originalZoneDist.setTotalAppCount(newZoneEnd - newZoneStart + 1);
                    originalZoneDist.setIssueDate(java.time.LocalDateTime.now());
                    distributionRepository.saveAndFlush(originalZoneDist);
                    System.out.println("Updated Zone Distribution Range: " + newZoneStart + " - " + newZoneEnd);
                    System.out.println("Total Count: " + originalZoneDist.getTotalAppCount() + " apps");
                    System.out.println(
                            "Note: This range EXCLUDES Campus distributions (apps still with Campus are not included)");
                } else {
                    // No remaining range - inactivate the Zone distribution
                    originalZoneDist.setIsActive(0);
                    originalZoneDist.setIssueDate(java.time.LocalDateTime.now());
                    distributionRepository.saveAndFlush(originalZoneDist);
                    System.out.println("No remaining range - Zone Distribution inactivated");
                }
                System.out.println("============================================================");
                // CRITICAL: Clear remainderRangesAfter since Zone distribution was found and
                // updated
                // This prevents creating duplicate remainder distributions
                remainderRangesAfter.clear();
                remainderRangesBefore.clear();
                System.out.println(
                        "✅ Zone distribution found and updated - cleared remainderRangesAfter to prevent duplicate creation");
            } else if (existingZoneDistribution != null) {
                // CRITICAL: Found existing distribution TO Zone that contains the reverted
                // range
                // Don't create a new remainder distribution - the existing distribution already
                // contains these apps
                System.out.println("=== EXISTING ZONE DISTRIBUTION FOUND - DgmService ===");
                System.out.println("Existing Distribution ID: " + existingZoneDistribution.getAppDistributionId());
                System.out.println("Range: " + existingZoneDistribution.getAppStartNo() + " - "
                        + existingZoneDistribution.getAppEndNo());
                System.out.println("Reverted Range: " + requestedStart + " - " + requestedEnd);
                System.out.println(
                        "NOTE: Existing distribution already contains reverted range - no need to create new remainder");
                System.out.println("============================================================");
                // Clear remainderRangesAfter to prevent creating duplicate remainder
                // distributions
                remainderRangesAfter.clear();
                remainderRangesBefore.clear();
                System.out.println(
                        "✅ Existing Zone distribution found - cleared remainderRangesAfter to prevent duplicate creation");
            } else {
                System.out.println("=== ZONE DISTRIBUTION UPDATE (TAKE-BACK) - DgmService ===");
                System.out.println("Original Zone distribution record not found");
                System.out.println("  Looking for: created_by=" + originalIssuerId +
                        ", issued_to_emp_id=" + oldReceiverId +
                        ", range containing " + originalStart + "-" + originalEnd);
                System.out.println("Take-Back Range: " + requestedStart + " - " + requestedEnd);
                System.out.println("DGM Campus Distributions Count: " + dgmToCampusDistributions.size());
                System.out.println("NOTE: Will create remainder distribution instead.");
                System.out.println("============================================================");
            }

            // Calculate remaining range that DGM still holds (for remainder creation)
            // This is only used if Zone distribution was NOT found
            java.util.List<int[]> dgmRemainingRangesForRemainder = new java.util.ArrayList<>();
            int remainingStartForRemainder = originalStart;
            int remainingEndForRemainder = originalEnd;

            // Subtract take-back range
            // Note: The remainder should exclude the take-back range completely
            // So if take-back is 2975081-2975101, remainder should be 2975002-2975080
            // (excluding 2975081)
            if (requestedStart <= remainingEndForRemainder && requestedEnd >= remainingStartForRemainder) {
                if (remainingStartForRemainder < requestedStart) {
                    // Exclude requestedStart from remainder (take-back starts at requestedStart)
                    dgmRemainingRangesForRemainder.add(new int[] { remainingStartForRemainder, requestedStart - 1 });
                }
                if (remainingEndForRemainder > requestedEnd) {
                    dgmRemainingRangesForRemainder.add(new int[] { requestedEnd + 1, remainingEndForRemainder });
                }
            } else {
                dgmRemainingRangesForRemainder.add(new int[] { remainingStartForRemainder, remainingEndForRemainder });
            }

            // Subtract Campus distributions from remaining ranges
            java.util.List<int[]> finalRemainingRangesForRemainder = new java.util.ArrayList<>();
            for (int[] range : dgmRemainingRangesForRemainder) {
                int rangeStart = range[0];
                int rangeEnd = range[1];

                for (Distribution campusDist : dgmToCampusDistributionsForRemainder) {
                    int campusStart = (int) campusDist.getAppStartNo();
                    int campusEnd = (int) campusDist.getAppEndNo();

                    if (campusStart <= rangeEnd && campusEnd >= rangeStart) {
                        if (rangeStart < campusStart) {
                            finalRemainingRangesForRemainder.add(new int[] { rangeStart, campusStart - 1 });
                        }
                        if (rangeEnd > campusEnd) {
                            rangeStart = campusEnd + 1;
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
            // CRITICAL: Only create remainder if Zone distribution was NOT found
            // If Zone distribution was found and updated, we should NOT create remainder
            // (to avoid double-counting)
            // CRITICAL: Use original range values saved before distribution update
            // CRITICAL: Use swapped requestedStart/requestedEnd (not raw form values) for
            // remainder calculation
            int oldStart = originalStart;
            int oldEnd = originalEnd;
            int newStart = requestedStart; // Use swapped value, not raw form value
            int newEnd = requestedEnd; // Use swapped value, not raw form value
            boolean isPartialTakeBack = (oldStart != newStart || oldEnd != newEnd);

            // remainderRangesBefore and remainderRangesAfter are already declared above
            // (before Zone distribution update)
            // Only create remainder if Zone distribution was NOT found
            if (isPartialTakeBack && originalZoneDist == null) {
                System.out.println("📊 Partial Take-Back: Checking for remainder creation");
                System.out.println("  Original Range: " + oldStart + " - " + oldEnd);
                System.out.println("  Take-Back Range: " + newStart + " - " + newEnd);
                System.out.println("  Current Holder: " + oldReceiverId);

                // Check for portion BEFORE the take-back range
                // Note: The remainder should exclude the take-back range completely
                // So if take-back is 2975081-2975101, remainder should be 2975002-2975080
                // (excluding 2975081)
                // This portion STAYS with the current holder
                // CRITICAL: Only add remainder before if those apps are NOT with Campus
                // If apps are with Campus, they should NOT stay with DGM
                if (oldStart < newStart) {
                    int remainderStart = oldStart;
                    int remainderEnd = newStart - 1; // Exclude newStart from remainder (take-back starts at newStart)

                    // Check if this remainder range is with Campus
                    boolean isWithCampus = false;
                    for (Distribution campusDist : dgmToCampusDistributionsForRemainder) {
                        int campusStart = (int) campusDist.getAppStartNo();
                        int campusEnd = (int) campusDist.getAppEndNo();
                        // If remainder range overlaps with Campus distribution, it's with Campus
                        if (remainderStart <= campusEnd && remainderEnd >= campusStart) {
                            isWithCampus = true;
                            System.out.println("  ⚠️ Remainder before (" + remainderStart + "-" + remainderEnd +
                                    ") is with Campus (" + campusStart + "-" + campusEnd
                                    + ") - NOT adding to remainderRangesBefore");
                            break;
                        }
                    }

                    if (!isWithCampus) {
                        remainderRangesBefore.add(new int[] { remainderStart, remainderEnd });
                        System.out.println("  ✅ Adding remainder (before) - stays with current holder: "
                                + remainderStart + " - " + remainderEnd);
                    }
                }

                // CRITICAL FIX: When DGM reverts apps back to Zone, the remainder should be the
                // REVERTED RANGE itself
                // Not the remainder after - the reverted apps (newStart-newEnd) go back to the
                // creator
                // Add the take-back range (reverted apps) to remainderRangesAfter
                remainderRangesAfter.add(new int[] { newStart, newEnd });
                System.out.println("  ✅ Adding reverted range - returns to creator: " + newStart + " - " + newEnd);

                // Check for portion AFTER the take-back range (if any)
                // CRITICAL: Only add remainder after if those apps are NOT with Campus
                // If apps are with Campus, they should NOT go back to Zone
                if (oldEnd > newEnd) {
                    int remainderStart = newEnd + 1;
                    int remainderEnd = oldEnd;

                    // Check if this remainder range is with Campus
                    boolean isWithCampus = false;
                    for (Distribution campusDist : dgmToCampusDistributionsForRemainder) {
                        int campusStart = (int) campusDist.getAppStartNo();
                        int campusEnd = (int) campusDist.getAppEndNo();
                        // If remainder range overlaps with Campus distribution, it's with Campus
                        if (remainderStart <= campusEnd && remainderEnd >= campusStart) {
                            isWithCampus = true;
                            System.out.println("  ⚠️ Remainder after (" + remainderStart + "-" + remainderEnd +
                                    ") is with Campus (" + campusStart + "-" + campusEnd
                                    + ") - NOT adding to remainderRangesAfter");
                            break;
                        }
                    }

                    if (!isWithCampus) {
                        remainderRangesAfter.add(new int[] { remainderStart, remainderEnd });
                        System.out.println("  ✅ Adding remainder (after) - returns to creator: " + remainderStart
                                + " - " + remainderEnd);
                    }
                }

                // Create remainder distribution(s) for the portion BEFORE take-back (stays with
                // current holder)
                // Use the calculated finalRemainingRangesForRemainder which accounts for Campus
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
                        // CRITICAL: Check if this remainder range is already covered by an existing
                        // distribution
                        // 1. Check if the main distribution (existingDistribution) still active and
                        // covers this range
                        // 2. Check if creator already has a distribution TO current holder that
                        // contains this range
                        boolean alreadyCovered = false;

                        // Check 1: Main distribution
                        if (existingDistribution.getIsActive() == 1) {
                            int mainStart = (int) existingDistribution.getAppStartNo();
                            int mainEnd = (int) existingDistribution.getAppEndNo();
                            // If remainder range is within main distribution range, skip it (already
                            // covered)
                            if (range[0] >= mainStart && range[1] <= mainEnd) {
                                System.out.println("  ⚠️ Skipping remainder distribution " + range[0] + "-" + range[1] +
                                        " - already covered by main distribution " + mainStart + "-" + mainEnd);
                                alreadyCovered = true;
                            }
                        }

                        // Check 2: Creator's distribution to current holder
                        Integer creatorId = existingDistribution.getCreated_by();
                        Integer currentHolderId = existingDistribution.getIssued_to_emp_id();
                        if (!alreadyCovered && creatorId != null && currentHolderId != null) {
                            // Check if creator has an active distribution TO current holder that contains
                            // this range
                            List<Distribution> creatorDistributions = distributionRepository.findByCreatedByAndYear(
                                    creatorId, acYear);
                            for (Distribution creatorDist : creatorDistributions) {
                                if (creatorDist.getIsActive() == 1 &&
                                        creatorDist.getIssued_to_emp_id() != null &&
                                        creatorDist.getIssued_to_emp_id().equals(currentHolderId) &&
                                        creatorDist.getAppStartNo() <= range[0] &&
                                        creatorDist.getAppEndNo() >= range[1]) {
                                    System.out.println("  ⚠️ Skipping remainder distribution " + range[0] + "-"
                                            + range[1] +
                                            " - creator " + creatorId + " already has distribution "
                                            + creatorDist.getAppDistributionId() +
                                            " (" + creatorDist.getAppStartNo() + "-" + creatorDist.getAppEndNo() +
                                            ") to current holder " + currentHolderId);
                                    alreadyCovered = true;
                                    break;
                                }
                            }
                        }

                        if (alreadyCovered) {
                            continue;
                        }

                        Distribution remainder = new Distribution();
                        remainder.setAcademicYear(existingDistribution.getAcademicYear());
                        remainder.setState(existingDistribution.getState());
                        remainder.setCity(existingDistribution.getCity());
                        remainder.setZone(existingDistribution.getZone());
                        remainder.setDistrict(existingDistribution.getDistrict());
                        remainder.setCampus(existingDistribution.getCampus());
                        remainder.setIssuedByType(existingDistribution.getIssuedByType());
                        remainder.setIssuedToType(existingDistribution.getIssuedToType());
                        // CRITICAL: Set created_by to current holder (DGM) instead of original creator
                        // (Admin)
                        // This prevents remainder distributions from being counted in Admin's total
                        // distributed
                        // They represent apps that Admin already distributed, so counting them would be
                        // double-counting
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
                                "=== DISTRIBUTION SAVE (REMAINDER FROM TAKE-BACK - STAYS WITH HOLDER) - DgmService ===");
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
                // NOTE: Only create remainder if Zone distribution was NOT found and updated,
                // AND
                // no existing distribution TO Zone contains the reverted range
                // If Zone distribution exists, it should be updated instead of creating a new
                // remainder
                // NOTE: Set created_by to current holder so it doesn't count as "distributed by
                // creator"
                // This way it exists in distribution table and is included in balance track,
                // but doesn't reduce creator's balance
                // CRITICAL: Do NOT create remainder distribution if creator already has a
                // distribution that contains the reverted range
                // Check if creator has an existing distribution FROM creator TO creator that
                // contains the reverted range
                boolean creatorHasExistingDistribution = false;
                if (!remainderRangesAfter.isEmpty() && originalIssuerId != null) {
                    for (int[] range : remainderRangesAfter) {
                        // Check if creator has an existing distribution that contains this range
                        List<Distribution> creatorDistributions = distributionRepository
                                .findActiveByIssuedToEmpIdAndAmountOrderByStart(
                                        originalIssuerId, acYear, originalAmount);
                        for (Distribution creatorDist : creatorDistributions) {
                            // Check if this distribution is FROM creator TO creator and contains the
                            // reverted range
                            Integer creatorDistCreatedBy = creatorDist.getCreated_by();
                            Integer creatorDistIssuedTo = creatorDist.getIssued_to_emp_id();
                            if (creatorDistCreatedBy != null && creatorDistCreatedBy.equals(originalIssuerId) &&
                                    creatorDistIssuedTo != null && creatorDistIssuedTo.equals(originalIssuerId) &&
                                    creatorDist.getAppStartNo() <= range[0] && creatorDist.getAppEndNo() >= range[1]) {
                                creatorHasExistingDistribution = true;
                                System.out.println("  ⚠️ Creator " + originalIssuerId + " already has distribution " +
                                        creatorDist.getAppDistributionId() + " (" + creatorDist.getAppStartNo() + "-" +
                                        creatorDist.getAppEndNo() + ") that contains reverted range " + range[0] + "-"
                                        + range[1]);
                                break;
                            }
                        }
                        if (creatorHasExistingDistribution) {
                            break;
                        }
                    }
                }

                if (!remainderRangesAfter.isEmpty() && originalZoneDist == null && existingZoneDistribution == null
                        && !creatorHasExistingDistribution) {
                    // CRITICAL: Check if creator is Admin/Zone (type 1) - do NOT create
                    // distribution record for Admin
                    // Balance track will still be updated by the special Admin/CO handling below
                    int creatorTypeId = existingDistribution.getIssuedByType().getAppIssuedId();
                    boolean isCreatorAdmin = (creatorTypeId == 1); // Admin/Zone type

                    if (isCreatorAdmin) {
                        // Creator is Admin - skip creating distribution record
                        System.out.println("=== SKIPPING DISTRIBUTION RECORD - CREATOR IS ADMIN - DgmService ===");
                        for (int[] range : remainderRangesAfter) {
                            System.out.println("Reverted Range: " + range[0] + "-" + range[1]);
                        }
                        System.out.println(
                                "Creator EmpId: " + originalIssuerId + " (Admin/Zone - type " + creatorTypeId + ")");
                        System.out.println(
                                "NOTE: No distribution record will be created for Admin. Balance track will be updated separately.");
                        System.out.println("============================================================");
                    } else {
                        // Creator is not Admin - create distribution record as before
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
                            remainder.setCreated_by(existingDistribution.getCreated_by());
                            remainder.setIssueDate(java.time.LocalDateTime.now());
                            remainder.setAmount(existingDistribution.getAmount());
                            remainder.setIssued_to_emp_id(originalIssuerId); // Creator (original issuer) - receives it
                            remainder.setIssued_to_pro_id(null);
                            remainder.setAppStartNo(range[0]);
                            remainder.setAppEndNo(range[1]);
                            remainder.setTotalAppCount(range[1] - range[0] + 1);
                            remainder.setIsActive(1); // Active - included in balance track for creator

                            System.out.println(
                                    "=== DISTRIBUTION SAVE (REMAINDER FROM TAKE-BACK - RETURNS TO CREATOR) - DgmService ===");
                            System.out.println(
                                    "Remainder Range: " + remainder.getAppStartNo() + " - " + remainder.getAppEndNo());
                            System.out.println("Total Count: " + remainder.getTotalAppCount() + " apps");
                            System.out.println("Receiver EmpId: " + remainder.getIssued_to_emp_id()
                                    + " (creator/original issuer)");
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
                } else if (!remainderRangesAfter.isEmpty() && creatorHasExistingDistribution) {
                    // Creator already has a distribution that contains the reverted range - skip
                    // creating duplicate
                    System.out.println(
                            "=== SKIPPING REMAINDER DISTRIBUTION - CREATOR ALREADY HAS DISTRIBUTION - DgmService ===");
                    System.out.println(
                            "Reverted Range: " + remainderRangesAfter.get(0)[0] + "-" + remainderRangesAfter.get(0)[1]);
                    System.out.println("Creator EmpId: " + originalIssuerId);
                    System.out.println(
                            "NOTE: Creator already has a distribution that contains this range - no duplicate record needed");
                    System.out.println("============================================================");
                }
            }

            // Flush distribution changes before balance recalculation
            distributionRepository.flush();

            // Recalculate balances for take-back
            // Note: acYear is already defined above

            // A. Original Issuer (gets apps back) - use their original type
            int originalIssuerTypeId = existingDistribution.getIssuedByType().getAppIssuedId();
            System.out.println("=== BALANCE TRACK RECALCULATION - TAKE-BACK ===");
            System.out.println("A. ORIGINAL ISSUER (Zone) - Receiving back apps");
            System.out.println("  Employee ID: " + originalIssuerId);
            System.out.println("  Take-back amount: " + originalAmount);
            System.out.println("  Take-back range: " + requestedStart + "-" + requestedEnd);
            System.out.println("  Expected: Zone should have more apps in balance track after take-back");

            // CRITICAL: Flush distribution changes (including Zone distribution
            // update/creation)
            // BEFORE recalculating balance track
            distributionRepository.flush();

            // Recalculate balance - this will rebuild balance track from distributions
            // The recalculation automatically accounts for take-back because:
            // CRITICAL: For Admin/CO, check if revert will be merged BEFORE recalculating
            // If revert is NOT contiguous with main record, skip initial recalculation
            Optional<AdminApp> adminApp = adminAppRepository.findByEmpAndYearAndAmount(
                    originalIssuerId, acYear, originalAmount);

            boolean shouldRecalculateInitially = true;
            if (adminApp.isPresent()) {
                // Admin/CO - Check if revert will be merged with main record
                List<BalanceTrack> existingBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                        acYear, originalIssuerId, originalAmount);
                BalanceTrack mainRecord = null;
                for (BalanceTrack bt : existingBalances) {
                    if (bt.getIssuedByType().getAppIssuedId() == originalIssuerTypeId) {
                        mainRecord = bt;
                        break;
                    }
                }

                if (mainRecord != null) {
                    Integer mainFrom = mainRecord.getAppFrom();
                    Integer mainTo = mainRecord.getAppTo();

                    if (mainFrom != null && mainTo != null) {
                        // Check if revert is contiguous with main record
                        boolean isContiguous = (requestedEnd + 1 == mainFrom) || (mainTo + 1 == requestedStart) ||
                                (requestedStart == mainFrom);

                        if (!isContiguous) {
                            // Revert is NOT contiguous - will create separate record
                            // Do NOT recalculate main record initially - it should remain unchanged
                            shouldRecalculateInitially = false;
                            System.out.println("  📊 Admin/CO revert: Range " + requestedStart + "-" + requestedEnd +
                                    " is NOT contiguous with main record (" + mainFrom + "-" + mainTo + ")");
                            System.out
                                    .println("  📊 Skipping initial recalculation - main record will remain unchanged");
                        }
                    }
                }
            }

            if (shouldRecalculateInitially) {
                // 1. Original distribution is inactivated (isActive = 0)
                // 2. Remainder distribution is created (isActive = 1) OR Zone distribution is
                // updated
                // 3. sumTotalAppCountByCreatedByAndAmount only counts active distributions
                // 4. So totalDistributed reflects the correct count after take-back
                // NO NEED to manually add take-back count - it's already reflected in the
                // recalculation
                System.out.println(
                        "DEBUG: Recalculating balance for ORIGINAL ISSUER (receiving back): " + originalIssuerId);
                System.out.println("  Note: Balance track will be recalculated from distributions");
                System.out.println(
                        "  Original distribution inactivated, remainder/update created - recalculation will handle correctly");
                // CRITICAL FIX: createdBy should be originalIssuerId (the Zone), not issuerId
                // (the DGM)
                // This ensures balance track records for Zone have created_by = Zone, not DGM
                recalculateBalanceForEmployee(originalIssuerId, acYear, stateId, originalIssuerTypeId,
                        originalIssuerId, originalAmount);
            }

            // CRITICAL: For Admin/CO, create separate balance track records for reverted
            // apps
            // Similar to ZoneService logic - ensures reverted apps have separate records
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
                            } else if (revertStart == mainFrom) {
                                // Revert range starts exactly at main record's start
                                // CRITICAL: The recalculation (called before this) already updated the count
                                // based on the revert distribution, so we should NOT add to the count again
                                // The app_from is already correct (revertStart == mainFrom), so no change
                                // needed
                                // Just mark as merged to prevent creating a separate record
                                merged = true;
                                totalMergedCount += revertCount;
                                System.out.println("    ✅ Merged reverted range " + revertStart + "-" + revertEnd +
                                        " into main balance track (starts at main record start, count already updated by recalculation)");
                            } else if (revertStart >= mainFrom && revertEnd <= mainTo) {
                                // Revert range is within main record (but not at the start)
                                // CRITICAL: Still create a separate record to track the reverted series
                                // separately
                                // This allows Admin to see which apps were reverted, even if they're within the
                                // main range
                                // Don't mark as merged - let it create a separate record below
                                System.out.println("    📝 Reverted range " + revertStart + "-" + revertEnd +
                                        " is within main balance track - will create separate record to track reverted series");
                                // Don't set merged = true, so a separate record will be created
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
                // AND if the reverted range is contiguous with or within the main record
                // If the reverted range is completely separate (not contiguous), do NOT touch
                // the main record
                if (totalRevertedCount > totalMergedCount) {
                    // Check if any reverted range is contiguous with or within the main record
                    boolean shouldRecalculate = false;
                    if (mainRecord != null) {
                        Integer mainFrom = mainRecord.getAppFrom();
                        Integer mainTo = mainRecord.getAppTo();

                        if (mainFrom != null && mainTo != null) {
                            for (int[] mergedRange : mergedRevertedRanges) {
                                int revertStart = mergedRange[0];
                                int revertEnd = mergedRange[1];

                                // Check if contiguous before main record
                                if (revertEnd + 1 == mainFrom) {
                                    shouldRecalculate = true;
                                    break;
                                }
                                // Check if contiguous after main record
                                if (mainTo + 1 == revertStart) {
                                    shouldRecalculate = true;
                                    break;
                                }
                                // Check if within main record
                                if (revertStart >= mainFrom && revertEnd <= mainTo) {
                                    shouldRecalculate = true;
                                    break;
                                }
                            }
                        }
                    }

                    if (shouldRecalculate) {
                        // Some apps were reverted and are in separate records, and they're contiguous
                        // with or within main record
                        // Recalculate main record
                        // But first, ensure separate records are saved and flushed
                        balanceTrackRepository.flush();

                        // Now recalculate - this will update the main record only
                        // The separate records should be preserved because
                        // recalculateBalanceForEmployee
                        // for Admin/CO only updates the main record (widest range)
                        recalculateBalanceForEmployee(originalIssuerId, acYear, stateId, originalIssuerTypeId,
                                issuerId, originalAmount);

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
                    } else {
                        // Reverted range is completely separate (not contiguous, not within main
                        // record)
                        // Do NOT touch the main record - it should remain unchanged
                        System.out.println(
                                "  📊 Reverted range is NOT contiguous with main record - skipping main record recalculation");
                        System.out.println("  📊 Main record will remain unchanged");

                        // Verify separate records exist (without recalculating main record)
                        List<BalanceTrack> verifyBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                                acYear, originalIssuerId, originalAmount);
                        System.out.println("  📊 Found " + verifyBalances.size() +
                                " active balance track record(s) for Admin/CO (main record unchanged)");
                        for (BalanceTrack bt : verifyBalances) {
                            System.out.println("    - Record ID: " + bt.getAppBalanceTrkId() +
                                    ", Range: " + bt.getAppFrom() + "-" + bt.getAppTo() +
                                    ", Count: " + bt.getAppAvblCnt() +
                                    ", Created By: " + bt.getCreatedBy());
                        }
                    }
                }
            }

            // NOTE: We do NOT manually add remainder ranges to creator's balance track here
            // because rebuildBalancesFromDistributions already processes all received
            // distributions
            // (including remainder distributions like 1155) and calculates the correct
            // remaining ranges.
            // Manually adding here would cause double-counting (e.g., count 4 + 4 = 8
            // instead of 4).
            // The remainder distribution (created_by = currentHolderId) is already in the
            // 'received' list
            // and will be processed by rebuildBalancesFromDistributions, which will
            // correctly calculate
            // the remaining range and set the count.

            // B. Current Holder (loses apps) - use their current type
            if (oldReceiverId != null) {
                int currentHolderTypeId = existingDistribution.getIssuedToType().getAppIssuedId();
                System.out.println("B. CURRENT HOLDER (DGM) - Giving back apps");
                System.out.println("  Employee ID: " + oldReceiverId);
                System.out.println("  Take-back amount: " + originalAmount);
                System.out.println("  Take-back range: " + requestedStart + "-" + requestedEnd);
                System.out.println("  Expected: DGM should have fewer apps in balance track after take-back");
                System.out.println("DEBUG: Checking for remainder distributions for DGM " + oldReceiverId);
                // Verify remainder was created
                List<Distribution> remainderCheck = distributionRepository.findActiveHoldingsForEmp(oldReceiverId,
                        acYear);
                remainderCheck = remainderCheck.stream()
                        .filter(d -> d.getAmount() != null && Math.abs(d.getAmount() - originalAmount) < 0.01)
                        .filter(d -> d.getAppStartNo() >= originalStart && d.getAppStartNo() <= originalEnd)
                        .toList();
                System.out.println("DEBUG: Found " + remainderCheck.size() + " active distribution(s) for DGM "
                        + oldReceiverId + " in range " + originalStart + "-" + originalEnd);
                for (Distribution d : remainderCheck) {
                    System.out.println("  - Distribution ID: " + d.getAppDistributionId() +
                            ", Range: " + d.getAppStartNo() + "-" + d.getAppEndNo() +
                            ", Count: " + d.getTotalAppCount() + ", IsActive: " + d.getIsActive());
                }
                recalculateBalanceForEmployee(oldReceiverId, acYear, stateId, currentHolderTypeId,
                        issuerId, originalAmount);

                // Verify DGM's balance track after recalculation
                try {
                    List<BalanceTrack> dgmBalances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                            acYear, oldReceiverId, originalAmount);
                    int dgmTotalBalance = 0;
                    if (dgmBalances != null) {
                        dgmTotalBalance = dgmBalances.stream()
                                .mapToInt(BalanceTrack::getAppAvblCnt)
                                .sum();
                    }
                    System.out.println("  ✅ DGM balance track after take-back: " + dgmTotalBalance + " apps");
                    if (dgmBalances != null) {
                        for (BalanceTrack bt : dgmBalances) {
                            System.out.println("    - Balance Track ID: " + bt.getAppBalanceTrkId() +
                                    ", Range: " + bt.getAppFrom() + "-" + bt.getAppTo() +
                                    ", Count: " + bt.getAppAvblCnt());
                        }
                    }
                } catch (Exception e) {
                    System.out.println("  ⚠️ Error checking DGM balance track: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            System.out.println("================================================");

            // Flush balance updates
            balanceTrackRepository.flush();

            System.out.println("=== TAKE-BACK COMPLETED - DgmService ===");
            return; // Exit early - take-back is complete
        }

        // VALIDATION: Block different campus + same employee (DGM can handle this
        // themselves)
        if (oldReceiverId == newReceiverId && newCampusId != null && oldCampusId != null
                && !newCampusId.equals(oldCampusId)) {
            throw new RuntimeException(
                    "Update Denied: Cannot update to a different campus for the same DGM. " +
                            "The DGM has access to both campuses and can distribute themselves. " +
                            "Please select a different employee.");
        }

        // oldStart, oldEnd, newStart, newEnd already declared in take-back section if
        // needed
        // For normal update, declare them here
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

        // 4. AUTO-DETECT TYPES (Backend Logic)
        // We calculate these from the UserAdminView, we do NOT trust the frontend.
        int issuedById = getRoleTypeIdByEmpId(issuerId);
        int issuedToId = getRoleTypeIdByEmpId(newReceiverId); // <--- Calculated Here

        // -------------------------------------------------------
        // STEP 5: ARCHIVE OLD & SAVE NEW
        // -------------------------------------------------------

        // A. Inactivate Old (Flush to ensure DB sees it as inactive immediately)
        System.out.println("=== DISTRIBUTION UPDATE (INACTIVATE) ===");
        System.out.println("Operation: INACTIVATE EXISTING DISTRIBUTION");
        System.out.println("Distribution ID: " + existingDistribution.getAppDistributionId());
        System.out.println(
                "Old Range: " + existingDistribution.getAppStartNo() + " - " + existingDistribution.getAppEndNo());
        System.out.println("Old Receiver EmpId: " + existingDistribution.getIssued_to_emp_id());
        System.out.println("Setting isActive = 0");
        existingDistribution.setIsActive(0);
        // Update timestamp when deactivating distribution
        existingDistribution.setIssueDate(LocalDateTime.now());
        distributionRepository.saveAndFlush(existingDistribution);
        System.out.println("==========================================");

        // B. Create New Record
        Distribution newDist = new Distribution();
        // Map basic fields (Date, Zone, etc.)
        mapDtoToDistribution(newDist, formDto, issuedById, issuedToId);

        // OVERRIDE with correct Logic:
        newDist.setIssued_to_emp_id(newReceiverId); // DGM is always Employee
        newDist.setIssued_to_pro_id(null);
        newDist.setAmount(originalAmount); // CRITICAL: Preserve Original Amount

        // If range was auto-swapped, ensure distribution uses swapped range and
        // calculate count correctly
        if (wasSwapped) {
            newDist.setAppStartNo(newStart);
            newDist.setAppEndNo(newEnd);
            int calculatedCount = newEnd - newStart + 1;
            newDist.setTotalAppCount(calculatedCount);
            System.out.println("  🔄 Using auto-swapped range: " + newStart + " - " + newEnd + " (count: "
                    + calculatedCount + ")");
        }

        System.out.println("=== DISTRIBUTION UPDATE (CREATE NEW) ===");
        System.out.println("Operation: CREATE NEW DISTRIBUTION (UPDATE)");
        System.out.println("New Range: " + newDist.getAppStartNo() + " - " + newDist.getAppEndNo());
        System.out.println("New Receiver EmpId: " + newDist.getIssued_to_emp_id());
        System.out.println("Amount: " + newDist.getAmount());
        System.out.println("Created By: " + newDist.getCreated_by());
        distributionRepository.saveAndFlush(newDist); // Flush new record
        System.out.println("New Distribution ID: " + newDist.getAppDistributionId());
        System.out.println("==========================================");

        // -------------------------------------------------------
        // STEP 6: HANDLE REMAINDERS (If Range Shrank)
        // IMPORTANT: Campus (Type 4) is UNDER DGM, so apps with Campus are still part
        // of DGM's count
        // Only transfers to OTHER entities reduce DGM's count
        // COMBINE all remainder ranges into a SINGLE record
        // -------------------------------------------------------
        if (isRangeChanging) {
            System.out.println("📊 DGM Remainder Creation Analysis:");
            System.out.println("  Old Range: " + oldStart + " - " + oldEnd);
            System.out.println("  New Range: " + newStart + " - " + newEnd);
            System.out.println("  DGM Employee ID: " + existingDistribution.getIssued_to_emp_id());
            System.out.println("  Note: Campus distributions (Type 4) are still part of DGM's count");
            System.out.println("  Note: Only transfers to other entities reduce DGM's count");

            // Collect all remainder ranges that should be created
            java.util.List<int[]> remainderRanges = new java.util.ArrayList<>();

            // Check for portion BEFORE the new range
            if (oldStart < newStart) {
                int remainderStart = oldStart;
                int remainderEnd = newStart - 1;

                // Check if DGM distributed this range to ANOTHER entity (not Campus/Type 4)
                List<Distribution> subDists = distributionRepository.findSubDistributionsInRange(
                        existingDistribution.getIssued_to_emp_id(),
                        existingDistribution.getAcademicYear().getAcdcYearId(),
                        originalAmount,
                        remainderStart,
                        remainderEnd);

                // Filter: Only skip if distributed to another DGM (Type 3) or Zone (Type 2) or
                // other entities
                // Campus (Type 4) distributions are still part of DGM's count
                List<Distribution> dgmToOtherDists = subDists.stream()
                        .filter(sub -> sub.getIssuedToType() != null &&
                                sub.getIssuedToType().getAppIssuedId() != 4) // Not Campus
                        .collect(java.util.stream.Collectors.toList());

                if (dgmToOtherDists.isEmpty()) {
                    // No transfers to other entities, add to remainder ranges (includes Campus
                    // distributions)
                    remainderRanges.add(new int[] { remainderStart, remainderEnd });
                    System.out.println("  ✅ Adding remainder (before): " + remainderStart + " - " + remainderEnd);
                    if (!subDists.isEmpty()) {
                        System.out.println("    (Includes " + subDists.size()
                                + " Campus distribution(s) - still part of DGM's count)");
                    }
                } else {
                    System.out.println("  ⏭️ Skipping remainder (before): " + remainderStart + " - " + remainderEnd +
                            " (DGM transferred " + dgmToOtherDists.size()
                            + " sub-distribution(s) to other entity/ies)");
                }
            }

            // Check for portion AFTER the new range
            if (oldEnd > newEnd) {
                int remainderStart = newEnd + 1;
                int remainderEnd = oldEnd;

                // Check if DGM distributed this range to ANOTHER entity (not Campus/Type 4)
                List<Distribution> subDists = distributionRepository.findSubDistributionsInRange(
                        existingDistribution.getIssued_to_emp_id(),
                        existingDistribution.getAcademicYear().getAcdcYearId(),
                        originalAmount,
                        remainderStart,
                        remainderEnd);

                // Filter: Only skip if distributed to another DGM (Type 3) or Zone (Type 2) or
                // other entities
                List<Distribution> dgmToOtherDists = subDists.stream()
                        .filter(sub -> sub.getIssuedToType() != null &&
                                sub.getIssuedToType().getAppIssuedId() != 4) // Not Campus
                        .collect(java.util.stream.Collectors.toList());

                if (dgmToOtherDists.isEmpty()) {
                    // No transfers to other entities, add to remainder ranges (includes Campus
                    // distributions)
                    remainderRanges.add(new int[] { remainderStart, remainderEnd });
                    System.out.println("  ✅ Adding remainder (after): " + remainderStart + " - " + remainderEnd);
                    if (!subDists.isEmpty()) {
                        System.out.println("    (Includes " + subDists.size()
                                + " Campus distribution(s) - still part of DGM's count)");
                    }
                } else {
                    System.out.println("  ⏭️ Skipping remainder (after): " + remainderStart + " - " + remainderEnd +
                            " (DGM transferred " + dgmToOtherDists.size()
                            + " sub-distribution(s) to other entity/ies)");
                }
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

                System.out.println("=== DISTRIBUTION SAVE (COMBINED REMAINDER) - DgmService ===");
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
            }
        }

        // CRITICAL: Flush any pending remainders to ensure they are visible
        distributionRepository.flush();

        // -------------------------------------------------------
        // STEP 7: RECALCULATE BALANCES
        // -------------------------------------------------------

        // A. Update Issuer (Zone Officer or CO) - CRITICAL: Always recalculate sender's
        // balance
        System.out.println("DEBUG DGM UPDATE: Recalculating sender balance for issuer: " + issuerId);
        recalculateBalanceForEmployee(issuerId, academicYearId, stateId, issuedById, issuerId, originalAmount);

        // CRITICAL: Flush balance updates to ensure they're persisted
        balanceTrackRepository.flush();

        // B. Update New Receiver (DGM)
        // We use the calculated 'issuedToId' variable here
        recalculateBalanceForEmployee(
                newReceiverId,
                academicYearId,
                stateId,
                issuedToId, // <--- FIX: Using local variable
                issuerId,
                originalAmount);

        // C. Update Old Receiver (If changed)
        if (isRecipientChanging) {
            // We must find the Type ID of the old receiver to call the method correctly
            // Use LIST check to avoid crashes
            java.util.List<BalanceTrack> oldBalances = balanceTrackRepository
                    .findActiveBalancesByEmpAndAmount(academicYearId, oldReceiverId, originalAmount);

            if (!oldBalances.isEmpty()) {
                BalanceTrack oldBalance = oldBalances.get(0);
                int oldTypeId = oldBalance.getIssuedByType().getAppIssuedId();

                recalculateBalanceForEmployee(oldReceiverId, academicYearId, stateId, oldTypeId, issuerId,
                        originalAmount);
            }
        }
    }

    // ---------------------------------------------------------
    // Smart Gap Detection Logic
    // ---------------------------------------------------------
    private void addStockToReceiver(Distribution savedDist, int academicYearId, int typeId, int createdBy,
            Float amount) {
        int newStart = savedDist.getAppStartNo();
        int newEnd = savedDist.getAppEndNo();
        int newCount = savedDist.getTotalAppCount();
        int targetEnd = newStart - 1;
        int receiverId = savedDist.getIssued_to_emp_id(); // DGM is Employee

        Optional<BalanceTrack> mergeableRow = balanceTrackRepository.findMergeableRowForEmployee(
                academicYearId, receiverId, amount, targetEnd);

        if (mergeableRow.isPresent()) {
            // MERGE
            BalanceTrack existing = mergeableRow.get();
            existing.setAppTo(newEnd);
            existing.setAppAvblCnt(existing.getAppAvblCnt() + newCount);
            balanceTrackRepository.save(existing);
        } else {
            // NEW ROW
            BalanceTrack newRow = createNewBalanceTrack(receiverId, academicYearId, typeId, createdBy);
            newRow.setAmount(amount);
            newRow.setAppFrom(newStart);
            newRow.setAppTo(newEnd);
            newRow.setAppAvblCnt(newCount);
            balanceTrackRepository.save(newRow);
        }
    }

    private BalanceTrack createNewBalanceTrack(int id, int acYear, int typeId, int createdBy, boolean isPro) {
        BalanceTrack nb = new BalanceTrack();
        nb.setAcademicYear(academicYearRepository.findById(acYear).orElseThrow());
        nb.setIssuedByType(appIssuedTypeRepository.findById(typeId).orElseThrow());
        nb.setIsActive(1);
        nb.setCreatedBy(createdBy);

        // Strict Validation logic
        if (isPro) {
            nb.setIssuedToProId(id);
            nb.setEmployee(null); // DB allows null now
        } else {
            nb.setEmployee(employeeRepository.findById(id).orElseThrow());
            nb.setIssuedToProId(null);
        }
        return nb;
    }

    private void createAndSaveRemainder(Distribution originalDist, int start, int end) {
        Distribution remainder = new Distribution();
        mapExistingToNewDistribution(remainder, originalDist);
        remainder.setIssued_to_emp_id(originalDist.getIssued_to_emp_id());
        remainder.setAppStartNo(start);
        remainder.setAppEndNo(end);
        remainder.setTotalAppCount((end - start) + 1);
        remainder.setIsActive(1);
        remainder.setAmount(originalDist.getAmount());
        System.out.println("=== DISTRIBUTION SAVE (REMAINDER) ===");
        System.out.println("Operation: CREATE REMAINDER DISTRIBUTION");
        System.out.println("Remainder Range: " + remainder.getAppStartNo() + " - " + remainder.getAppEndNo());
        System.out.println("Original Dist ID: " + originalDist.getAppDistributionId());
        System.out.println("Original Range: " + originalDist.getAppStartNo() + " - " + originalDist.getAppEndNo());
        System.out.println("Receiver EmpId: " + remainder.getIssued_to_emp_id());
        System.out.println("Amount: " + remainder.getAmount());
        distributionRepository.saveAndFlush(remainder);
        System.out.println("Remainder Distribution ID: " + remainder.getAppDistributionId());
        System.out.println("======================================");
    }

    // --- PRIVATE HELPER METHODS ---

    /**
     * Revised to use inactivation and insertion instead of update/delete.
     */
    private void handleOverlappingDistributions(List<Distribution> overlappingDists, FormSubmissionDTO request) {
        int newStart = Integer.parseInt(request.getApplicationNoFrom());
        int newEnd = Integer.parseInt(request.getApplicationNoTo());

        for (Distribution oldDist : overlappingDists) {
            int oldReceiverId = oldDist.getIssued_to_emp_id();
            if (oldReceiverId == request.getDgmEmployeeId())
                continue;

            int oldStart = oldDist.getAppStartNo();
            int oldEnd = oldDist.getAppEndNo();

            // NEW LOGIC: Keep Distribution record completely unchanged (no inactivation, no
            // remainders)
            // Distribution table: Keep original record (1-100) as-is, active, unchanged
            // BalanceTrack table: Will be updated via recalculateBalanceForEmployee to show
            // remaining (51-100)
            System.out.println("=== DISTRIBUTION (KEEP COMPLETELY UNCHANGED) ===");
            System.out.println("Operation: KEEP DISTRIBUTION RECORD COMPLETELY UNCHANGED");
            System.out.println("Distribution ID: " + oldDist.getAppDistributionId());
            System.out.println("Original Range: " + oldStart + " - " + oldEnd + " (KEEPING AS-IS, NO CHANGES)");
            System.out.println("New Distribution Range: " + newStart + " - " + newEnd);
            System.out.println("Receiver EmpId: " + oldDist.getIssued_to_emp_id());
            System.out
                    .println("NOTE: Distribution record will NOT be modified at all (no inactivation, no remainders).");
            System.out.println("NOTE: Only BalanceTrack will be updated to show remaining range (51-100).");

            // Keep original distribution record completely unchanged - no modifications at
            // all
            // No inactivation, no remainder creation
            // BalanceTrack will be calculated based on what's actually available

            System.out.println("==============================================");

            // CRITICAL: Flush remainders before recalculating balance
            distributionRepository.flush();

            // Recalculate Balance for Victim
            recalculateBalanceForEmployee(
                    oldReceiverId,
                    request.getAcademicYearId(),
                    oldDist.getState().getStateId(),
                    oldDist.getIssuedToType().getAppIssuedId(),
                    request.getUserId(),
                    oldDist.getAmount());

            // CRITICAL: Flush balance updates
            balanceTrackRepository.flush();
        }
    }

    // 2. Recalculate Logic (Updated for Amount & AdminApp)
    private void recalculateBalanceForEmployee(int employeeId, int academicYearId, int stateId, int typeId,
            int createdBy, Float amount) {

        // 1. CHECK: Is this a CO/Admin? (Check Master Table)
        Optional<AdminApp> adminApp = adminAppRepository.findByEmpAndYearAndAmount(
                employeeId, academicYearId, amount);

        if (adminApp.isPresent()) {
            // --- CASE A: CO / ADMIN (The Source) ---
            AdminApp master = adminApp.get();

            // FIX: Handle LIST return type
            List<BalanceTrack> balances = balanceTrackRepository.findActiveBalancesByEmpAndAmount(
                    academicYearId, employeeId, amount);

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
                System.out.println("DEBUG DGM: recalculateBalanceForEmployee - Found " + balances.size() +
                        " balance track record(s), updating MAIN record (ID: " + balance.getAppBalanceTrkId() +
                        ", Range: " + balance.getAppFrom() + "-" + balance.getAppTo() + ")");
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
                System.out.println("DEBUG DGM: Admin/CO distributed up to " + maxDistributedEnd.get() +
                        ", setting app_from to " + calculatedAppFrom);
            } else {
                // They haven't distributed from the beginning yet - use master start
                calculatedAppFrom = master.getAppFromNo();
                System.out.println("DEBUG DGM: Admin/CO hasn't distributed from beginning, using master start: "
                        + calculatedAppFrom);
            }

            // Ensure app_from doesn't exceed master end
            if (calculatedAppFrom > master.getAppToNo()) {
                calculatedAppFrom = master.getAppToNo() + 1; // All apps distributed
            }

            // CRITICAL: Calculate total apps in separate records (reverted apps)
            // These are apps that are in separate balance track records (not the main
            // record)
            // IMPORTANT: Only subtract separate records that are WITHIN the master range
            // AND ACTIVE
            // Separate records that are outside the master range should NOT be subtracted
            // Inactivated records (redistributed apps) should NOT be counted
            int totalInSeparateRecords = 0;
            Integer mainBalanceId = balance.getAppBalanceTrkId();
            for (BalanceTrack bt : balances) {
                // Skip the main record itself
                Integer btId = bt.getAppBalanceTrkId();
                if (mainBalanceId != null && btId != null && btId.equals(mainBalanceId)) {
                    continue;
                }
                // CRITICAL: Only count ACTIVE separate records (inactivated records are
                // redistributed)
                if (bt.getIsActive() != 1) {
                    System.out.println("DEBUG DGM: Skipping inactive separate record (ID: " + bt.getAppBalanceTrkId() +
                            ") - apps have been redistributed");
                    continue;
                }
                // Count apps in separate records (these are reverted apps)
                // CRITICAL: Count ALL active separate records that are within the MASTER range
                // These represent reverted apps that are available but tracked separately
                Integer from = bt.getAppFrom();
                Integer to = bt.getAppTo();
                if (from != null && to != null && from > 0 && to > 0) {
                    // Check if separate record is within the master range
                    boolean isWithinMasterRange = (from >= master.getAppFromNo() && to <= master.getAppToNo());

                    if (isWithinMasterRange) {
                        int separateCount = to - from + 1;
                        totalInSeparateRecords += separateCount;
                        System.out.println("DEBUG DGM: Found separate record (ID: " + bt.getAppBalanceTrkId() +
                                ", Range: " + from + "-" + to + ", Count: " + separateCount +

                                ") - is within master range (" + master.getAppFromNo() + "-" + master.getAppToNo() +
                                ") - will exclude from main record count");
                    } else {
                        System.out.println("DEBUG DGM: Found separate record (ID: " + bt.getAppBalanceTrkId() +
                                ", Range: " + from + "-" + to +
                                ") - is NOT within master range (" + master.getAppFromNo() + "-" + master.getAppToNo() +
                                ") - will NOT exclude from main record count (outside master range)");
                    }
                }
            }

            // Calculate available count: Master - Distributed - Separate Records
            // Separate records represent reverted apps that are already accounted for
            // separately
            int totalAvailable = master.getTotalApp() - totalDistributed;
            int mainRecordCount = totalAvailable - totalInSeparateRecords;

            System.out.println("DEBUG DGM: recalculateBalanceForEmployee - Master: " + master.getTotalApp() +
                    ", Distributed: " + totalDistributed + ", Separate Records: " + totalInSeparateRecords +
                    ", Main Record Count: " + mainRecordCount);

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
                balance.setAppFrom(calculatedAppFrom); // Use calculated start (next available or master start)
                balance.setAppTo(master.getAppToNo());
            }
            // Keep is_active = 1 even when available count is 0 (show as available 0)
            balance.setIsActive(1);

            balanceTrackRepository.saveAndFlush(balance);

        } else {
            // --- CASE B: INTERMEDIARIES (Zone/DGM) ---
            // Rebuilds rows to match gaps exactly
            rebuildBalancesFromDistributions(
                    employeeId,
                    academicYearId,
                    typeId,
                    createdBy,
                    amount // <--- Ensure you convert Float to Double here
            );
        }
    }

    // --- HELPER: Rebuild Balance Rows (Calculates Available by Subtracting Given
    // Away) ---
    // NEW LOGIC: Calculate available balance by subtracting what was given away
    // from what was received
    private void rebuildBalancesFromDistributions(int empId, int acYearId, int typeId, int createdBy, Float amount) {

        // CRITICAL: Clear persistence context
        distributionRepository.flush();

        // 1. Get ALL Active Distributions RECEIVED by this user
        List<Distribution> allReceived = distributionRepository.findActiveHoldingsForEmp(empId, acYearId);

        System.out.println("DEBUG DGM: rebuildBalancesFromDistributions - Employee: " + empId +
                ", All Received Distributions (before amount filter): " + allReceived.size());
        for (Distribution d : allReceived) {
            System.out.println("  - Distribution ID: " + d.getAppDistributionId() +
                    ", Range: " + d.getAppStartNo() + "-" + d.getAppEndNo() +
                    ", Amount: " + d.getAmount() +
                    ", IsActive: " + d.getIsActive());
        }

        // 2. Filter by Amount
        List<Distribution> receivedFiltered = allReceived.stream()
                .filter(d -> d.getAmount() != null && Math.abs(d.getAmount() - amount) < 0.01)
                .sorted((d1, d2) -> Long.compare(d1.getAppStartNo(), d2.getAppStartNo()))
                .toList();

        // CRITICAL: Exclude remainder distributions that are duplicates of ranges
        // already in other received distributions
        // Remainder distributions (created by current holder, issued to current holder)
        // are duplicates
        // and shouldn't be counted as separate "received" distributions
        List<Distribution> received = new java.util.ArrayList<>();
        for (Distribution dist : receivedFiltered) {
            boolean isDuplicateRemainder = false;
            // Check if this is a remainder distribution (created by empId, issued to empId)
            Integer distCreatedBy = dist.getCreated_by();
            Integer distIssuedTo = dist.getIssued_to_emp_id();
            if (distCreatedBy != null && distCreatedBy.intValue() == empId &&
                    distIssuedTo != null && distIssuedTo.equals(empId)) {
                // This might be a remainder distribution - check if its range is already
                // covered by another received distribution
                int distStart = (int) dist.getAppStartNo();
                int distEnd = (int) dist.getAppEndNo();
                for (Distribution otherDist : receivedFiltered) {
                    Integer otherDistId = otherDist.getAppDistributionId();
                    Integer distId = dist.getAppDistributionId();
                    if (otherDistId != null && distId != null &&
                            !otherDistId.equals(distId)) {
                        int otherStart = (int) otherDist.getAppStartNo();
                        int otherEnd = (int) otherDist.getAppEndNo();
                        // If this distribution's range is completely within another distribution's
                        // range, it's a duplicate remainder
                        if (otherStart <= distStart && otherEnd >= distEnd) {
                            isDuplicateRemainder = true;
                            System.out.println("DEBUG DGM: Excluding duplicate remainder distribution - ID: " +
                                    distId + ", Range: " + distStart + "-" + distEnd +
                                    " (duplicate of distribution ID: " + otherDistId +
                                    ", Range: " + otherStart + "-" + otherEnd + ")");
                            break;
                        }
                    }
                }
            }
            if (!isDuplicateRemainder) {
                received.add(dist);
            }
        }

        System.out.println("DEBUG DGM: rebuildBalancesFromDistributions - Employee: " + empId +
                ", Received Distributions (after amount filter): " + received.size() +
                ", Filter Amount: " + amount);
        for (Distribution d : received) {
            System.out.println("  - Distribution ID: " + d.getAppDistributionId() +
                    ", Range: " + d.getAppStartNo() + "-" + d.getAppEndNo() +
                    ", Count: " + d.getTotalAppCount() +
                    ", Created By: " + d.getCreated_by());
        }

        // CRITICAL: Find the original creator from received distributions
        // The original creator is who first gave apps to this employee
        // IMPORTANT: Skip remainder distributions (created_by != issued_to_emp_id)
        // Remainder distributions have created_by set to the current holder (who is
        // reverting),
        // not the original creator. We need to find the original distribution where
        // created_by is the original creator and issued_to_emp_id is the receiver
        // (empId)
        Integer originalCreatorId = null;
        if (!received.isEmpty()) {
            // Find the original distribution (not a remainder from take-back)
            // Remainder distributions: created_by != issued_to_emp_id (created by current
            // holder, issued to creator)
            // Original distributions: created_by is the original creator, issued_to_emp_id
            // is the receiver (empId)
            for (Distribution dist : received) {
                Integer distCreatedBy = dist.getCreated_by();
                Integer distIssuedTo = dist.getIssued_to_emp_id();

                // Skip remainder distributions: if created_by != issued_to_emp_id, it's likely
                // a remainder
                // Original distributions typically have created_by as the original creator
                // and issued_to_emp_id as the receiver (empId)
                if (distCreatedBy != null && distIssuedTo != null &&
                        distIssuedTo.equals(empId) && !distCreatedBy.equals(empId)) {
                    // This is likely an original distribution (not a remainder)
                    originalCreatorId = distCreatedBy;
                    System.out.println("DEBUG DGM: Found original creator from distribution ID: " +
                            dist.getAppDistributionId() + ", created_by: " + originalCreatorId);
                    break;
                }
            }

            // If no original distribution found, use the first one (fallback)
            if (originalCreatorId == null) {
                originalCreatorId = received.get(0).getCreated_by();
                System.out.println(
                        "DEBUG DGM: Using first distribution's created_by as original creator: " + originalCreatorId);
            } else {
                System.out.println("DEBUG DGM: Original creator (from received distributions): " + originalCreatorId);
            }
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
                "DEBUG DGM: Using actualCreatedBy: " + actualCreatedBy + " (original creator who first gave apps)");

        // 3. Get ALL Distributions GIVEN AWAY by this user
        List<Distribution> allGivenAway = distributionRepository.findByCreatedByAndYear(empId, acYearId);

        // CRITICAL: Filter out remainder distributions that stay with the holder
        // These are created by empId and issued to empId (remainder that stays with
        // holder)
        // They represent apps that remain with the holder after a partial revert, not
        // apps given away
        allGivenAway = allGivenAway.stream()
                .filter(dist -> {
                    Integer distCreatedBy = dist.getCreated_by();
                    Integer distIssuedTo = dist.getIssued_to_emp_id();
                    boolean isCreatedByEmpId = distCreatedBy != null && distCreatedBy.intValue() == empId;
                    boolean isIssuedToEmpId = distIssuedTo != null && distIssuedTo.equals(empId);

                    // Check if it's a Campus sub-distribution (Type 4) - these should be counted as
                    // "given away"
                    boolean isCampusType = dist.getIssuedToType() != null &&
                            dist.getIssuedToType().getAppIssuedId() == 4;

                    // Exclude if it's a remainder that stays with holder (created by empId, issued
                    // to empId, not Campus)
                    if (isCreatedByEmpId && isIssuedToEmpId && !isCampusType) {
                        System.out.println(
                                "DEBUG DGM: Filtering out remainder distribution that stays with holder - ID: " +
                                        dist.getAppDistributionId() + ", Range: " + dist.getAppStartNo() + "-"
                                        + dist.getAppEndNo() +
                                        " (created by " + empId + ", issued to " + empId + ")");
                        return false;
                    }
                    return true;
                })
                .collect(java.util.stream.Collectors.toList());

        // 3b. Also find distributions that OVERLAP with received ranges but have
        // different issued_to_emp_id
        // This catches cases where Admin/Zone updated and transferred apps away from
        // this DGM
        // Example: Admin/Zone updates DGM's distribution, taking apps and giving to
        // another DGM/Campus
        // The new distribution has created_by = Admin/Zone, but it overlaps with DGM's
        // received range
        // CRITICAL: Only count as "taken away" if the overlapping distribution was
        // created AFTER the received distribution
        // OR if it represents apps that were actually taken from this DGM's original
        // range
        List<Distribution> overlappingTakenAway = new java.util.ArrayList<>();
        // 3c. Also find SUB-DISTRIBUTIONS (DGM→Campus) that fall within received ranges
        // Example: DGM 4035 gave to Campus 4373, and Campus 4373 has those apps
        // The Campus distribution should be counted as "given away" from DGM's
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
                // AND it must represent apps that were actually taken from this DGM
                int overlapStart = (int) overlap.getAppStartNo();
                int overlapEnd = (int) overlap.getAppEndNo();

                // Check if this overlap is actually WITHIN the received range (overlap is
                // subset of received)
                // This means: overlap.start >= receivedStart AND overlap.end <= receivedEnd
                boolean isWithinReceivedRange = overlapStart >= receivedStart && overlapEnd <= receivedEnd;

                // CRITICAL: EXCLUDE if the overlap CONTAINS the received range (remainder
                // distributions)
                // Example: Received: 2875052-2875076, Overlap: 2875002-2875101 (remainder for
                // another DGM)
                // This should NOT be counted as "given away" for this DGM
                boolean overlapContainsReceived = overlapStart <= receivedStart && overlapEnd >= receivedEnd;

                // Check if it was created by Admin/Zone (represents a transfer/update)
                boolean isAdminOrZoneTransfer = overlap.getCreated_by() != empId &&
                        overlap.getIssuedByType() != null &&
                        (overlap.getIssuedByType().getAppIssuedId() == 1 || // Admin/CO type
                                overlap.getIssuedByType().getAppIssuedId() == 2); // Zone type

                // CRITICAL: Exclude distributions that were received BACK (take-back scenario)
                // If the overlap's issued_to_emp_id equals empId, it means apps were returned
                // to this employee
                // This should NOT be counted as "given away"
                boolean isReceivedBack = overlap.getIssued_to_emp_id() != null &&
                        overlap.getIssued_to_emp_id().equals(empId);

                // Get created_by value for null-safe comparison
                Integer overlapCreatedBy = overlap.getCreated_by();
                boolean isCreatedByEmpId = overlapCreatedBy != null && overlapCreatedBy.intValue() == empId;

                // CRITICAL: Exclude remainder distributions created during take-back
                // Remainder distributions are created by the original issuer (empId) but issued
                // to someone else
                // They represent the untaken portion during a partial take-back, not apps given
                // away
                boolean isRemainderFromTakeBack = isCreatedByEmpId &&
                        overlap.getIssued_to_emp_id() != null &&
                        !overlap.getIssued_to_emp_id().equals(empId) &&
                        isWithinReceivedRange;

                // Check if this is a sub-distribution (DGM→Campus) within our range
                // Sub-distributions are created by this DGM and fall within our received range
                // CRITICAL: Verify that the Campus distribution was created by this DGM
                boolean isSubDistribution = false;
                if (isWithinReceivedRange && !overlapContainsReceived && isCreatedByEmpId) {
                    // Check if it's a Campus type distribution (Type 4) created by this DGM
                    boolean isCampusType = overlap.getIssuedToType() != null &&
                            overlap.getIssuedToType().getAppIssuedId() == 4; // Campus type

                    // If created by this DGM and is Campus type, it's a sub-distribution
                    isSubDistribution = isCampusType;
                }

                // CRITICAL: Exclude remainder distributions that stay with the holder
                // These are created by empId and issued to empId (remainder that stays with
                // holder)
                // They represent apps that remain with the holder after a partial revert, not
                // apps given away
                // NOTE: This check must come AFTER isSubDistribution is defined
                boolean isRemainderStaysWithHolder = isCreatedByEmpId &&
                        overlap.getIssued_to_emp_id() != null &&
                        overlap.getIssued_to_emp_id().equals(empId) &&
                        isWithinReceivedRange &&
                        !isSubDistribution; // Don't exclude Campus sub-distributions

                // Only count as "taken away" if:
                // 1. The overlap is WITHIN the received range (subset), AND
                // 2. It was created by Admin/Zone (transfer), AND
                // 3. It does NOT contain the received range (exclude remainders), AND
                // 4. It is NOT a distribution received back (take-back), AND
                // 5. It is NOT a remainder from take-back, AND
                // 6. It is NOT a remainder that stays with holder
                boolean shouldCountAsTakenAway = isWithinReceivedRange &&
                        isAdminOrZoneTransfer &&
                        !overlapContainsReceived &&
                        !isReceivedBack &&
                        !isRemainderFromTakeBack &&
                        !isRemainderStaysWithHolder;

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
                        System.out.println("DEBUG DGM: Found overlapping distribution taken away - ID: " +
                                overlap.getAppDistributionId() + ", Range: " +
                                overlap.getAppStartNo() + "-" + overlap.getAppEndNo() +
                                ", Issued to: " + overlap.getIssued_to_emp_id() +
                                ", Created by: " + overlap.getCreated_by() +
                                ", IsWithinReceived: " + isWithinReceivedRange +
                                ", IsAdminOrZoneTransfer: " + isAdminOrZoneTransfer +
                                ", OverlapContainsReceived: " + overlapContainsReceived);
                    } else if (isSubDistribution) {
                        // This is a sub-distribution (DGM→Campus) that falls within our range
                        subDistributionsTakenAway.add(overlap);
                        System.out.println("DEBUG DGM: Found sub-distribution taken away - ID: " +
                                overlap.getAppDistributionId() + ", Range: " +
                                overlap.getAppStartNo() + "-" + overlap.getAppEndNo() +
                                ", Issued to: " + overlap.getIssued_to_emp_id() +
                                ", Created by: " + overlap.getCreated_by() +
                                ", Type: Campus" +
                                " (sub-distribution within DGM's range)");
                    } else {
                        String exclusionReason = "";
                        if (isReceivedBack) {
                            exclusionReason = " (received back - not given away)";
                        } else if (isRemainderFromTakeBack) {
                            exclusionReason = " (remainder from take-back - not given away)";
                        } else if (isRemainderStaysWithHolder) {
                            exclusionReason = " (remainder stays with holder - not given away)";
                        } else {
                            exclusionReason = " (not taken from this DGM)";
                        }
                        System.out.println("DEBUG DGM: Excluding overlapping distribution - ID: " +
                                overlap.getAppDistributionId() + ", Range: " +
                                overlap.getAppStartNo() + "-" + overlap.getAppEndNo() +
                                ", Issued to: " + overlap.getIssued_to_emp_id() +
                                ", Created by: " + overlap.getCreated_by() +
                                ", IsWithinReceived: " + isWithinReceivedRange +
                                ", IsAdminOrZoneTransfer: " + isAdminOrZoneTransfer +
                                ", OverlapContainsReceived: " + overlapContainsReceived +
                                ", IsReceivedBack: " + isReceivedBack +
                                ", IsRemainderFromTakeBack: " + isRemainderFromTakeBack +
                                ", IsRemainderStaysWithHolder: " + isRemainderStaysWithHolder +
                                exclusionReason);
                    }
                }
            }
        }

        // 4. Combine all lists and filter by amount
        // NOTE: BalanceTrack represents AVAILABLE stock for distribution
        // So ALL distributions (including Campus Type 4) ARE subtracted
        // because they're no longer available for the DGM to distribute
        // The Distribution table shows total holdings (including what's with Campus)
        // But BalanceTrack shows what's actually available to distribute
        List<Distribution> givenAway = new java.util.ArrayList<>(allGivenAway);
        givenAway.addAll(overlappingTakenAway);
        givenAway.addAll(subDistributionsTakenAway); // Include sub-distributions (DGM→Campus, etc.)
        givenAway = givenAway.stream()
                .filter(d -> d.getAmount() != null && Math.abs(d.getAmount() - amount) < 0.01)
                // CRITICAL: Also filter out remainder distributions that stay with the holder
                // These might have slipped through from overlappingTakenAway or
                // subDistributionsTakenAway
                .filter(d -> {
                    Integer distCreatedBy = d.getCreated_by();
                    Integer distIssuedTo = d.getIssued_to_emp_id();
                    boolean isCreatedByEmpId = distCreatedBy != null && distCreatedBy.intValue() == empId;
                    boolean isIssuedToEmpId = distIssuedTo != null && distIssuedTo.equals(empId);

                    // Check if it's a Campus sub-distribution (Type 4) - these should be counted as
                    // "given away"
                    boolean isCampusType = d.getIssuedToType() != null &&
                            d.getIssuedToType().getAppIssuedId() == 4;

                    // Exclude if it's a remainder that stays with holder (created by empId, issued
                    // to empId, not Campus)
                    if (isCreatedByEmpId && isIssuedToEmpId && !isCampusType) {
                        System.out.println(
                                "DEBUG DGM: Filtering out remainder distribution that stays with holder from givenAway - ID: "
                                        +
                                        d.getAppDistributionId() + ", Range: " + d.getAppStartNo() + "-"
                                        + d.getAppEndNo() +
                                        " (created by " + empId + ", issued to " + empId + ")");
                        return false;
                    }
                    return true;
                })
                .sorted((d1, d2) -> Long.compare(d1.getAppStartNo(), d2.getAppStartNo()))
                .toList();

        System.out.println("DEBUG DGM: rebuildBalancesFromDistributions - Employee: " + empId
                + ", Given Away Distributions: " + givenAway.size());
        for (Distribution d : givenAway) {
            System.out.println("  - Distribution ID: " + d.getAppDistributionId() +
                    ", Range: " + d.getAppStartNo() + "-" + d.getAppEndNo() +
                    ", Created By: " + d.getCreated_by() +
                    ", Issued To: " + d.getIssued_to_emp_id() +
                    ", Type: " + (d.getIssuedToType() != null ? d.getIssuedToType().getAppIssuedId() : "null"));
        }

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
            System.out.println("DEBUG DGM: Excluding " + excludedFromReuse.size() +
                    " balance track record(s) from reuse pool (different created_by):");
            for (BalanceTrack excluded : excludedFromReuse) {
                System.out.println("  - Record ID: " + excluded.getAppBalanceTrkId() +
                        ", created_by: " + excluded.getCreatedBy() +
                        " (expected created_by: " + actualCreatedBy + ")");
            }
        }
        System.out.println("DEBUG DGM: Reusing " + matchingCreatedBy.size() +
                " balance track record(s) with matching created_by=" + actualCreatedBy);

        // Use a LinkedList for easy removal/popping
        java.util.LinkedList<BalanceTrack> reusePool = new java.util.LinkedList<>(matchingCreatedBy);

        boolean atLeastOneActiveRowCreated = false;

        // 7. Calculate remaining ranges
        if (received.isEmpty()) {
            System.out.println("⚠️ WARNING DGM: No received distributions found for Employee " + empId +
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

                // CRITICAL: Double-check that the reused record was created by the correct
                // creator
                Integer recordCreatedBy = nb.getCreatedBy();
                if (recordCreatedBy == null || recordCreatedBy.intValue() != actualCreatedBy) {
                    System.out.println("--- LOG: ⚠️ Skipping reuse - Record ID: " + nb.getAppBalanceTrkId() +
                            " was created by " + recordCreatedBy + " (expected: " + actualCreatedBy + ")");
                    // Don't reuse this record - create a new one instead
                    nb = createNewBalanceTrack(empId, acYearId, typeId, actualCreatedBy);
                    nb.setAmount(amount);
                } else {
                    System.out.println("--- LOG: ✅ Reusing record ID: " + nb.getAppBalanceTrkId() +
                            " (created_by=" + actualCreatedBy + ")");
                }
            } else {
                nb = createNewBalanceTrack(empId, acYearId, typeId, actualCreatedBy);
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
        } else {
            // COLLECT ALL remaining ranges from ALL received distributions first
            List<int[]> allRemainingRanges = new java.util.ArrayList<>();

            for (Distribution receivedDist : received) {
                int receivedStart = (int) receivedDist.getAppStartNo();
                int receivedEnd = (int) receivedDist.getAppEndNo();

                System.out
                        .println("DEBUG DGM: Processing received distribution: " + receivedStart + " - " + receivedEnd);

                // Find overlapping given away ranges
                // CRITICAL: If the received distribution is a remainder distribution that stays
                // with holder,
                // we should NOT subtract overlaps with Campus distributions, because the
                // remainder
                // represents apps that DGM still has after a partial revert
                List<int[]> givenAwayRanges = new java.util.ArrayList<>();
                boolean isRemainderThatStaysWithHolder = false;
                Integer receivedCreatedBy = receivedDist.getCreated_by();
                Integer receivedIssuedTo = receivedDist.getIssued_to_emp_id();
                if (receivedCreatedBy != null && receivedCreatedBy.intValue() == empId &&
                        receivedIssuedTo != null && receivedIssuedTo.equals(empId)) {
                    // This is a remainder distribution created by DGM and issued to DGM
                    // Check if it's NOT a Campus sub-distribution (Type 4)
                    boolean isCampusType = receivedDist.getIssuedToType() != null &&
                            receivedDist.getIssuedToType().getAppIssuedId() == 4;
                    if (!isCampusType) {
                        isRemainderThatStaysWithHolder = true;
                        System.out.println("DEBUG DGM: Received distribution " + receivedDist.getAppDistributionId() +
                                " (Range: " + receivedStart + "-" + receivedEnd +
                                ") is a remainder that stays with holder - will preserve its range");
                    }
                }

                for (Distribution given : givenAway) {
                    int givenStart = (int) given.getAppStartNo();
                    int givenEnd = (int) given.getAppEndNo();

                    // Check if given away range overlaps with received range
                    if (givenStart <= receivedEnd && givenEnd >= receivedStart) {
                        // CRITICAL: If this is a remainder distribution that stays with holder,
                        // only subtract overlaps with distributions that were actually given away
                        // (not Campus distributions that were already distributed before the revert)
                        boolean shouldSubtractOverlap = true;
                        if (isRemainderThatStaysWithHolder) {
                            // For remainder distributions, only subtract if the given away distribution
                            // was created AFTER the remainder distribution, or if it's a revert
                            // distribution
                            // (issued to Admin/Zone, not Campus)
                            Integer givenCreatedBy = given.getCreated_by();
                            boolean isGivenToCampus = given.getIssuedToType() != null &&
                                    given.getIssuedToType().getAppIssuedId() == 4;

                            // Don't subtract Campus distributions from remainder distributions
                            // because the remainder represents apps that DGM still has
                            if (isGivenToCampus && givenCreatedBy != null && givenCreatedBy.intValue() == empId) {
                                shouldSubtractOverlap = false;
                                System.out.println("DEBUG DGM: NOT subtracting Campus distribution "
                                        + given.getAppDistributionId() +
                                        " (Range: " + givenStart + "-" + givenEnd +
                                        ") from remainder distribution " + receivedDist.getAppDistributionId() +
                                        " because remainder represents apps DGM still has");
                            }
                        }

                        if (shouldSubtractOverlap) {
                            // Calculate overlap
                            int overlapStart = Math.max(givenStart, receivedStart);
                            int overlapEnd = Math.min(givenEnd, receivedEnd);
                            givenAwayRanges.add(new int[] { overlapStart, overlapEnd });
                            System.out.println("DEBUG DGM: Found overlap - Given away: " + givenStart + "-" + givenEnd +
                                    ", Overlaps with received: " + overlapStart + "-" + overlapEnd);
                        }
                    }
                }

                // Calculate remaining ranges (received minus given away)
                List<int[]> remainingRanges = calculateRemainingRanges(receivedStart, receivedEnd, givenAwayRanges);

                // Add to all remaining ranges
                allRemainingRanges.addAll(remainingRanges);
            }

            // MERGE contiguous remaining ranges across all received distributions
            if (!allRemainingRanges.isEmpty()) {
                // CRITICAL: First deduplicate identical ranges to prevent double-counting
                // This handles cases where remainder distributions from take-back produce
                // the same remaining range as the original distribution
                List<int[]> deduplicatedRanges = new java.util.ArrayList<>();
                for (int[] range : allRemainingRanges) {
                    boolean isDuplicate = false;
                    for (int[] existing : deduplicatedRanges) {
                        if (existing[0] == range[0] && existing[1] == range[1]) {
                            // Identical range already exists - skip to prevent double-counting
                            isDuplicate = true;
                            System.out.println("DEBUG DGM: Skipping duplicate range: " + range[0] + "-" + range[1]);
                            break;
                        }
                    }
                    if (!isDuplicate) {
                        deduplicatedRanges.add(range);
                    }
                }

                // Sort by start number
                deduplicatedRanges.sort((a, b) -> Integer.compare(a[0], b[0]));

                // Merge contiguous ranges
                List<int[]> mergedRanges = new java.util.ArrayList<>();
                for (int[] range : deduplicatedRanges) {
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

                System.out.println("DEBUG DGM: Deduplicated " + allRemainingRanges.size() + " remaining ranges to " +
                        deduplicatedRanges.size() + " unique range(s), then merged into " +
                        mergedRanges.size() + " contiguous range(s)");

                // Create/Reuse balance tracks for merged remaining ranges
                for (int[] range : mergedRanges) {
                    int remainingStart = range[0];
                    int remainingEnd = range[1];
                    int remainingCount = remainingEnd - remainingStart + 1;

                    // CRITICAL: First check if a record already exists for this exact range
                    // This prevents creating duplicates when revert logic has already created a
                    // record
                    // NOTE: Check by range first, regardless of created_by, to find records created
                    // during revert
                    BalanceTrack existingRecordForRange = null;
                    List<BalanceTrack> allCurrentRecords = balanceTrackRepository
                            .findActiveBalancesByEmpAndAmount(acYearId, empId, amount);
                    for (BalanceTrack existing : allCurrentRecords) {
                        Integer existingFrom = existing.getAppFrom();
                        Integer existingTo = existing.getAppTo();
                        if (existingFrom != null && existingTo != null &&
                                existingFrom.equals(remainingStart) && existingTo.equals(remainingEnd)) {
                            // Found a record with matching range - use it regardless of created_by
                            // This handles the case where revert logic created records with original
                            // creator's ID
                            existingRecordForRange = existing;
                            Integer existingCreatedBy = existing.getCreatedBy();
                            System.out.println("--- LOG: ✅ Found existing record ID: " + existing.getAppBalanceTrkId() +
                                    " for range " + remainingStart + "-" + remainingEnd +
                                    " (created_by=" + existingCreatedBy + ", will preserve)");
                            break;
                        }
                    }

                    BalanceTrack nb;
                    if (existingRecordForRange != null) {
                        // Record already exists for this exact range - update it instead of creating
                        // duplicate
                        nb = existingRecordForRange;
                        // CRITICAL: Update created_by to match actualCreatedBy if it's different
                        // This handles cases where records were created during reverts with wrong
                        // created_by
                        // (e.g., Campus→DGM revert created records with created_by=Admin, but they
                        // should be created_by=DGM)
                        Integer existingCreatedBy = nb.getCreatedBy();
                        if (existingCreatedBy == null || existingCreatedBy.intValue() != actualCreatedBy) {
                            nb.setCreatedBy(actualCreatedBy);
                            System.out.println("--- LOG: ✅ Updating existing record ID: " + nb.getAppBalanceTrkId() +
                                    " for range " + remainingStart + "-" + remainingEnd +
                                    " (created_by changed from " + existingCreatedBy + " to " + actualCreatedBy + ")");
                        } else {
                            System.out.println("--- LOG: ✅ Updating existing record ID: " + nb.getAppBalanceTrkId() +
                                    " for range " + remainingStart + "-" + remainingEnd +
                                    " (created_by=" + nb.getCreatedBy() + " - preserved)");
                        }
                        // Remove from reusePool if it's there to avoid reusing it for another range
                        Integer existingRecordId = nb.getAppBalanceTrkId();
                        if (existingRecordId != null) {
                            reusePool.removeIf(b -> {
                                Integer bId = b.getAppBalanceTrkId();
                                return bId != null && bId.equals(existingRecordId);
                            });
                        }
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
                            nb = createNewBalanceTrack(empId, acYearId, typeId, actualCreatedBy);
                            nb.setAmount(amount);
                        } else {
                            System.out.println("--- LOG: ✅ Reusing record ID: " + nb.getAppBalanceTrkId() +
                                    " (created_by=" + actualCreatedBy + ")");
                        }
                    } else {
                        nb = createNewBalanceTrack(empId, acYearId, typeId, actualCreatedBy);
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
                    if (remainingCount <= 0) {
                        nb.setAppFrom(0);
                        nb.setAppTo(0);
                    } else {
                        nb.setAppFrom(remainingStart);
                        nb.setAppTo(remainingEnd);
                    }
                    nb.setIsActive(1);

                    BalanceTrack saved = balanceTrackRepository.saveAndFlush(nb);
                    atLeastOneActiveRowCreated = true;

                    System.out.println("DEBUG DGM: Updated/Created balance row - AppFrom: " + saved.getAppFrom() +
                            ", AppTo: " + saved.getAppTo() + ", Count: " + saved.getAppAvblCnt() +
                            ", IsActive: " + saved.getIsActive());
                }
            }
        }

        // FINAL CHECK: If after processing everything, we have NO active rows (all
        // stock given away)
        if (!atLeastOneActiveRowCreated) {
            System.out.println("DEBUG DGM: All stock distributed. Ensuring one active zero-balance row.");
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
                    nb = createNewBalanceTrack(empId, acYearId, typeId, actualCreatedBy);
                    nb.setAmount(amount);
                } else {
                    System.out.println("--- LOG: ✅ Reusing record ID: " + nb.getAppBalanceTrkId() +
                            " (created_by=" + actualCreatedBy + ")");
                }
            } else {
                nb = createNewBalanceTrack(empId, acYearId, typeId, actualCreatedBy);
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

        // CRITICAL: Inactivate any active records created by a different creator
        // These are old records that are no longer valid
        List<BalanceTrack> allActiveRecords = balanceTrackRepository.findActiveBalancesByEmpAndAmount(acYearId, empId,
                amount);
        for (BalanceTrack record : allActiveRecords) {
            Integer recordCreatedBy = record.getCreatedBy();
            if (recordCreatedBy == null || recordCreatedBy.intValue() != actualCreatedBy) {
                // This record was created by a different creator - inactivate it
                record.setIsActive(0);
                balanceTrackRepository.saveAndFlush(record);
                System.out.println("--- LOG: ⚠️ Inactivated record ID: " + record.getAppBalanceTrkId() +
                        " (created_by=" + recordCreatedBy + ", expected: " + actualCreatedBy + ")");
            }
        }

        // DEACTIVATE REMAINING POOL (Clean up unused rows)
        while (!reusePool.isEmpty()) {
            BalanceTrack unused = reusePool.poll();
            unused.setIsActive(0);
            balanceTrackRepository.saveAndFlush(unused);
            System.out.println("DEBUG DGM: Deactivating unused old balance row ID: " + unused.getAppBalanceTrkId());
        }

        // Final flush
        balanceTrackRepository.flush();
        System.out.println("DEBUG DGM: Rebuilt balance rows for employee " + empId + " with amount " + amount);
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

    /**
     * Helper to create a new active Distribution record based on an existing one
     * but setting the new IssuedToEmpId (the old receiver) and setting IsActive=1.
     */
    private Distribution createRemainderDistribution(Distribution originalDist, int receiverId) {
        Distribution remainderDistribution = new Distribution();
        // Copy most fields from the original distribution
        mapExistingToNewDistribution(remainderDistribution, originalDist);

        // Set specific fields for the remainder
        remainderDistribution.setIssued_to_emp_id(receiverId); // Stays with the OLD receiver
        remainderDistribution.setIsActive(1);

        // Note: The range and count will be set by the caller
        return remainderDistribution;
    }

    // FIX: Added 4th parameter 'int issuedToId'
    private void mapDtoToDistribution(Distribution distribution, FormSubmissionDTO formDto, int issuedById,
            int issuedToId) {

        int appNoFrom = Integer.parseInt(formDto.getApplicationNoFrom());
        int appNoTo = Integer.parseInt(formDto.getApplicationNoTo());

        // Map Basic Fields
        academicYearRepository.findById(formDto.getAcademicYearId()).ifPresent(distribution::setAcademicYear);
        zoneRepository.findById(formDto.getZoneId()).ifPresent(distribution::setZone);
        campusRepository.findById(formDto.getCampusId()).ifPresent(distribution::setCampus);

        cityRepository.findById(formDto.getCityId()).ifPresent(city -> {
            distribution.setCity(city);
            if (city.getDistrict() != null) {
                distribution.setDistrict(city.getDistrict());
                if (city.getDistrict().getState() != null) {
                    distribution.setState(city.getDistrict().getState());
                }
            }
        });

        // --- FIX: Use the passed arguments for Types ---
        appIssuedTypeRepository.findById(issuedById).ifPresent(distribution::setIssuedByType);
        appIssuedTypeRepository.findById(issuedToId).ifPresent(distribution::setIssuedToType);
        // ----------------------------------------------

        distribution.setAppStartNo(appNoFrom);
        distribution.setAppEndNo(appNoTo);
        distribution.setTotalAppCount(formDto.getRange());
        distribution.setAmount(formDto.getApplication_Amount());

        // Fix for Date (Always use Now to prevent nulls)
        distribution.setIssueDate(LocalDateTime.now());

        distribution.setIsActive(1);
        distribution.setCreated_by(formDto.getUserId());

        // Note: We set issued_to_emp_id in the main method, not here.
    }

    private void mapExistingToNewDistribution(Distribution newDist, Distribution oldDist) {
        // ... (Copy standard fields) ...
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
        nb.setEmployee(employeeRepository.findById(employeeId).orElseThrow());
        nb.setAcademicYear(academicYearRepository.findById(academicYearId).orElseThrow());
        nb.setIssuedByType(appIssuedTypeRepository.findById(typeId).orElseThrow());
        nb.setAppAvblCnt(0);
        nb.setIsActive(1);
        nb.setCreatedBy(createdBy);
        nb.setIssuedToProId(null); // Strict Validation for Employee
        return nb;
    }

    /**
     * Validates that the sender (userId) actually owns the requested application
     * range.
     * Checks BalanceTrack for Zone/DGM employees or AdminApp for Admin/CO
     * employees.
     * Also validates that the amount matches available balances.
     *
     * @param formDto The form submission DTO containing the range to validate
     * @throws RuntimeException if the requested range is not available, with
     *                          details of available ranges
     */
    private void validateSenderHasAvailableRange(@NonNull FormSubmissionDTO formDto) {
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
                // No balance track records - fall back to distribution table logic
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
                    availableCount = requestedCount; // Assume available if within range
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

        System.out.println("=== GET BALANCE TRACKS FOR DISTRIBUTION - DgmService ===");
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
                .collect(java.util.stream.Collectors.toList());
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

}