package com.security.FraudShield.entity;

import com.security.FraudShield.enums.CaseStatus;
import jakarta.persistence.*;

@Entity
public class ClaimCase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long caseId;

    @OneToOne
    @JoinColumn(name="claim_id", nullable = false)
    private Claim claim;

    @ManyToOne
    @JoinColumn(name="investigator_id")
    private User investigator;

    @Enumerated(EnumType.STRING)
    private CaseStatus status;
    private String resolutionNotes;
    private Boolean isFraud;

    public ClaimCase() {
    }

    public ClaimCase(Long caseId, Claim claim, User investigator, CaseStatus status, String resolutionNotes, Boolean isFraud) {
        this.caseId = caseId;
        this.claim = claim;
        this.investigator = investigator;
        this.status = status;
        this.resolutionNotes = resolutionNotes;
        this.isFraud = isFraud;
    }

    public Long getCaseId() {
        return caseId;
    }

    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    public Claim getClaim() {
        return claim;
    }

    public void setClaim(Claim claim) {
        this.claim = claim;
    }

    public User getInvestigator() {
        return investigator;
    }

    public void setInvestigator(User investigator) {
        this.investigator = investigator;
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
