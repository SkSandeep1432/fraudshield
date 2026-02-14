package com.security.FraudShield.service.impl;

import java.time.LocalDate;
import java.util.List;

import com.security.FraudShield.exceptions.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.security.FraudShield.dto.responseDto.FraudRuleResponseDTO;
import com.security.FraudShield.dto.responseDto.RuleViolationResponseDTO;
import com.security.FraudShield.entity.Claim;
import com.security.FraudShield.entity.FraudRule;
import com.security.FraudShield.entity.RuleViolation;
import com.security.FraudShield.enums.ClaimStatus;
import com.security.FraudShield.repository.ClaimRepository;
import com.security.FraudShield.repository.FraudRuleRepository;
import com.security.FraudShield.repository.RuleViolationRepository;
import com.security.FraudShield.service.FraudRuleService;

import jakarta.transaction.Transactional;

// Service for managing fraud detection rules and evaluating NEW claims against active logic
@Service
public class FraudRuleServiceImpl implements FraudRuleService {

    private static final Logger log = LoggerFactory.getLogger(FraudRuleServiceImpl.class);
    private final FraudRuleRepository fraudRuleRepository;
    private final ClaimRepository claimRepository;
    private final RuleViolationRepository ruleViolationRepository;

    public FraudRuleServiceImpl(FraudRuleRepository fraudRuleRepository,
                                ClaimRepository claimRepository,
                                RuleViolationRepository ruleViolationRepository) {
        this.fraudRuleRepository = fraudRuleRepository;
        this.claimRepository = claimRepository;
        this.ruleViolationRepository = ruleViolationRepository;
    }

    // Persists a new fraud detection rule to the database
    @Override
    public FraudRule addRule(FraudRule rule) {
        log.info("Saving new fraud rule: {}", rule.getRuleName());

        return fraudRuleRepository.save(rule);
    }

    // Retrieves all fraud rules and maps them to DTOs
    @Override
    public List<FraudRuleResponseDTO> getAllRules() {
        log.info("Fetching all fraud rules");

        return fraudRuleRepository.findAll().stream()
                .map(this::convertToFraudRuleDto)
                .toList();
    }

    // Partially updates rule parameters like threshold values or blocked hospital lists
    @Override
    public FraudRule patchRule(Long id, Double threshold, List<String> hospitals) {
        log.info("Updating rule ID: {}", id);

        FraudRule rule = fraudRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rule not found"));

        if (threshold != null) rule.setThresholdValue(threshold);
        if (hospitals != null) rule.setBlockedHospitals(hospitals);

        return fraudRuleRepository.save(rule);
    }

    // Core detection engine: evaluates all 'NEW' claims against threshold and blacklist rules
    @Override
    @Transactional
    public String applyRules() {
        List<Claim> claims = claimRepository.findByStatus(ClaimStatus.NEW);
        List<FraudRule> rules = fraudRuleRepository.findAll();

        if (claims.isEmpty()) return "No new claims to process.";

        log.info("Rule Engine started. Claims to process: {}. Total rules: {}", claims.size(), rules.size());

        FraudRule excessiveRule = rules.stream()
                .filter(r -> r.getRuleId() == 1 || r.getRuleName().toLowerCase().contains("excess"))
                .findFirst().orElse(null);

        FraudRule blockedRule = rules.stream()
                .filter(r -> r.getRuleId() == 2 || r.getRuleName().toLowerCase().contains("blocked"))
                .findFirst().orElse(null);

        for (Claim claim : claims) {
            boolean isViolated = false;

            if (excessiveRule != null && excessiveRule.getThresholdValue() != null) {
                if (claim.getAmount() > excessiveRule.getThresholdValue()) {
                    saveViolation(claim, excessiveRule);
                    isViolated = true;
                }
            }

            if (blockedRule != null && blockedRule.getBlockedHospitals() != null) {
                boolean isBlocked = blockedRule.getBlockedHospitals().stream()
                        .anyMatch(h -> h.trim().equalsIgnoreCase(claim.getHospitalName()));

                if (isBlocked) {
                    saveViolation(claim, blockedRule);
                    isViolated = true;
                }
            }

            if(isViolated) claim.setStatus(ClaimStatus.REJECTED);
            claimRepository.save(claim);
        }

        log.info("Rule Engine finished. Processed {} claims.", claims.size());

        return String.format("Rule Engine finished. Processed %d claims.", claims.size());
    }

    // Retrieves all historical rule violation records
    @Override
    public List<RuleViolationResponseDTO> getALLRuleViolation() {
        log.info("Retrieving all rule violation records");

        return ruleViolationRepository.findAll().stream()
                .map(this::convertToRuleViolationDto)
                .toList();
    }

    // Creates and persists a record of which rule was violated by which claim
    private void saveViolation(Claim claim, FraudRule rule) {

        RuleViolation violation = new RuleViolation();
        violation.setClaim(claim);
        violation.setRule(rule);
        violation.setViolationDate(LocalDate.now());

        ruleViolationRepository.save(violation);
    }

    // Helper to map RuleViolation entity to DTO
    private RuleViolationResponseDTO convertToRuleViolationDto(RuleViolation rv) {
        RuleViolationResponseDTO dto = new RuleViolationResponseDTO();

        dto.setViolationId(rv.getViolationId());
        dto.setRuleId(rv.getRule().getRuleId());
        dto.setClaimId(rv.getClaim().getClaimId());
        dto.setViolationDate(rv.getViolationDate());

        return dto;
    }

    // Helper to map FraudRule entity to DTO
    private FraudRuleResponseDTO convertToFraudRuleDto(FraudRule rule) {
        FraudRuleResponseDTO dto = new FraudRuleResponseDTO();

        dto.setRuleName(rule.getRuleName());
        dto.setRuleID(rule.getRuleId());
        dto.setDescription(rule.getDescription());
        dto.setBlockedHospitals(rule.getBlockedHospitals());
        dto.setThresholdValue(rule.getThresholdValue());

        return dto;
    }
}