package com.security.FraudShield.dto.requestDto;

import com.poiji.annotation.ExcelCellName;

public class ClaimUploadRequestDTO {
    @ExcelCellName("Claim ID")
    private String claimId;

    @ExcelCellName("Policy Holder ID")
    private String policyHolderId;

    @ExcelCellName("Amount")
    private Double amount;

    @ExcelCellName("Claim Date")
    private String claimDate;

    @ExcelCellName("Hospital Name")
    private String hospitalName;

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

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public String getClaimDate() {
        return claimDate;
    }

    public void setClaimDate(String claimDate) {
        this.claimDate = claimDate;
    }
}
