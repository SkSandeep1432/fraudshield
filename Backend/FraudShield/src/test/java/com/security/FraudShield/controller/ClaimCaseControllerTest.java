package com.security.FraudShield.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.security.FraudShield.dto.requestDto.UpdateClaimCaseRequestDTO;
import com.security.FraudShield.dto.responseDto.ClaimCaseResponseDTO;
import com.security.FraudShield.service.impl.ClaimCaseServiceImpl;
import com.security.FraudShield.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// IMPORTANT: Import patch and put
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@WebMvcTest(ClaimCaseController.class)
public class ClaimCaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClaimCaseServiceImpl claimCaseService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Test
    @WithMockUser
    public void testAssignInvestigator() throws Exception {
        // According to your Postman screenshot, the response is a simple String message
        String successMessage = "Case Successfully assigned to investigator";

        when(claimCaseService.assignInvestigator(1L, 100L))
                .thenReturn(successMessage);

        // FIX: Changed .get() to .patch() to match your Postman screenshot
        mockMvc.perform(patch("/cases/1/assign/100")
                        .with(csrf()) // Required because your logs show CSRF is active
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(successMessage));
    }

    @Test
// Explicitly define the role. Note: Spring adds "ROLE_" prefix automatically.
    @WithMockUser(username = "testUser", roles = {"INVESTIGATOR"})
    public void testUpdateCaseAfterInvestigation() throws Exception {
        Long caseId = 34L;

        String requestJson = "{" +
                "\"status\":\"COMPLETED\"," +
                "\"fraud\":true," +
                "\"resolutionNotes\":\"Evidence gathered during investigation.\"" +
                "}";

        when(claimCaseService.updateClaimCaseAfterInvestigation(eq(caseId), any(UpdateClaimCaseRequestDTO.class)))
                .thenReturn("Success");

        // FIX: Ensure the path starts with your @RequestMapping value (e.g., /cases)
        // Based on your Postman screenshot, the base path seems to be /cases
        mockMvc.perform(patch("/cases/{caseId}/investigate", caseId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andDo(print()) // This will print the logs if it fails again
                .andExpect(status().isOk())
                .andExpect(content().string("Success"));
    }
}