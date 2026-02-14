package com.security.FraudShield.dto.responseDto;

import java.time.LocalDate;

public class RuleViolationResponseDTO {

    private Long violationId;
    private String claimId;
    private LocalDate violationDate;
    private Long ruleId;

    public RuleViolationResponseDTO(Long violationId, String claimId, LocalDate violationDate, Long ruleId) {
        this.violationId = violationId;
        this.claimId = claimId;
        this.violationDate = violationDate;
        this.ruleId = ruleId;
    }

    public RuleViolationResponseDTO() {
    }

    public Long getViolationId() {
        return violationId;
    }

    public void setViolationId(Long violationId) {
        this.violationId = violationId;
    }

    public String getClaimId() {
        return claimId;
    }

    public void setClaimId(String claimId) {
        this.claimId = claimId;
    }

    public LocalDate getViolationDate() {
        return violationDate;
    }

    public void setViolationDate(LocalDate violationDate) {
        this.violationDate = violationDate;
    }

    public Long getRuleId() {
        return ruleId;
    }

    public void setRuleId(Long ruleId) {
        this.ruleId = ruleId;
    }
}
