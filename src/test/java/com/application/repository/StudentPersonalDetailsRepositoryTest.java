package com.application.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import com.application.entity.StudentAcademicDetails;
import com.application.entity.StudentPersonalDetails;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class StudentPersonalDetailsRepositoryTest {

    @Autowired
    private StudentPersonalDetailsRepository repository;

    @Test
    void testFindByStudentAcademicDetails() {
        StudentAcademicDetails academicDetails = new StudentAcademicDetails();
        academicDetails.setStud_adms_id(99999);

        Optional<StudentPersonalDetails> found = repository.findByStudentAcademicDetails(academicDetails);
        
        assertThat(found).isNotPresent();
    }
}
