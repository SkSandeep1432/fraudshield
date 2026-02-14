package com.security.FraudShield.dto.requestDto;

public class UpdateClaimCaseRequestDTO {
    private String resolutionNotes;
    private Boolean isFraud;

    public UpdateClaimCaseRequestDTO() {
    }

    public UpdateClaimCaseRequestDTO(String resolutionNotes, Boolean isFraud) {
        this.resolutionNotes = resolutionNotes;
        this.isFraud = isFraud;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    public Boolean getFraud() {
        return isFraud;
    }

    public void setFraud(Boolean fraud) {
        isFraud = fraud;
    }
}
