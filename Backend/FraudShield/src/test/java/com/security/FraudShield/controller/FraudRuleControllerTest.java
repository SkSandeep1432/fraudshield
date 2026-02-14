package com.security.FraudShield.controller;

import com.security.FraudShield.entity.FraudRule;
import com.security.FraudShield.service.impl.FraudRuleServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;


@WebMvcTest(FraudRuleController.class)
public class FraudRuleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FraudRuleServiceImpl fraudRuleService;

    @MockitoBean
    private com.security.FraudShield.security.JwtUtil jwtUtil;
    @Test
    @WithMockUser(roles = "ADMIN") // Ensure this matches your security config requirements
    public void testAddRule() throws Exception {
        // 1. Create the JSON body matching your Postman screenshot
        String jsonRequest = """
        {
            "ruleName": "Blocked Hospitals",
            "description": "Flags transactions involving hospitals that are on the blocked list.",
            "thresholdValue": 0.0,
            "blockedHospitals": ["Regional Pharmacy", "St. Anthony's Surgical", "Gandhi Hospital"]
        }
        """;

        // 2. Perform the request with .with(csrf())
        mockMvc.perform(post("/rules")
                        .with(csrf()) // Mandatory for POST requests in Spring Security tests
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated()); // Or isCreated() if your API returns 201
    }

    @Test
    @WithMockUser
    public void testGetAllRules() throws Exception {
        Map<String, Object> updates = new HashMap<>();
        updates.put("thresholdValue", 100.0);
        when(fraudRuleService.patchRule(1L, 100.0, null)).thenReturn(new FraudRule());

        mockMvc.perform(patch("/rules/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"thresholdValue\": 100.0}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    public void testApplyRules() throws Exception {
        mockMvc.perform(post("/rules/apply")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN") // Changed from default USER to ADMIN
    public void testPatchRule() throws Exception {
        String patchContent = "{\"thresholdValue\": 100000.0}";

        mockMvc.perform(patch("/rules/1")
                        .with(csrf()) // Mandatory for PATCH
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchContent))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    public void testGetRuleViolation() throws Exception {
        when(fraudRuleService.getALLRuleViolation()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/rules/violation")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
