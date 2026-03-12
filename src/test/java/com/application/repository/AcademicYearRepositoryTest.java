package com.application.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.application.entity.AcademicYear;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Transactional
public class AcademicYearRepositoryTest {

    @Autowired
    private AcademicYearRepository academicYearRepository;

    @Test
    void testFindCurrentAcademicYear() {
        List<AcademicYear> result = academicYearRepository.findCurrentAcademicYear();
        assertNotNull(result);
    }

    @Test
    void testFindAllActiveOrderedByYearDesc() {
        List<AcademicYear> result = academicYearRepository.findAllActiveOrderedByYearDesc();
        assertNotNull(result);
    }

    @Test
    void testFindByYearAndIsActive() {
        Optional<AcademicYear> result = academicYearRepository.findByYearAndIsActive(2024, 1);
        assertNotNull(result);
    }
}
