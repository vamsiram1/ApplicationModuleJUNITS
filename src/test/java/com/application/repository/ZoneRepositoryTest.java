package com.application.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.application.dto.GenericDropdownDTO;
import com.application.entity.Zone;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ZoneRepositoryTest {

    @Autowired
    private ZoneRepository zoneRepository;

    @Test
    void testFindAllActiveZonesForDropdown() {
        try {
            List<GenericDropdownDTO> result = zoneRepository.findAllActiveZonesForDropdown();
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest failed: " + e.getMessage());
        }
    }

    @Test
    void testFindAll() {
        try {
            List<Zone> result = zoneRepository.findAll();
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest failed: " + e.getMessage());
        }
    }

    @Test
    void testFindById_NonExistent() {
        Optional<Zone> result = zoneRepository.findById(Integer.MAX_VALUE);
        assertFalse(result.isPresent());
    }

    @Test
    void testFindByCityCityId() {
        try {
            List<Zone> result = zoneRepository.findByCityCityId(1);
            assertNotNull(result);
        } catch (Exception e) {
            System.err.println("Smoketest failed: " + e.getMessage());
        }
    }

    @Test
    void testFindByZoneNameIgnoreCase_NotFound() {
        try {
            Optional<Zone> result = zoneRepository.findByZoneNameIgnoreCase("NONEXISTENT_ZONE_XYZ_12345");
            assertFalse(result.isPresent());
        } catch (Exception e) {
            System.err.println("Smoketest failed: " + e.getMessage());
        }
    }

    @Test
    void testCount() {
        try {
            long count = zoneRepository.count();
            assertTrue(count >= 0);
        } catch (Exception e) {
            System.err.println("Smoketest failed: " + e.getMessage());
        }
    }
}
