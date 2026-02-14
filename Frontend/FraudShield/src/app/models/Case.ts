export interface Case {
  caseId: number;
  claimId: string;
  investigatorId: number | null;
  status: string;
  resolutionNotes: string;
  fraud: boolean;
}
