package com.security.FraudShield.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import com.security.FraudShield.exceptions.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.security.FraudShield.dto.requestDto.UpdateClaimCaseRequestDTO;
import com.security.FraudShield.dto.responseDto.ClaimCaseResponseDTO;
import com.security.FraudShield.entity.Claim;
import com.security.FraudShield.entity.ClaimCase;
import com.security.FraudShield.entity.User;
import com.security.FraudShield.enums.CaseStatus;
import com.security.FraudShield.enums.ClaimStatus;
import com.security.FraudShield.repository.ClaimCaseRepository;
import com.security.FraudShield.repository.ClaimRepository;
import com.security.FraudShield.repository.UserRepository;
import com.security.FraudShield.service.ClaimCaseService;

import jakarta.transaction.Transactional;

// Service implementation for managing fraud case creation, assignment, and resolution
@Service
public class ClaimCaseServiceImpl implements ClaimCaseService {

    private static final Logger log = LoggerFactory.getLogger(ClaimCaseServiceImpl.class);
    private final ClaimCaseRepository claimCaseRepository;
    private final ClaimRepository claimRepository;
    private final UserRepository userRepository;

    public ClaimCaseServiceImpl(ClaimCaseRepository claimCaseRepository, ClaimRepository claimRepository, UserRepository userRepository) {
        this.claimCaseRepository = claimCaseRepository;
        this.claimRepository = claimRepository;
        this.userRepository = userRepository;
    }

    // Identifies pending claims flagged as high-risk and converts them into investigation cases
    @Override
    @Transactional
    public String createCaseWithHighRiskLevel() {
        log.info("Starting automated case creation for high-risk claims...");

        List<String> highRiskClaimIds = claimCaseRepository.findHighRiskPendingClaimIds();

        if (highRiskClaimIds.isEmpty()) {
            log.info("No high-risk pending claims found. Skipping case creation.");
            return "No cases to create.";
        }

        log.debug("Found {} high-risk claim IDs: {}", highRiskClaimIds.size(), highRiskClaimIds);

        List<Claim> existingClaims = claimRepository.findAllById(highRiskClaimIds);

        List<ClaimCase> newCases = existingClaims.stream().map(claim -> {
            ClaimCase claimCase = new ClaimCase();
            claimCase.setClaim(claim);
            claimCase.setInvestigator(null);
            claimCase.setStatus(CaseStatus.OPEN);
            claimCase.setResolutionNotes(null);
            claimCase.setFraud(true);
            return claimCase;
        }).collect(Collectors.toList());

        claimCaseRepository.saveAll(newCases);
        log.info("Successfully created and persisted {} new fraud cases.", newCases.size());

        return "Created " + newCases.size() + " cases.";
    }

    // Fetches all fraud cases currently in the system and maps them to DTOs
    @Override
    public List<ClaimCaseResponseDTO> getAllCases() {
        log.info("Fetching all fraud cases from the database");

        return claimCaseRepository.findAll().stream()
                .map(this::convertToDto)
                .toList();
    }

    // Assigns an investigator to a case and updates the associated claim status to PENDING
    @Override
    @Transactional
    public String assignInvestigator(Long caseId, Long investigatorId) {
        log.info("Attempting to assign case ID {} to investigator ID {}", caseId, investigatorId);

        ClaimCase claimCase = claimCaseRepository.findById(caseId).orElseThrow(() -> {
            log.error("Assignment failed: Case ID {} not found", caseId);

            return new ResourceNotFoundException(String.format("Case not Found with this id %d", caseId));
        });

        User investigator = userRepository.findById(investigatorId).orElseThrow(() -> {
            log.error("Assignment failed: Investigator ID {} not found", investigatorId);

            return new ResourceNotFoundException(String.format("Investigator not found with this Id %d", investigatorId));
        });

        Claim claim = claimCase.getClaim();
        claim.setStatus(ClaimStatus.PENDING);
        claimCase.setInvestigator(investigator);
        claimCase.setStatus(CaseStatus.PENDING);

        claimCaseRepository.save(claimCase);
        claimRepository.save(claim);

        log.info("Case ID {} successfully assigned to investigator: {}", caseId, investigator.getName());

        return "Case Successfully assigned to investigator";
    }

    // Retrieves all cases assigned to a specific investigator
    @Override
    public List<ClaimCaseResponseDTO> getCasesByInvestigatorId(Long investigatorId) {
        log.info("Fetching cases for investigator ID: {}", investigatorId);

        List<ClaimCase> cases = claimCaseRepository.findByInvestigatorId(investigatorId);

        // Check if the list is null or empty
        if (cases == null || cases.isEmpty()) {
            log.error("No cases found for investigator ID: {}", investigatorId);

            throw new ResourceNotFoundException("No cases found for investigator with ID: " + investigatorId);
        }

        return cases.stream()
                .map(this::convertToDto)
                .toList();
    }

    // Finalizes the investigation by updating the case status and resolving the original claim
    @Override
    @Transactional
    public String updateClaimCaseAfterInvestigation(Long caseId, UpdateClaimCaseRequestDTO claimCaseDto) {
        log.info("Updating investigation results for case ID: {}", caseId);

        ClaimCase claimCase = claimCaseRepository.findById(caseId).orElseThrow(() -> {
            log.error("Update failed: Case ID {} not found", caseId);

            return new ResourceNotFoundException(String.format("Case Not Found with this %s", caseId));
        });

        claimCase.setResolutionNotes(claimCaseDto.getResolutionNotes());
        claimCase.setFraud(claimCaseDto.getFraud());
        claimCase.setStatus(CaseStatus.COMPLETED);

        Claim claim = claimCase.getClaim();
        if (Boolean.TRUE.equals(claimCase.getFraud())) {
            log.warn("Case ID {} flagged as FRAUD. Claim ID {} will be REJECTED.", caseId, claim.getClaimId());

            claim.setStatus(ClaimStatus.REJECTED);
        } else {
            log.info("Case ID {} flagged as GENUINE. Claim ID {} will be APPROVED.", caseId, claim.getClaimId());

            claim.setStatus(ClaimStatus.APPROVED);
        }

        claimCaseRepository.save(claimCase);
        claimRepository.save(claim);

        log.info("Investigation for case ID {} finalized and claim status updated.", caseId);

        return "Case Status Updated Successfully";
    }

    // Helper method to convert a ClaimCase entity to a Response DTO
    private ClaimCaseResponseDTO convertToDto(ClaimCase claimCase) {
        log.trace("Mapping ClaimCase entity ID {} to DTO", claimCase.getCaseId());
        ClaimCaseResponseDTO dto = new ClaimCaseResponseDTO();
        dto.setCaseId(claimCase.getCaseId());
        dto.setClaimId(claimCase.getClaim().getClaimId());
        dto.setInvestigatorId(claimCase.getInvestigator() != null ? claimCase.getInvestigator().getId() : null);
        dto.setFraud(claimCase.getFraud());
        dto.setResolutionNotes(claimCase.getResolutionNotes());
        dto.setStatus(claimCase.getStatus());
        return dto;
    }
}