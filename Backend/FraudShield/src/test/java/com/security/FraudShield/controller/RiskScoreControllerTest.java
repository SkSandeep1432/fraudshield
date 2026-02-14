package com.security.FraudShield.controller;

import com.security.FraudShield.service.impl.RiskScoreServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RiskScoreController.class)
public class RiskScoreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RiskScoreServiceImpl riskScoreService;

    @MockitoBean
    private com.security.FraudShield.security.JwtUtil jwtUtil;

    @Test
    @WithMockUser
    public void testGetRiskScores() throws Exception {
        when(riskScoreService.getRiskScores()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/risk-score")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    public void testPatternAnalyze() throws Exception {
//        // This matches the return type of patternAnalyze() in your service
        String expectedMessage = "Processed 1 claims successfully.";

        when(riskScoreService.patternAnalyze()).thenReturn(expectedMessage);

        mockMvc.perform(post("/risk-score/generate")
                        .with(csrf()) // Mandatory because CSRF is present in your logs
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
