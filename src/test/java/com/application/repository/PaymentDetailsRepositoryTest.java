package com.application.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import com.application.entity.PaymentDetails;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PaymentDetailsRepositoryTest {

    @Autowired
    private PaymentDetailsRepository paymentDetailsRepo;

    @Test
    void testFindById() {
        assertThat(paymentDetailsRepo.findById(99999)).isNotPresent();
    }
}
