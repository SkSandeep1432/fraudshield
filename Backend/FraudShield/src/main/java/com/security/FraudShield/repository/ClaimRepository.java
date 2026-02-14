package com.security.FraudShield.repository;

import com.security.FraudShield.entity.Claim;
import com.security.FraudShield.enums.ClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClaimRepository extends JpaRepository<Claim,String> {
    boolean existsByClaimId(String claimId);
    List<Claim> findByStatus(ClaimStatus claimStatus);

}
