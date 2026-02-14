package com.security.FraudShield.dto.responseDto;

import com.security.FraudShield.enums.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

public class RiskScoreResponseDTO {
    private Long scoreId;
    private String claimId;
    private int riskScore;
    private RiskLevel riskLevel;
    private LocalDate analysisDate;

    public RiskScoreResponseDTO() {
    }

    public RiskScoreResponseDTO(Long scoreId, int riskScore, String claimId, RiskLevel riskLevel, LocalDate analysisDate) {
        this.scoreId = scoreId;
        this.riskScore = riskScore;
        this.claimId = claimId;
        this.riskLevel = riskLevel;
        this.analysisDate = analysisDate;
    }

    public Long getScoreId() {
        return scoreId;
    }

    public void setScoreId(Long scoreId) {
        this.scoreId = scoreId;
    }

    public String getClaimId() {
        return claimId;
    }

    public void setClaimId(String claimId) {
        this.claimId = claimId;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public LocalDate getAnalysisDate() {
        return analysisDate;
    }

    public void setAnalysisDate(LocalDate analysisDate) {
        this.analysisDate = analysisDate;
    }
}
