package com.security.FraudShield.service;

import com.security.FraudShield.dto.responseDto.LoginResponseDTO;
import com.security.FraudShield.dto.responseDto.UserResponseDTO;
import com.security.FraudShield.entity.User;

import java.util.List;

public interface UserService {
    public String register(User user);
    public LoginResponseDTO verify(User user);
    public List<UserResponseDTO> getAllInvestigators();
}
