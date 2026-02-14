package com.security.FraudShield.service;

import com.security.FraudShield.dto.requestDto.UpdateClaimCaseRequestDTO;
import com.security.FraudShield.dto.responseDto.ClaimCaseResponseDTO;

import java.util.List;

public interface ClaimCaseService {
    public String createCaseWithHighRiskLevel();
    public List<ClaimCaseResponseDTO> getAllCases();
    public String assignInvestigator(Long caseId, Long investigatorId);
    public List<ClaimCaseResponseDTO> getCasesByInvestigatorId(Long investigatorId);
    public String updateClaimCaseAfterInvestigation(Long caseId, UpdateClaimCaseRequestDTO claimCaseDto);
}
