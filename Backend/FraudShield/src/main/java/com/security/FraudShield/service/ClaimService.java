package com.security.FraudShield.service;

import com.security.FraudShield.dto.responseDto.ClaimsUploadStatusResponseDTO;
import com.security.FraudShield.entity.Claim;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ClaimService {
    public ClaimsUploadStatusResponseDTO processClaimsExcel(MultipartFile file);
    public List<Claim> getAllClaims();
    public String deleteClaim(String claimId);
}
