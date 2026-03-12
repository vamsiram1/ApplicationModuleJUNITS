package com.application.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.application.entity.SCEmployeeEntity;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class SCEmployeeRepositoryTest {

    @Autowired
    private SCEmployeeRepository scEmployeeRepository;

    @Test
    void testFindByEmpId() {
        List<SCEmployeeEntity> result = scEmployeeRepository.findByEmpId(1);
        assertThat(result).isNotNull();
    }
}
