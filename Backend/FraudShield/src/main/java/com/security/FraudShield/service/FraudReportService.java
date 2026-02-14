package com.security.FraudShield.service;

import com.security.FraudShield.dto.responseDto.FraudReportResponseDTO;

public interface FraudReportService {
    public FraudReportResponseDTO generateFraudReport();
}
