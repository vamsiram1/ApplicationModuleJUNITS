package com.application.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.application.dto.DistributionGetTableDTO;
import com.application.service.DistributionGetTableService;

@ExtendWith(MockitoExtension.class)
public class DistributionGetTableControllerTest {

    private MockMvc mockMvc;

    @Mock
    private DistributionGetTableService distributionGetTableService;

    @InjectMocks
    private DistributionGetTableController distributionGetTableController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(distributionGetTableController).build();
    }

    @Test
    void testGetByEmpIdAndIssueType() throws Exception {
        DistributionGetTableDTO dto = new DistributionGetTableDTO();
        dto.setAppDistributionId(1);
        
        when(distributionGetTableService.getDistributionsByEmployeeAndIssuedToType(anyInt(), anyInt()))
            .thenReturn(Arrays.asList(dto));

        mockMvc.perform(get("/distribution/table/getdistributiondata/1/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }
}
