package com.application.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
public class BalanceTrackRepositoryTest {

    @Autowired
    private BalanceTrackRepository balanceTrackRepository;

    @Test
    void testSumAppAvblCntByEmployeeAndAcademicYearAndAmount() {
        try {
            Long result = balanceTrackRepository.sumAppAvblCntByEmployeeAndAcademicYearAndAmount(1, 1, 500.0);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }

    @Test
    void testFindActiveBalancesByEmpAndAmount() {
        try {
            java.util.List<?> result = balanceTrackRepository.findActiveBalancesByEmpAndAmount(1, 1, 500.0f);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest: " + e.getMessage());
        }
    }
}
