package com.security.FraudShield.repository;

import com.security.FraudShield.entity.RiskScore;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface RiskScoreRepository extends JpaRepository<RiskScore,Long> {
    Boolean existsByClaim_ClaimId(String claimId);
    void deleteByClaim_ClaimId(String claimId);
}
