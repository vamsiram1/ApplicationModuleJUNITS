package com.application.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import com.application.entity.StudentAcademicDetails;
import com.application.entity.StudentOrientationDetails;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class StudentOrientationDetailsRepositoryTest {

    @Autowired
    private StudentOrientationDetailsRepository orientationRepo;

    @Test
    void testFindByStudentAcademicDetails() {
        StudentAcademicDetails academicDetails = new StudentAcademicDetails();
        academicDetails.setStud_adms_id(99999);

        Optional<StudentOrientationDetails> found = orientationRepo.findByStudentAcademicDetails(academicDetails);
        
        assertThat(found).isNotPresent();
    }

    @Test
    void testFindByStudentAcademicDetailsAndIsActive() {
        StudentAcademicDetails academicDetails = new StudentAcademicDetails();
        academicDetails.setStud_adms_id(99999);

        Optional<StudentOrientationDetails> found = orientationRepo.findByStudentAcademicDetailsAndIsActive(academicDetails);
        
        assertThat(found).isNotPresent();
    }
}
