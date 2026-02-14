package com.security.FraudShield.controller;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.security.FraudShield.dto.requestDto.UpdateClaimCaseRequestDTO;
import com.security.FraudShield.dto.responseDto.ClaimCaseResponseDTO;
import com.security.FraudShield.service.ClaimCaseService;

// REST Controller for managing insurance claim fraud cases
@RestController
@RequestMapping("/cases")
public class ClaimCaseController {

    private static final Logger log = LoggerFactory.getLogger(ClaimCaseController.class);
    private final ClaimCaseService claimCaseService;

    public ClaimCaseController(ClaimCaseService claimCaseService) {
        this.claimCaseService = claimCaseService;
    }

    // Retrieves all claim cases; restricted to ADMIN role
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<ClaimCaseResponseDTO> getAllCases() {
        log.info("REST request to get all claim cases");

        List<ClaimCaseResponseDTO> cases = claimCaseService.getAllCases();

        log.debug("Found {} cases", cases.size());

        return cases;
    }

    // Retrieves cases assigned to a specific investigator by their ID
    @GetMapping("/investigator/{id}")
    @PreAuthorize("hasRole('INVESTIGATOR')")
    public List<ClaimCaseResponseDTO> getCasesByInvestigator(@PathVariable Long id) {
        log.info("REST request to get cases for investigator ID: {}", id);

        return claimCaseService.getCasesByInvestigatorId(id);
    }

    // Triggers automated logic to generate cases for claims flagged as high-risk
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String createCasesWithHighRiskLevel() {
        log.info("REST request to trigger high-risk case creation");

        String result = claimCaseService.createCaseWithHighRiskLevel();

        log.info("Case creation process completed: {}", result);

        return result;
    }

    // Assigns an investigator to a specific case for review
    @PatchMapping("/{caseId}/assign/{investigatorId}")
    @PreAuthorize("hasRole('ADMIN')")
    public String assignInvestigator(@PathVariable("caseId") Long caseId, @PathVariable("investigatorId") Long investigatorId) {
        log.info("REST request to assign case ID {} to investigator ID {}", caseId, investigatorId);

        return claimCaseService.assignInvestigator(caseId, investigatorId);
    }

    // Updates case details and findings after an investigator review
    @PatchMapping("/{caseId}/investigate")
    @PreAuthorize("hasRole('INVESTIGATOR')")
    public String updateCaseAfterInvestigation(@PathVariable Long caseId, @RequestBody UpdateClaimCaseRequestDTO requestDTO) {
        log.info("REST request to update investigation for case ID: {}", caseId);

        log.debug("Update payload details: {}", requestDTO);

        return claimCaseService.updateClaimCaseAfterInvestigation(caseId, requestDTO);
    }
}