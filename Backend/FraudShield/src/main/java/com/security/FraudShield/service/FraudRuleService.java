package com.security.FraudShield.service;

import com.security.FraudShield.dto.responseDto.FraudRuleResponseDTO;
import com.security.FraudShield.dto.responseDto.RuleViolationResponseDTO;
import com.security.FraudShield.entity.FraudRule;

import java.util.List;

public interface FraudRuleService {
    public FraudRule addRule(FraudRule rule);
    public List<FraudRuleResponseDTO> getAllRules();
    public FraudRule patchRule(Long id, Double threshold, List<String> hospitals);
    public String applyRules();
    public List<RuleViolationResponseDTO> getALLRuleViolation();
}
