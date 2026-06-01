import { Claim } from './claim.model';
import { ClaimDocument } from './document.model';

export type Severity = 'HIGH' | 'MEDIUM' | 'LOW';

export interface FraudFlag {
  id: number;
  flagType: string;
  description: string;
  severity: Severity;
}

export interface FraudReport {
  claim: Claim;
  fraudScore: number;
  riskLevel: 'HIGH' | 'MEDIUM' | 'LOW' | 'NONE';
  flags: FraudFlag[];
  aiAnalysis: string;
  documents: ClaimDocument[];
}