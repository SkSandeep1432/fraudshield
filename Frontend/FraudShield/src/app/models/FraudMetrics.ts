export interface FraudMetric {
  id?: string;
  fraudRate: string;
  detectionAccuracy: string;
  totalFraudCases: number;
  totalClaims: number;
  monthlyTrend: Record<string, number>;
}
