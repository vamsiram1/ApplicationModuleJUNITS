package com.application.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.application.entity.StudentAcademicDetails;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class StudentAcademicDetailsRepositoryTest {

    @Autowired
    private StudentAcademicDetailsRepository studentAcademicDetailsRepository;

    @Test
    void testFindByStudAdmsNo() {
        Optional<StudentAcademicDetails> result = studentAcademicDetailsRepository.findByStudAdmsNo(1001L);
        assertThat(result).isNotNull();
    }

    @Test
    void testFindByStudAdmsNoAndIs_active() {
        Optional<StudentAcademicDetails> result = studentAcademicDetailsRepository.findByStudAdmsNoAndIs_active(1001L, 1);
        assertThat(result).isNotNull();
    }
}
