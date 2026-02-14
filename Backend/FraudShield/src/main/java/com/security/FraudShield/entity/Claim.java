package com.security.FraudShield.entity;

import com.security.FraudShield.enums.ClaimStatus;
import jakarta.persistence.*;

@Entity
public class Claim {
    @Id
    private String claimId;
    private String policyHolderId;
    private Double amount;
    private String claimDate;
    private String hospitalName;

    @Enumerated(EnumType.STRING)
    private ClaimStatus status;


    public Claim() {
    }

    public Claim(String claimId, String policyHolderId, Double amount, String claimDate, String hospitalName, ClaimStatus status) {
        this.claimId = claimId;
        this.policyHolderId = policyHolderId;
        this.amount = amount;
        this.claimDate = claimDate;
        this.hospitalName = hospitalName;
        this.status = status;
    }

    public String getClaimId() {
        return claimId;
    }

    public void setClaimId(String claimId) {
        this.claimId = claimId;
    }

    public String getPolicyHolderId() {
        return policyHolderId;
    }

    public void setPolicyHolderId(String policyHolderId) {
        this.policyHolderId = policyHolderId;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getClaimDate() {
        return claimDate;
    }

    public void setClaimDate(String claimDate) {
        this.claimDate = claimDate;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public void setStatus(ClaimStatus status) {
        this.status = status;
    }
}
