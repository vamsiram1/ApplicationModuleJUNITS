package com.application.controller;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.application.dto.DistributionGetTableDTO;
import com.application.service.DistributionGetTableService;

@WebMvcTest(DistributionGetTableController.class)
public class DistributionGetTableControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DistributionGetTableService distributionGetTableService;

    @Test
    void testGetByEmpIdAndIssueType() throws Exception {
        // Arrange
        DistributionGetTableDTO dto = new DistributionGetTableDTO();
        dto.setAppDistributionId(101);
        dto.setDisplaySeries("1 - 10");

        when(distributionGetTableService.getDistributionsByEmployeeAndIssuedToType(anyInt(), anyInt()))
                .thenReturn(Collections.singletonList(dto));

        // Act & Assert
        mockMvc.perform(get("/distribution/table/getdistributiondata/1/4")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].appDistributionId").value(101))
                .andExpect(jsonPath("$[0].displaySeries").value("1 - 10"));
    }
}
