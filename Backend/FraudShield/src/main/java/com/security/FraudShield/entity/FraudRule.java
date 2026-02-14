package com.security.FraudShield.entity;

import jakarta.persistence.*;

import java.util.List;


@Entity
public class FraudRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ruleId;
    private String ruleName;

    @Column(length = 500)
    private String description;

    @Column(nullable = true)
    private Double thresholdValue;

    @ElementCollection
    @CollectionTable(name="blocked_hospitals", joinColumns = @JoinColumn(name="rule_id"))
    @Column(name = "hospital_name")
    private List<String> blockedHospitals;

    public FraudRule(){
    }

    public FraudRule(Long ruleId, String ruleName, String description, Double thresholdValue, List<String> blockedHospitals) {
        this.ruleId = ruleId;
        this.ruleName = ruleName;
        this.description = description;
        this.thresholdValue = thresholdValue;
        this.blockedHospitals = blockedHospitals;
    }

    public Long getRuleId() {
        return ruleId;
    }

    public void setRuleId(Long ruleId) {
        this.ruleId = ruleId;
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
