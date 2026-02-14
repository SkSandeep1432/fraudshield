package com.security.FraudShield.service.impl;

import java.util.List;

import com.security.FraudShield.exceptions.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.security.FraudShield.dto.responseDto.LoginResponseDTO;
import com.security.FraudShield.dto.responseDto.UserResponseDTO;
import com.security.FraudShield.entity.User;
import com.security.FraudShield.exceptions.UserAlreadyExistsException;
import com.security.FraudShield.repository.UserRepository;
import com.security.FraudShield.security.JwtUtil;
import com.security.FraudShield.config.SecurityConfig;
import com.security.FraudShield.service.UserService;

// Service implementation for user management, secure registration, and JWT-based authentication
@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    private final UserRepository userRepository;
    private final SecurityConfig authConfig;
    private final JwtUtil jwtUtil;

    public UserServiceImpl(UserRepository userRepository, SecurityConfig authConfig, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.authConfig = authConfig;
        this.jwtUtil = jwtUtil;
    }

    // Retrieves all registered users and maps them to clean Response DTOs
    public List<UserResponseDTO> getUsers() {
        log.info("Fetching all users from database");

        return userRepository.findAll().stream()
                .map(this::convertToDto)
                .toList();
    }

    // Encodes user passwords and persists new registrations to the database
    public String register(User user) {
        log.info("Attempting to register new user with email: {}", user.getEmail());

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            log.warn("Registration failed: Email {} is already registered.", user.getEmail());

            throw new UserAlreadyExistsException("Email already registered. Please use a different email.");
        }

        user.setPassword(authConfig.passwordEncoder().encode(user.getPassword()));
        userRepository.save(user);

        log.info("User registered successfully: {}", user.getEmail());

        return "Registration Successfully Completed";
    }

    // Validates credentials and generates a JWT token upon successful authentication
    public LoginResponseDTO verify(User user) {
        log.info("Login attempt for email: {}", user.getEmail());

        User existingUser = userRepository.findByEmail(user.getEmail()).orElseThrow(() -> {
            log.error("Login failed: User not found with email {}", user.getEmail());

            return new ResourceNotFoundException(String.format("User not found with this email %s", user.getEmail()));
        });

        LoginResponseDTO response = new LoginResponseDTO();

        if (authConfig.passwordEncoder().matches(user.getPassword(), existingUser.getPassword())) {
            log.info("Authentication successful for user: {}", existingUser.getEmail());

            String token = jwtUtil.generateToken(existingUser.getEmail(), existingUser.getRole(), existingUser.getId());

            response.setToken(token);
            response.setRole(existingUser.getRole());
            response.setUserId(existingUser.getId());
            response.setMessage("Login Successful");

            return response;
        }

        log.warn("Authentication failed: Invalid credentials for email {}", user.getEmail());

        response.setMessage("Login Failed");
        return response;
    }

    // Returns a list of all users holding the 'INVESTIGATOR' role
    public List<UserResponseDTO> getAllInvestigators() {
        List<User> investigators = userRepository.findByRole("INVESTIGATOR");

        if (investigators.isEmpty()) {
            throw new ResourceNotFoundException("No investigators found");
        }

        return investigators.stream().map(this::convertToDto).toList();
    }

    // Helper method to map User entity fields to a UserResponseDTO
    private UserResponseDTO convertToDto(User user) {
        UserResponseDTO dto = new UserResponseDTO();

        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());

        return dto;
    }
}