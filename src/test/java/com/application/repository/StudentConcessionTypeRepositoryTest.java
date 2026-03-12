package com.application.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import com.application.entity.StudentConcessionType;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class StudentConcessionTypeRepositoryTest {

    @Autowired
    private StudentConcessionTypeRepository concessionRepo;

    @Test
    void testFindByStudAdmsId() {
        List<StudentConcessionType> found = concessionRepo.findByStudAdmsId(99999);
        
        assertThat(found).isEmpty();
    }
}
