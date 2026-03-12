package com.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

@ExtendWith(MockitoExtension.class)
public class SequenceGeneratorServiceTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private Query query;

    @InjectMocks
    private SequenceGeneratorService sequenceGeneratorService;

    @BeforeEach
    void setUp() {
        // No specific setup needed as InjectMocks handles it
    }

    @Test
    void testGetNextDistributionId() {
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getSingleResult()).thenReturn(100);

        int result = sequenceGeneratorService.getNextDistributionId();
        assertEquals(100, result);
        verify(entityManager).createNativeQuery("SELECT nextval('sce_application.sce_app_distribution_id_seq')");
    }

    @Test
    void testGetNextBalanceTrackId() {
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getSingleResult()).thenReturn(200);

        int result = sequenceGeneratorService.getNextBalanceTrackId();
        assertEquals(200, result);
        verify(entityManager).createNativeQuery("SELECT nextval('sce_application.sce_app_balance_trk_id_seq')");
    }
}
