package com.security.FraudShield.controller;

import com.security.FraudShield.dto.responseDto.LoginResponseDTO;
import com.security.FraudShield.dto.responseDto.UserResponseDTO;
import com.security.FraudShield.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.security.FraudShield.entity.User;

import java.util.List;

// REST Controller for user authentication and management (Registration, Login, Admin tasks)
@RestController
class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Registers a new user and returns a 201 Created status
    @PostMapping("/auth/register")
    public ResponseEntity<String> register(@RequestBody User user) {
        log.info("REST request to register a new user: {}", user.getName());

        String response = userService.register(user);

        log.debug("User registration result for {}: {}", user.getName(), response);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Authenticates credentials and returns a session token via LoginResponseDTO
    @PostMapping("/auth/login")
    public LoginResponseDTO login(@RequestBody User user) {
        log.info("REST request for user login: {}", user.getName());

        LoginResponseDTO response = userService.verify(user);

        log.info("Login successful for user: {}", user.getName());

        return response;
    }

    // Retrieves all users with the INVESTIGATOR role; restricted to ADMIN
    @GetMapping("/users/invest")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponseDTO> getAllInvestigators() {
        log.info("REST request to fetch all registered investigators");

        List<UserResponseDTO> investigators = userService.getAllInvestigators();

        log.debug("Found {} investigators", investigators.size());

        return investigators;
    }
}