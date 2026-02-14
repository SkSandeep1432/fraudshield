package com.security.FraudShield.dto.responseDto;

import java.util.List;

public class FraudRuleResponseDTO {
    private Long ruleID;
    private String ruleName;
    private String description;
    private Double thresholdValue;
    private List<String> blockedHospitals;

    public FraudRuleResponseDTO() {
    }

    public FraudRuleResponseDTO(Long ruleID, String ruleName, String description, Double thresholdValue, List<String> blockedHospitals) {
        this.ruleID = ruleID;
        this.ruleName = ruleName;
        this.description = description;
        this.thresholdValue = thresholdValue;
        this.blockedHospitals = blockedHospitals;
    }

    public Long getRuleID() {
        return ruleID;
    }

    public void setRuleID(Long ruleID) {
        this.ruleID = ruleID;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getThresholdValue() {
        return thresholdValue;
    }

    public void setThresholdValue(Double thresholdValue) {
        this.thresholdValue = thresholdValue;
    }

    public List<String> getBlockedHospitals() {
        return blockedHospitals;
    }

    public void setBlockedHospitals(List<String> blockedHospitals) {
        this.blockedHospitals = blockedHospitals;
    }
}
