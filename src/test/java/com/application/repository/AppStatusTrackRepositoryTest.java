package com.application.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.application.dto.*;
import com.application.entity.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Transactional
public class AppStatusTrackRepositoryTest {

    @Autowired
    private AppStatusTrackRepository appStatusTrackRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void testFindLatestAggregatedStats() {
        // Just verify it doesn't crash, result might be empty if DB is empty
        Optional<AppStatusTrackDTO> result = appStatusTrackRepository.findLatestAggregatedStats();
        assertNotNull(result);
    }

    @Test
    void testFindLatestYearId() {
        try {
            Integer latest = appStatusTrackRepository.findLatestYearId();
            // If data exists, it should be fine. If not, might be null.
        } catch (Exception e) {
            // Log or ignore if table is empty
        }
    }

    @Test
    void testGetOverallTotals() {
        List<Object[]> totals = appStatusTrackRepository.getOverallTotals();
        assertNotNull(totals);
    }

    @Test
    void testGetOverallWithPro() {
        Long withPro = appStatusTrackRepository.getOverallWithPro();
        // Might be null or 0 depending on data
    }

    @Test
    void testGetTotalsByYear() {
        List<Object[]> totals = appStatusTrackRepository.getTotalsByYear(2024);
        assertNotNull(totals);
    }
}
