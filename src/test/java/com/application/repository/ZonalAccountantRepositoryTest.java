package com.application.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.application.entity.ZonalAccountant;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Transactional
public class ZonalAccountantRepositoryTest {

    @Autowired
    private ZonalAccountantRepository zonalAccountantRepository;

    @Test
    void testFindByZoneZoneIdAndIsActive() {
        List<ZonalAccountant> result = zonalAccountantRepository.findByZoneZoneIdAndIsActive(1, 1);
        assertNotNull(result);
    }

    @Test
    void testFindZoneIdByEmployeeId() {
        List<Integer> result = zonalAccountantRepository.findZoneIdByEmployeeId(1);
        assertNotNull(result);
    }

    @Test
    void testFindByEmployeeEmpId_List() {
        List<ZonalAccountant> result = zonalAccountantRepository.findByEmployeeEmpId(1);
        assertNotNull(result);
    }

    @Test
    void testValidateZone() {
        Integer count = zonalAccountantRepository.validateZone(1);
        assertNotNull(count);
    }

    @Test
    void testFindByEmployeeEmpId_Optional() {
        Optional<ZonalAccountant> result = zonalAccountantRepository.findByEmployeeEmpId((Integer) 1);
        assertNotNull(result);
    }

    @Test
    void testLookupByEmpId() {
        Optional<ZonalAccountant> result = zonalAccountantRepository.lookupByEmpId(1);
        assertNotNull(result);
    }

    @Test
    void testFindActiveByEmployee() {
        List<ZonalAccountant> result = zonalAccountantRepository.findActiveByEmployee(1);
        assertNotNull(result);
    }

    @Test
    void testFindAll() {
        List<ZonalAccountant> result = zonalAccountantRepository.findAll();
        assertNotNull(result);
    }
}
