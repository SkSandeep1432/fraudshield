package com.security.FraudShield.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.security.FraudShield.dto.responseDto.FraudReportResponseDTO;
import com.security.FraudShield.entity.Claim;
import com.security.FraudShield.entity.ClaimCase;
import com.security.FraudShield.enums.CaseStatus;
import com.security.FraudShield.enums.ClaimStatus;
import com.security.FraudShield.repository.ClaimCaseRepository;
import com.security.FraudShield.repository.ClaimRepository;
import com.security.FraudShield.service.FraudReportService;

// Service for generating analytical reports on fraud trends and detection accuracy
@Service
public class FraudReportServiceImpl implements FraudReportService {

    private static final Logger log = LoggerFactory.getLogger(FraudReportServiceImpl.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final ClaimRepository claimRepository;
    private final ClaimCaseRepository claimCaseRepository;

    public FraudReportServiceImpl(ClaimRepository claimRepository, ClaimCaseRepository claimCaseRepository) {
        this.claimRepository = claimRepository;
        this.claimCaseRepository = claimCaseRepository;
    }

    // Aggregates claims and cases to build a complete statistical fraud analysis report
    @Override
    public FraudReportResponseDTO generateFraudReport() {
        log.info("Starting fraud report generation process...");

        List<Claim> claims = claimRepository.findAll();
        List<ClaimCase> cases = claimCaseRepository.findAll();

        log.debug("Data retrieved: {} claims and {} cases found.", claims.size(), cases.size());

        long totalClaims = claims.size();
        long flaggedClaimsCount = countClaimsByStatus(claims, ClaimStatus.REJECTED);

        log.debug("Calculating trends and accuracy metrics...");
        Map<String, Long> monthlyTrend = calculateMonthlyTrend(claims, 6);
        double accuracy = calculateDetectionAccuracy(cases);
        double fraudRate = calculateRate(flaggedClaimsCount, totalClaims);

        log.info("Fraud report generation completed successfully.");
        return buildResponseDTO(totalClaims, flaggedClaimsCount, fraudRate, accuracy, monthlyTrend);
    }

    // Filters and counts claims based on the provided status
    private long countClaimsByStatus(List<Claim> claims, ClaimStatus status) {
        return claims.stream()
                .filter(c -> status == c.getStatus())
                .count();
    }

    // Groups rejected claims by month to visualize fraud patterns over the last X months
    private Map<String, Long> calculateMonthlyTrend(List<Claim> claims, int monthsBack) {
        Map<String, Long> monthlyTrend = initializeEmptyMonthlyMap(monthsBack);
        LocalDate cutOffDate = LocalDate.now().minusMonths(monthsBack);

        claims.stream()
                .filter(c -> ClaimStatus.REJECTED == c.getStatus() && c.getClaimDate() != null)
                .forEach(c -> {
                    try {
                        LocalDate claimDate = LocalDate.parse(c.getClaimDate(), DATE_FORMATTER);
                        if (!claimDate.isBefore(cutOffDate)) {
                            String monthName = claimDate.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                            monthlyTrend.computeIfPresent(monthName, (key, val) -> val + 1);
                        }
                    } catch (Exception e) {
                        log.warn("Failed to parse date for claim ID {}: {}", c.getClaimId(), c.getClaimDate());
                    }
                });

        return monthlyTrend;
    }

    // Pre-populates the trend map with the last X months for consistent data structure
    private Map<String, Long> initializeEmptyMonthlyMap(int months) {

        Map<String, Long> map = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();

        for (int i = 0; i < months; i++) {
            String monthName = today.minusMonths(i)
                    .getMonth()
                    .getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            map.put(monthName, 0L);
        }

        return map;
    }

    // Measures detection accuracy based on the ratio of confirmed fraud in completed cases
    private double calculateDetectionAccuracy(List<ClaimCase> cases) {

        List<ClaimCase> completedCases = cases.stream()
                .filter(c -> CaseStatus.COMPLETED == c.getStatus())
                .toList();

        if (completedCases.isEmpty()) {
            log.debug("No completed cases found; accuracy defaulted to 0.0");
            return 0.0;
        }

        long confirmedFraud = completedCases.stream()
                .filter(ClaimCase::getFraud)
                .count();

        return ((double) confirmedFraud / completedCases.size()) * 100;
    }

    // Simple percentage calculation helper
    private double calculateRate(long part, long total) {
        return total > 0 ? ((double) part / total) * 100 : 0.0;
    }

    // Formats raw analytical data into a presentation-ready DTO
    private FraudReportResponseDTO buildResponseDTO(long totalClaims, long flaggedCount,
                                                    double fraudRate, double accuracy,
                                                    Map<String, Long> monthlyTrend) {
        FraudReportResponseDTO response = new FraudReportResponseDTO();
        response.setTotalClaims(totalClaims);
        response.setTotalFraudCases(flaggedCount);
        response.setFraudRate(String.format("%.2f%%", fraudRate));
        response.setDetectionAccuracy(String.format("%.1f%%", accuracy));
        response.setMonthlyTrend(monthlyTrend);
        return response;
    }
}