package com.security.FraudShield.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.security.FraudShield.dto.responseDto.RiskScoreResponseDTO;
import com.security.FraudShield.entity.Claim;
import com.security.FraudShield.entity.RiskScore;
import com.security.FraudShield.enums.ClaimStatus;
import com.security.FraudShield.enums.RiskLevel;
import com.security.FraudShield.repository.ClaimRepository;
import com.security.FraudShield.repository.RiskScoreRepository;
import com.security.FraudShield.service.RiskScoreService;

import jakarta.transaction.Transactional;

// Service for evaluating fraud risk scores based on historical behavior and claim frequency
@Service
public class RiskScoreServiceImpl implements RiskScoreService {

    private static final Logger log = LoggerFactory.getLogger(RiskScoreServiceImpl.class);
    private final RiskScoreRepository riskScoreRepository;
    private final ClaimRepository claimRepository;

    public RiskScoreServiceImpl(RiskScoreRepository riskScoreRepository, ClaimRepository claimRepository) {
        this.riskScoreRepository = riskScoreRepository;
        this.claimRepository = claimRepository;
    }

    // Retrieves all risk score records and maps them to DTOs
    @Override
    public List<RiskScoreResponseDTO> getRiskScores() {
        log.info("Fetching all risk score records");

        return riskScoreRepository.findAll().stream()
                .map(this::convertDTO)
                .toList();
    }

    // Analyzes NEW claims to calculate risk levels based on policyholder history
    @Override
    @Transactional
    public String patternAnalyze() {
        List<Claim> allClaims = claimRepository.findAll();
        log.info("Starting pattern analysis on {} total claims in system", allClaims.size());

        List<Claim> claimsToProcess = allClaims.stream()
                .filter(c -> ClaimStatus.NEW.equals(c.getStatus()))
                .filter(c -> !riskScoreRepository.existsByClaim_ClaimId(c.getClaimId()))
                .toList();

        if (claimsToProcess.isEmpty()) {
            log.info("No eligible NEW claims found for risk analysis.");

            return "No new or un-analyzed claims to process.";
        }

        Set<String> policyHolderIDs = claimsToProcess.stream()
                .map(Claim::getPolicyHolderId)
                .collect(Collectors.toSet());

        List<RiskScore> riskScoresToSave = new ArrayList<>();
        List<Claim> claimsToUpdate = new ArrayList<>();

        for (String holderId : policyHolderIDs) {
            List<Claim> holderHistory = allClaims.stream()
                    .filter(c -> c.getPolicyHolderId().equals(holderId))
                    .collect(Collectors.toList());

            int fraudPoints = calculateFraudHistoryPoints(holderHistory);
            int frequencyPoints = calculateClaimFrequencyPoints(holderHistory);

            int totalScore = fraudPoints + frequencyPoints;

            RiskLevel riskLevel = mapScoreToRiskLevel(totalScore);

            List<Claim> currentNewClaimsForHolder = claimsToProcess.stream()
                    .filter(c -> c.getPolicyHolderId().equals(holderId))
                    .toList();

            for (Claim claim : currentNewClaimsForHolder) {
                RiskScore rs = new RiskScore();

                rs.setClaim(claim);
                rs.setScoreValue(totalScore);
                rs.setRiskLevel(riskLevel);
                rs.setAnalysisDate(LocalDate.now());

                riskScoresToSave.add(rs);

                if (riskLevel == RiskLevel.HIGH) {
                    claim.setStatus(ClaimStatus.FRAUD_DETECTED);
                } else {
                    claim.setStatus(ClaimStatus.APPROVED);
                }
                claimsToUpdate.add(claim);
            }
        }

        riskScoreRepository.saveAll(riskScoresToSave);
        claimRepository.saveAll(claimsToUpdate);

        return "Processed " + claimsToUpdate.size() + " claims successfully.";
    }

    // Assigns points based on previous claim rejections for the same policyholder
    private int calculateFraudHistoryPoints(List<Claim> holderClaims) {

        long rejectedCount = holderClaims.stream()
                .filter(c -> ClaimStatus.REJECTED.equals(c.getStatus()) || ClaimStatus.FRAUD_DETECTED.equals(c.getStatus()))
                .count();

        return (rejectedCount >= 3) ? 60 : (rejectedCount >= 1 ? 30 : 0);
    }

    // Assigns points based on the frequency of claims in last year duration
    private int calculateClaimFrequencyPoints(List<Claim> holderClaims) {
        if (holderClaims == null || holderClaims.isEmpty()) return 0;

        LocalDate oneYearAgo = LocalDate.now().minusYears(1);

        // Filter to get only claims from the last 365 days
        long lastYearCount = holderClaims.stream()
                .map(c -> parseDate(c.getClaimDate()))
                .filter(date -> !date.isBefore(oneYearAgo))
                .count();

        // Since the "span" is fixed at 1 year, the count IS the frequency per year
        if (lastYearCount >= 7) return 40;
        if (lastYearCount >= 4) return 20;

        return 0;
    }

    // Helper to parse multiple date formats for historical comparison
    private LocalDate parseDate(String dateStr) {

        String[] formats = {"yyyy-MM-dd", "dd-MM-yyyy", "dd/MM/yyyy", "MM/dd/yyyy"};

        for (String format : formats) {
            try {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(format));
            } catch (DateTimeParseException ignored) {}
        }
        return LocalDate.now();
    }

    // Maps total calculated points to a RiskLevel enum
    private RiskLevel mapScoreToRiskLevel(int value) {
        if (value >= 71) return RiskLevel.HIGH;
        return (value >= 31) ? RiskLevel.MEDIUM : RiskLevel.LOW;
    }

    // Helper to map RiskScore entity to a Response DTO
    private RiskScoreResponseDTO convertDTO(RiskScore riskScore) {
        RiskScoreResponseDTO dto = new RiskScoreResponseDTO();

        dto.setScoreId(riskScore.getScoreId());
        dto.setRiskScore(riskScore.getScoreValue());
        dto.setRiskLevel(riskScore.getRiskLevel());
        dto.setClaimId(riskScore.getClaim().getClaimId());
        dto.setAnalysisDate(riskScore.getAnalysisDate());

        return dto;
    }
}