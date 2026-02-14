export interface FraudRule {
    ruleID: number;
    ruleName: string;
    description: string;
    thresholdValue?: number;
    blockedHospitals?: string[];
}