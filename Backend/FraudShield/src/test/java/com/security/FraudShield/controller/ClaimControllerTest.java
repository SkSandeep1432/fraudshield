package com.security.FraudShield.controller;

import com.security.FraudShield.dto.responseDto.ClaimsUploadStatusResponseDTO;
import com.security.FraudShield.service.impl.ClaimServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClaimController.class)
public class ClaimControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClaimServiceImpl claimService;

    @MockitoBean
    private com.security.FraudShield.security.JwtUtil jwtUtil;

    @Test
    @WithMockUser
    public void testGetAllClaims() throws Exception {
        when(claimService.getAllClaims()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/claim")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testUploadClaims() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "test data".getBytes());
        ClaimsUploadStatusResponseDTO response = new ClaimsUploadStatusResponseDTO(1, 0, "Success");
        when(claimService.processClaimsExcel(file)).thenReturn(response);

        mockMvc.perform(multipart("/claim/upload")
                        .file(file)
                        .with(csrf())
                )

                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    public void testDeleteClaim() throws Exception {
        when(claimService.deleteClaim("1")).thenReturn("Deleted");

        mockMvc.perform(delete("/claim/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
