package com.security.FraudShield.dto.responseDto;

import java.util.Map;

public class FraudReportResponseDTO {
    private String FraudRate;
    private String DetectionAccuracy;
    private Long TotalFraudCases;
    private Long TotalClaims;
    private Map<String,Long> MonthlyTrend;

    public FraudReportResponseDTO() {
    }

    public FraudReportResponseDTO(String fraudRate, String detectionAccuracy, Long totalFraudCases, Long totalClaims, Map<String, Long> monthlyTrend) {
        FraudRate = fraudRate;
        DetectionAccuracy = detectionAccuracy;
        TotalFraudCases = totalFraudCases;
        TotalClaims = totalClaims;
        MonthlyTrend = monthlyTrend;
    }

    public String getFraudRate() {
        return FraudRate;
    }

    public void setFraudRate(String fraudRate) {
        FraudRate = fraudRate;
    }

    public String getDetectionAccuracy() {
        return DetectionAccuracy;
    }

    public void setDetectionAccuracy(String detectionAccuracy) {
        DetectionAccuracy = detectionAccuracy;
    }

    public Long getTotalFraudCases() {
        return TotalFraudCases;
    }

    public void setTotalFraudCases(Long totalFraudCases) {
        TotalFraudCases = totalFraudCases;
    }

    public Long getTotalClaims() {
        return TotalClaims;
    }

    public void setTotalClaims(Long totalClaims) {
        TotalClaims = totalClaims;
    }

    public Map<String, Long> getMonthlyTrend() {
        return MonthlyTrend;
    }

    public void setMonthlyTrend(Map<String, Long> monthlyTrend) {
        MonthlyTrend = monthlyTrend;
    }
}
