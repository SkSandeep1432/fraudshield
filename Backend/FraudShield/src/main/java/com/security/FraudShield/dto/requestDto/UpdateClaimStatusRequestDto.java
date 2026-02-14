package com.security.FraudShield.dto.requestDto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.security.FraudShield.enums.ClaimStatus;

public class UpdateClaimStatusRequestDto {
    @JsonProperty("status")
    private ClaimStatus status;

    public UpdateClaimStatusRequestDto() {
    }

    public UpdateClaimStatusRequestDto(ClaimStatus status) {
        this.status = status;
    }

    public ClaimStatus getClaimStatus() {
        return status;
    }

    public void setClaimStatus(ClaimStatus claimStatus) {
        this.status = claimStatus;
    }
}
