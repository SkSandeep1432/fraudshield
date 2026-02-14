package com.security.FraudShield.service.impl;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.poiji.bind.Poiji;
import com.poiji.exception.PoijiExcelType;
import com.security.FraudShield.dto.requestDto.ClaimRequestDTO;
import com.security.FraudShield.dto.responseDto.ClaimsUploadStatusResponseDTO;
import com.security.FraudShield.entity.Claim;
import com.security.FraudShield.enums.ClaimStatus;
import com.security.FraudShield.repository.ClaimCaseRepository;
import com.security.FraudShield.repository.ClaimRepository;
import com.security.FraudShield.repository.RiskScoreRepository;
import com.security.FraudShield.repository.RuleViolationRepository;
import com.security.FraudShield.service.ClaimService;

// Service for managing claims data, bulk Excel uploads, and cascading deletions
@Service
public class ClaimServiceImpl implements ClaimService {

    private static final Logger log = LoggerFactory.getLogger(ClaimServiceImpl.class);

    private final ClaimRepository claimRepository;
    private final ClaimCaseRepository claimCaseRepository;
    private final RiskScoreRepository riskScoreRepository;
    private final RuleViolationRepository ruleViolationRepository;

    private static final List<DateTimeFormatter> DATE_FORMATS = Arrays.asList(
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),
            DateTimeFormatter.ofPattern("d/M/yyyy"),
            DateTimeFormatter.ofPattern("yyyy.MM.dd")
    );

    public ClaimServiceImpl(ClaimRepository claimRepository, ClaimCaseRepository claimCaseRepository,
                            RiskScoreRepository riskScoreRepository, RuleViolationRepository ruleViolationRepository) {
        this.claimRepository = claimRepository;
        this.claimCaseRepository = claimCaseRepository;
        this.riskScoreRepository = riskScoreRepository;
        this.ruleViolationRepository = ruleViolationRepository;
    }

    // Retrieves all claims from the database
    @Override
    public List<Claim> getAllClaims() {
        log.info("Fetching all claims from database");
        return claimRepository.findAll();
    }

    // Parses an Excel file and converts rows into Claim entities using Poiji
    @Override
    public ClaimsUploadStatusResponseDTO processClaimsExcel(MultipartFile file) {
        log.info("Starting Excel processing for file: {}", file.getOriginalFilename());

        try (InputStream stream = file.getInputStream()) {
            PoijiExcelType type = getExcelType(file);
            List<ClaimRequestDTO> excelData = Poiji.fromExcel(stream, type, ClaimRequestDTO.class);

            if (excelData == null || excelData.isEmpty()) {
                log.warn("Excel file {} is empty or invalid", file.getOriginalFilename());
                return new ClaimsUploadStatusResponseDTO(0, 0, "Excel file is empty.");
            }

            log.info("Extracted {} rows from Excel. Proceeding to validation.", excelData.size());
            return processDataRows(excelData);

        } catch (Exception e) {
            log.error("Critical error during Excel processing: {}", e.getMessage());
            throw new RuntimeException("Excel processing failed: " + e.getMessage());
        }
    }

    // Deletes a claim and all associated records across cases, risk scores, and violations
    @Override
    @Transactional
    public String deleteClaim(String claimId) {
        log.info("Initiating cascading delete for Claim ID: {}", claimId);

        claimCaseRepository.deleteByClaim_ClaimId(claimId);
        riskScoreRepository.deleteByClaim_ClaimId(claimId);
        ruleViolationRepository.deleteByClaim_ClaimId(claimId);
        claimRepository.deleteById(claimId);

        log.info("Successfully deleted Claim ID: {} and all related records", claimId);
        return "Deleted";
    }

    // Identifies whether the file is .xls or .xlsx
    private PoijiExcelType getExcelType(MultipartFile file) {

        String filename = file.getOriginalFilename();
        return (filename != null && filename.endsWith(".xlsx")) ? PoijiExcelType.XLSX : PoijiExcelType.XLS;
    }

    // Iterates through DTOs, validates data, and saves valid claims to the database
    private ClaimsUploadStatusResponseDTO processDataRows(List<ClaimRequestDTO> excelData) {

        List<Claim> claimsToSave = new ArrayList<>();
        Set<String> seenClaimIdsInFile = new HashSet<>();
        List<String> errorReports = new ArrayList<>();
        int successCount = 0;

        for (int i = 0; i < excelData.size(); i++) {
            ClaimRequestDTO dto = excelData.get(i);
            int rowNum = i + 1;

            String errorMessage = validateDto(dto, seenClaimIdsInFile);

            if (errorMessage != null) {
                log.debug("Validation failed at Row {}: {}", rowNum, errorMessage);

                errorReports.add("Row " + rowNum + ": " + errorMessage);
                continue;
            }

            seenClaimIdsInFile.add(dto.getClaimId());
            claimsToSave.add(convertToEntity(dto));
            successCount++;
        }

        if (!claimsToSave.isEmpty()) {
            log.info("Saving {} valid claims to database", claimsToSave.size());

            claimRepository.saveAll(claimsToSave);
        }

        return buildResponse(excelData.size(), successCount, errorReports);
    }

    // Checks for required fields, valid amounts, date formats, and unique IDs
    private String validateDto(ClaimRequestDTO dto, Set<String> seenIds) {

        if (dto.getClaimId() == null || dto.getClaimId().isBlank()) return "Missing Claim ID";
        if (dto.getPolicyHolderId() == null || dto.getPolicyHolderId().isBlank()) return "Missing Policy Holder";
        if (dto.getAmount() == null || dto.getAmount() <= 0) return "Invalid Amount";

        String normalizedDate = parseAndNormalizeDate(dto.getClaimDate());
        if (dto.getClaimDate() == null || normalizedDate == null) {
            return "Invalid Date Format (Raw value: " + dto.getClaimDate() + ")";
        }

        if (seenIds.contains(dto.getClaimId())) return "Duplicate ID in file";

        if (claimRepository.existsByClaimId(dto.getClaimId())) {
            return "ID already exists in database";
        }

        return null;
    }

    // Maps a ClaimRequestDTO to a Claim entity
    private Claim convertToEntity(ClaimRequestDTO dto) {

        Claim claim = new Claim();

        claim.setClaimId(dto.getClaimId());
        claim.setPolicyHolderId(dto.getPolicyHolderId());
        claim.setAmount(dto.getAmount());
        claim.setClaimDate(parseAndNormalizeDate(dto.getClaimDate()));
        claim.setHospitalName(dto.getHospitalName());
        claim.setStatus(ClaimStatus.NEW);

        return claim;
    }

    // Normalizes raw Excel date strings or serial numbers into yyyy-MM-dd format
    private String parseAndNormalizeDate(String rawDate) {

        if (rawDate == null || rawDate.isBlank()) return null;

        String trimmedDate = rawDate.trim();

        if (trimmedDate.matches("\\d+(\\.\\d+)?")) {
            try {
                long days = (long) Double.parseDouble(trimmedDate);
                return LocalDate.of(1899, 12, 30).plusDays(days).toString();
            } catch (Exception ignored) {}
        }

        for (DateTimeFormatter formatter : DATE_FORMATS) {
            try {
                return LocalDate.parse(trimmedDate, formatter).toString();
            } catch (DateTimeParseException ignored) {}
        }

        log.trace("Failed to parse date string: {}", rawDate);

        return null;
    }

    // Constructs the final status report for the Excel upload process
    private ClaimsUploadStatusResponseDTO buildResponse(int total, int success, List<String> errors) {
        int failures = total - success;
        log.info("Upload Summary - Total: {}, Success: {}, Failures: {}", total, success, failures);

        String summary = String.format("Processed %d rows. Success: %d, Failures: %d.", total, success, failures);
        String detailedErrors = errors.isEmpty() ? "" : " Errors: " + String.join(" | ", errors);

        return new ClaimsUploadStatusResponseDTO(success, failures, summary + detailedErrors);
    }
}