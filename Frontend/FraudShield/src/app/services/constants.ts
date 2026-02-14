// shared constants used by services
export const CLAIM_STATUS = {
  APPROVED: 'APPROVED',
  REJECTED: 'REJECTED',
  PENDING: 'PENDING',
  FRAUD_DETECTED: 'FRAUD_DETECTED',
} as const;

export const CASE_STATUS = {
  OPEN: 'OPEN',
  PENDING: 'PENDING',  
  COMPLETED: 'COMPLETED'
} as const;

