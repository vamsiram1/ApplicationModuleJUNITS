package com.application.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import com.application.entity.Sibling;
import com.application.entity.StudentAcademicDetails;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class SiblingRepositoryTest {

    @Autowired
    private SiblingRepository siblingRepo;

    @Test
    void testFindByStudentAcademicDetails() {
        StudentAcademicDetails academicDetails = new StudentAcademicDetails();
        academicDetails.setStud_adms_id(99999);

        List<Sibling> found = siblingRepo.findByStudentAcademicDetails(academicDetails);
        
        assertThat(found).isEmpty();
    }
}
