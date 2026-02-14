package com.security.FraudShield.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.Map;

@Entity
@Table(name = "fraud_metrics")
public class FraudMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "fraud_rate", nullable = false)
    private String fraudRate;

    @Column(name = "detection_accuracy", nullable = false)
    private String detectionAccuracy;

    @Column(name = "total_fraud_cases", nullable = false)
    private Integer totalFraudCases;

    @Column(name = "total_claims", nullable = false)
    private Integer totalClaims;

    @ElementCollection
    @CollectionTable(name = "fraud_metric_monthly_trend",
            joinColumns = @JoinColumn(name = "fraud_metric_id"))
    @MapKeyColumn(name = "month_name")
    @Column(name = "case_count")
    private Map<String, Integer> monthlyTrend;

    public FraudMetric(String id, String fraudRate, String detectionAccuracy, Integer totalFraudCases, Integer totalClaims, Map<String, Integer> monthlyTrend) {
        this.id = id;
        this.fraudRate = fraudRate;
        this.detectionAccuracy = detectionAccuracy;
        this.totalFraudCases = totalFraudCases;
        this.totalClaims = totalClaims;
        this.monthlyTrend = monthlyTrend;
    }

    public FraudMetric() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFraudRate() {
        return fraudRate;
    }

    public void setFraudRate(String fraudRate) {
        this.fraudRate = fraudRate;
    }

    public String getDetectionAccuracy() {
        return detectionAccuracy;
    }

    public void setDetectionAccuracy(String detectionAccuracy) {
        this.detectionAccuracy = detectionAccuracy;
    }

    public Integer getTotalFraudCases() {
        return totalFraudCases;
    }

    public void setTotalFraudCases(Integer totalFraudCases) {
        this.totalFraudCases = totalFraudCases;
    }

    public Integer getTotalClaims() {
        return totalClaims;
    }

    public void setTotalClaims(Integer totalClaims) {
        this.totalClaims = totalClaims;
    }

    public Map<String, Integer> getMonthlyTrend() {
        return monthlyTrend;
    }

    public void setMonthlyTrend(Map<String, Integer> monthlyTrend) {
        this.monthlyTrend = monthlyTrend;
    }
}
