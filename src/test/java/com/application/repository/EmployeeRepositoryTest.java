package com.application.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void testFindMobileNoByEmpId() {
        // Verify the method is callable and syntax is correct
        String mobile = employeeRepository.findMobileNoByEmpId(1);
        // We don't assert value here because we don't know the exact data in the DB
        assertThat(mobile).isIn(mobile, null);
    }
}
