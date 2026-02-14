package com.security.FraudShield.controller;

import com.security.FraudShield.dto.responseDto.FraudRuleResponseDTO;
import com.security.FraudShield.dto.responseDto.RuleViolationResponseDTO;
import com.security.FraudShield.entity.FraudRule;
import com.security.FraudShield.service.FraudRuleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// REST Controller for managing fraud detection rules and violations; ADMIN only
@RestController
@RequestMapping("/rules")
@PreAuthorize("hasRole('ADMIN')")
public class FraudRuleController {

    private static final Logger log = LoggerFactory.getLogger(FraudRuleController.class);
    private final FraudRuleService service;

    public FraudRuleController(FraudRuleService fraudRuleService) {
        this.service = fraudRuleService;
    }

    // Creates and persists a new fraud detection rule
    @PostMapping
    public ResponseEntity<FraudRule> addRule(@RequestBody FraudRule rule) {
        log.info("REST request to add a new fraud rule: {}", rule.getRuleName());

        FraudRule savedRule = service.addRule(rule);

        log.debug("Rule saved successfully with ID: {}", savedRule.getRuleId());

        return ResponseEntity.ok(savedRule);
    }

    // Retrieves all configured fraud rules currently in the system
    @GetMapping
    public ResponseEntity<List<FraudRuleResponseDTO>> getAllRules() {
        log.info("REST request to fetch all fraud rules");

        return ResponseEntity.ok(service.getAllRules());
    }

    // Partially updates an existing rule's threshold or hospital blacklist
    @PatchMapping("/{id}")
    @SuppressWarnings("unchecked")
    public ResponseEntity<FraudRule> patchRule(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        log.info("REST request to patch rule ID: {}", id);

        Double threshold = updates.containsKey("thresholdValue") ?
                Double.valueOf(updates.get("thresholdValue").toString()) : null;

        List<String> hospitals = (List<String>) updates.get("blockedHospitals");

        log.debug("Applying updates - Threshold: {}, Blocked Hospitals count: {}",
                threshold, (hospitals != null ? hospitals.size() : "0"));

        return ResponseEntity.ok(service.patchRule(id, threshold, hospitals));
    }

    // Triggers the fraud detection engine to process rules against claims data
    @PostMapping("/apply")
    public ResponseEntity<String> ApplyRules() {
        log.info("REST request to manually trigger fraud rule application engine");

        String response =  service.applyRules();

        log.info("Fraud rule application process completed successfully");

        return ResponseEntity.ok(response);
    }

    // Retrieves a list of all claims that have triggered fraud rule violations
    @GetMapping("/violation")
    public List<RuleViolationResponseDTO> getRuleViolation() {
        log.info("REST request to fetch all fraud rule violations");

        List<RuleViolationResponseDTO> violations = service.getALLRuleViolation();

        log.debug("Retrieved {} rule violations", violations.size());

        return violations;
    }
}