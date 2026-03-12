package com.application.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import com.application.entity.ParentDetails;
import com.application.entity.StudentAcademicDetails;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ParentDetailsRepositoryTest {

    @Autowired
    private ParentDetailsRepository parentRepo;

    @Test
    void testFindByStudentAcademicDetails() {
        StudentAcademicDetails academicDetails = new StudentAcademicDetails();
        academicDetails.setStud_adms_id(99999);

        List<ParentDetails> found = parentRepo.findByStudentAcademicDetails(academicDetails);
        
        assertThat(found).isEmpty();
    }

    @Test
    void testFindByStudentAcademicDetailsAndStudentRelationRelationId() {
        StudentAcademicDetails academicDetails = new StudentAcademicDetails();
        academicDetails.setStud_adms_id(99999);

        Optional<ParentDetails> found = parentRepo.findByStudentAcademicDetailsAndStudentRelationRelationId(
                academicDetails, 1);
        
        assertThat(found).isNotPresent();
    }
}
