package com.security.FraudShield.entity;

import jakarta.persistence.*;

import java.time.LocalDate;


@Entity
public class RuleViolation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long violationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", nullable = false)
    private Claim claim;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private FraudRule rule;

    private LocalDate violationDate;

    public RuleViolation() {
    }

    public RuleViolation(Long violationId, Claim claim, LocalDate violationDate, FraudRule rule) {
        this.violationId = violationId;
        this.claim = claim;
        this.violationDate = violationDate;
        this.rule = rule;
    }

    public Long getViolationId() {
        return violationId;
    }

    public void setViolationId(Long violationId) {
        this.violationId = violationId;
    }

    public Claim getClaim() {
        return claim;
    }

    public void setClaim(Claim claim) {
        this.claim = claim;
    }

    public FraudRule getRule() {
        return rule;
    }

    public void setRule(FraudRule rule) {
        this.rule = rule;
    }

    public LocalDate getViolationDate() {
        return violationDate;
    }

    public void setViolationDate(LocalDate violationDate) {
        this.violationDate = violationDate;
    }
}
