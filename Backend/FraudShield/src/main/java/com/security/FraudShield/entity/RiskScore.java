package com.security.FraudShield.entity;

import com.security.FraudShield.enums.RiskLevel;
import jakarta.persistence.*;

import java.time.LocalDate;


@Entity
public class RiskScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long scoreId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", referencedColumnName = "claimId", nullable = false)
    private Claim claim;

    private int scoreValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", length = 10)
    private RiskLevel riskLevel;

    private LocalDate analysisDate;

    public RiskScore() {
    }

    public RiskScore(Long scoreId, Claim claim, int scoreValue, RiskLevel riskLevel, LocalDate analysisDate) {
        this.scoreId = scoreId;
        this.claim = claim;
        this.scoreValue = scoreValue;
        this.riskLevel = riskLevel;
        this.analysisDate = analysisDate;
    }

    public Long getScoreId() {
        return scoreId;
    }

    public void setScoreId(Long scoreId) {
        this.scoreId = scoreId;
    }

    public Claim getClaim() {
        return claim;
    }

    public void setClaim(Claim claim) {
        this.claim = claim;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    public void setScoreValue(int scoreValue) {
        this.scoreValue = scoreValue;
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

