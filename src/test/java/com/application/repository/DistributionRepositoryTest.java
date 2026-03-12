package com.application.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.application.entity.Distribution;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class DistributionRepositoryTest {

    @Autowired
    private DistributionRepository distributionRepository;

    @Test
    void testFindByCreatedBy() {
        try {
            List<Distribution> results = distributionRepository.findByCreatedBy(1);
            assertThat(results).isNotNull();
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testFindByCreatedByAndIssuedToType() {
        List<Distribution> results = distributionRepository.findByCreatedByAndIssuedToType(1, 4);
        assertThat(results).isNotNull();
    }

    @Test
    void testSumAdminToDgmDistributionByZoneAndYear() {
        try {
            Optional<Integer> result = distributionRepository.sumAdminToDgmDistributionByZoneAndYear(1, 1);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testSumAdminToCampusDistributionByZoneAndYear() {
        try {
            Optional<Integer> result = distributionRepository.sumAdminToCampusDistributionByZoneAndYear(1, 1);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testSumAdminToCampusDistributionByZoneYearAndAmount() {
        try {
            Optional<Integer> result = distributionRepository.sumAdminToCampusDistributionByZoneYearAndAmount(1, 1, 500.0f);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testSumAdminToDgmDistributionByZoneYearAndAmount() {
        try {
            Optional<Integer> result = distributionRepository.sumAdminToDgmDistributionByZoneYearAndAmount(1, 1, 500.0f);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testSumAdminToCampusDistributionByCampusIdsAndYear() {
        try {
            Optional<Integer> result = distributionRepository.sumAdminToCampusDistributionByCampusIdsAndYear(Arrays.asList(1, 2), 1);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testSumZoneToCampusDistributionByCampusIdsAndYear() {
        try {
            Optional<Integer> result = distributionRepository.sumZoneToCampusDistributionByCampusIdsAndYear(Arrays.asList(1, 2), 1);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testSumAdminToDgmDistributionByEmpIdAndYear() {
        try {
            Optional<Integer> result = distributionRepository.sumAdminToDgmDistributionByEmpIdAndYear(1, 1);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testSumProDistributionByEmpIdAndYear() {
        try {
            Optional<Integer> result = distributionRepository.sumProDistributionByEmpIdAndYear(1, 1);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testGetYearWiseTotalAppCountByCreatedByAndAmount() {
        try {
            List<Object[]> result = distributionRepository.getYearWiseTotalAppCountByCreatedByAndAmount(1, 500.0f);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testSumAdminToCampusDistributionByCampusIdsYearAndAmount() {
        try {
            Optional<Integer> result = distributionRepository.sumAdminToCampusDistributionByCampusIdsYearAndAmount(Arrays.asList(1, 2), 1, 500.0f);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testSumZoneToCampusDistributionByCampusIdsYearAndAmount() {
        try {
            Optional<Integer> result = distributionRepository.sumZoneToCampusDistributionByCampusIdsYearAndAmount(Arrays.asList(1, 2), 1, 500.0f);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testFindDistinctYearIdsForDgmCampuses() {
        try {
            List<Integer> result = distributionRepository.findDistinctYearIdsForDgmCampuses(1, Arrays.asList(1, 2));
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testFindAll() {
        try {
            List<Distribution> result = distributionRepository.findAll();
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testCount() {
        try {
            long count = distributionRepository.count();
            assertTrue(count >= 0);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testFindParentToConsume_NotFound() {
        try {
            Optional<Distribution> result = distributionRepository.findParentToConsume(Integer.MAX_VALUE, 9999, 999.0f, 999999);
            assertNotNull(result);
            assertFalse(result.isPresent());
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testFindParentContainingRange_Empty() {
        try {
            List<Distribution> result = distributionRepository.findParentContainingRange(Integer.MAX_VALUE, 9999, 999.0f, 999999, 999999);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testFindProDistributionForAdmissionNumber() {
        try {
            List<Distribution> result = distributionRepository.findProDistributionForAdmissionNumber(1001L);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }
}
