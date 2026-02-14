package com.security.FraudShield.controller;

import com.security.FraudShield.controller.UserController;
import com.security.FraudShield.dto.responseDto.LoginResponseDTO;
import com.security.FraudShield.entity.User;
import com.security.FraudShield.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserServiceImpl userService;

    @MockitoBean
    private com.security.FraudShield.security.JwtUtil jwtUtil;

    @Test
    @WithMockUser // Simulates an authenticated user to bypass the security filter
    public void testRegister() throws Exception {
        // Use any(User.class) because MockMvc creates a new instance during deserialization
        when(userService.register(any(User.class))).thenReturn("Registration Successfully Completed");

        // Valid JSON based on your Postman screenshot
        String registrationJson = "{\"email\":\"kumar@gmail.com\", \"name\":\"Uday\", \"password\":\"kumar123@\", \"role\":\"ADMIN\"}";

        mockMvc.perform(post("/auth/register")
                        .with(csrf()) // Required if CSRF is enabled
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson))
                .andExpect(status().isCreated()); // Matches 201 Created from Postman
    }

    @Test
    @WithMockUser
    public void testLogin() throws Exception {
        LoginResponseDTO response = new LoginResponseDTO();
        when(userService.verify(any(User.class))).thenReturn(response);

        // Valid JSON based on your Login Postman screenshot
        String loginJson = "{\"email\":\"kumar@gmail.com\", \"password\":\"kumar123\", \"role\":\"ADMIN\"}";

        mockMvc.perform(post("/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testGetAllInvestigators() throws Exception {
        when(userService.getAllInvestigators()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/users/invest")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
