package com.security.FraudShield.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.security.FraudShield.dto.responseDto.ClaimsUploadStatusResponseDTO;
import com.security.FraudShield.entity.Claim;
import com.security.FraudShield.service.ClaimService;

// REST Controller for managing insurance claims; restricted to ADMIN role
@RestController
@RequestMapping("/claim")
@PreAuthorize("hasRole('ADMIN')")
public class ClaimController {

    private static final Logger log = LoggerFactory.getLogger(ClaimController.class);
    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    // Retrieves a complete list of all insurance claims in the system
    @GetMapping
    public List<Claim> getAllClaims() {
        log.info("REST request to fetch all claims");

        List<Claim> claims = claimService.getAllClaims();

        log.debug("Successfully retrieved {} claims", claims.size());

        return claims;
    }

    // Processes an uploaded Excel file to bulk-import claim records
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ClaimsUploadStatusResponseDTO> uploadClaims(@RequestParam("file") MultipartFile file) {
        log.info("REST request to upload claims file: {}", file.getOriginalFilename());

        if (file.isEmpty()) {
            log.warn("Upload attempted with an empty file");

            return ResponseEntity.badRequest().build();
        }

        ClaimsUploadStatusResponseDTO response = claimService.processClaimsExcel(file);

        log.info("File processing completed for: {}", file.getOriginalFilename());

        return ResponseEntity.ok(response);
    }

    // Permanently deletes a specific claim by its unique ID
    @DeleteMapping("/{claimId}")
    public String deleteClaim(@PathVariable String claimId) {
        log.info("REST request to delete claim with ID: {}", claimId);

        String result = claimService.deleteClaim(claimId);

        log.debug("Deletion result for ID {}: {}", claimId, result);

        return result;
    }
}