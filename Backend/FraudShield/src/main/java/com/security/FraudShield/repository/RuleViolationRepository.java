package com.security.FraudShield.repository;

import com.security.FraudShield.entity.RuleViolation;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RuleViolationRepository extends JpaRepository<RuleViolation,Long> {
    void deleteByClaim_ClaimId(String claimId);
}
