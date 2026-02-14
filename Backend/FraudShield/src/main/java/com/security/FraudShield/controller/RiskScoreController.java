package com.security.FraudShield.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.security.FraudShield.dto.responseDto.RiskScoreResponseDTO;
import com.security.FraudShield.service.RiskScoreService;

// REST Controller for managing and generating insurance claim risk scores; restricted to ADMIN
@RestController
@RequestMapping("/risk-score")
@PreAuthorize("hasRole('ADMIN')")
public class RiskScoreController {

    private static final Logger log = LoggerFactory.getLogger(RiskScoreController.class);
    private final RiskScoreService riskScoreService;

    public RiskScoreController(RiskScoreService riskScoreService) {
        this.riskScoreService = riskScoreService;
    }

    // Retrieves all current risk scores and their associated claim IDs
    @GetMapping
    public List<RiskScoreResponseDTO> getRiskScores() {
        log.info("REST request to retrieve all claim risk scores");

        List<RiskScoreResponseDTO> scores = riskScoreService.getRiskScores();

        log.debug("Successfully retrieved {} risk score records", scores.size());

        return scores;
    }

    // Triggers the analysis engine to calculate risk scores based on suspicious patterns
    @PostMapping("/generate")
    public String analyzePattern() {
        log.info("REST request to trigger manual pattern analysis and risk score generation");

        String result = riskScoreService.patternAnalyze();

        log.info("Pattern analysis completed with status: {}", result);

        return result;
    }
}