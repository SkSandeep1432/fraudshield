package com.security.FraudShield.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.security.FraudShield.dto.responseDto.FraudReportResponseDTO;
import com.security.FraudShield.service.FraudReportService;

@RestController
@RequestMapping("fraud-report")
@PreAuthorize("hasRole('ADMIN')")
public class FraudReportController {

    private static final Logger log = LoggerFactory.getLogger(FraudReportController.class);
    private final FraudReportService fraudReportService;

    public FraudReportController(FraudReportService fraudReportService) {
        this.fraudReportService = fraudReportService;
    }

    @GetMapping
    public ResponseEntity<FraudReportResponseDTO> generateFraudReport() {
        log.info("REST request to generate a comprehensive fraud report");

        FraudReportResponseDTO report = fraudReportService.generateFraudReport();

        log.info("Fraud report generated successfully");
        log.debug("Report Summary: {}", report);

        return ResponseEntity.ok().body(report);
    }
}