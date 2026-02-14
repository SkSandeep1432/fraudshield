package com.security.FraudShield.controller;

import com.security.FraudShield.dto.responseDto.FraudReportResponseDTO;
import com.security.FraudShield.service.impl.FraudReportServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FraudReportController.class)
public class FraudReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FraudReportServiceImpl fraudReportService;

    // Add this line to satisfy the JwtAuthenticationFilter dependency
    @MockitoBean
    private com.security.FraudShield.security.JwtUtil jwtUtil;

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testGenerateFraudReport() throws Exception {
        FraudReportResponseDTO response = new FraudReportResponseDTO();
        when(fraudReportService.generateFraudReport()).thenReturn(response);

        mockMvc.perform(get("/fraud-report")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
