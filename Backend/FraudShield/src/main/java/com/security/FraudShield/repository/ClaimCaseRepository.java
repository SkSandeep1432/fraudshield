package com.security.FraudShield.repository;

import com.security.FraudShield.entity.ClaimCase;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClaimCaseRepository extends JpaRepository<ClaimCase,Long> {
    List<ClaimCase> findByInvestigatorId(Long investigatorId);

    @Transactional
    void deleteByClaim_ClaimId(String claimId);

    @Query(value = "SELECT rs.claim_id " +
            "FROM risk_score rs " +
            "LEFT JOIN claim_case cc ON rs.claim_id = cc.claim_id " +
            "WHERE rs.risk_level = 'HIGH' " +
            "AND cc.claim_id IS NULL",
            nativeQuery = true)
    List<String> findHighRiskPendingClaimIds();
}
