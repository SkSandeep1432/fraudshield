package com.security.FraudShield.service;

import com.security.FraudShield.dto.responseDto.RiskScoreResponseDTO;

import java.util.List;

public interface RiskScoreService {
    public List<RiskScoreResponseDTO> getRiskScores();
    public String patternAnalyze();
}
