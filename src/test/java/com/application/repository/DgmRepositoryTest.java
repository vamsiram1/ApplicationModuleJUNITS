package com.application.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.application.dto.GenericDropdownDTO;
import com.application.entity.Dgm;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Transactional
public class DgmRepositoryTest {

    @Autowired
    private DgmRepository dgmRepository;

    @Test
    void testFindAllDgmEmployeesWithCampusId() {
        List<Object[]> result = dgmRepository.findAllDgmEmployeesWithCampusId();
        assertNotNull(result);
    }

    @Test
    void testFindByDgmId() {
        List<Dgm> result = dgmRepository.findByDgmId(1);
        assertNotNull(result);
    }

    @Test
    void testFindAllDgmEmployees() {
        List<GenericDropdownDTO> result = dgmRepository.findAllDgmEmployees();
        assertNotNull(result);
    }
    
    @Test
    void testFindCampusIdsByEmployeeId() {
        List<Integer> result = dgmRepository.findCampusIdsByEmployeeId(1);
        assertNotNull(result);
    }
}
