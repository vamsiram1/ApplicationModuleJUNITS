package com.application.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.application.entity.AppStatus;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Transactional
public class AppStatusRepositoryTest {

    @Autowired
    private AppStatusRepository appStatusRepository;

    @Test
    void testFindByApplicationNumber() {
        Optional<AppStatus> result = appStatusRepository.findByApplicationNumber(1001);
        assertNotNull(result);
    }

    @Test
    void testFindByApp_no() {
        Optional<AppStatus> result = appStatusRepository.findByApp_no(1001);
        assertNotNull(result);
    }
}
