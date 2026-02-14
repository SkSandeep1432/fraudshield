package com.security.FraudShield.dto.responseDto;

import com.security.FraudShield.enums.CaseStatus;

public class ClaimCaseResponseDTO {
    private Long caseID;
    private String claimID;
    private Long investigatorID;
    private CaseStatus status;
    private String resolutionNotes;
    private Boolean isFraud;

    public ClaimCaseResponseDTO() {
    }

    public ClaimCaseResponseDTO(Long caseId, String claimId, Long investigatorId, CaseStatus status, String resulationNote, Boolean isFraud) {
        this.caseID = caseId;
        this.claimID = claimId;
        this.investigatorID = investigatorId;
        this.status = status;
        this.resolutionNotes = resulationNote;
        this.isFraud = isFraud;
    }

    public Long getCaseId() {
        return caseID;
    }

    public void setCaseId(Long caseId) {
        this.caseID = caseId;
    }

    public String getClaimId() {
        return claimID;
    }

    public void setClaimId(String claimId) {
        this.claimID = claimId;
    }

    public Long getInvestigatorId() {
        return investigatorID;
    }

    public void setInvestigatorId(Long investigatorId) {
        this.investigatorID = investigatorId;
    }

    public CaseStatus getStatus() {
        return status;
    }

    public void setStatus(CaseStatus status) {
        this.status = status;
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

