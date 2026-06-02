import { ClaimDocument } from './document.model';

export type Severity = 'HIGH' | 'MEDIUM' | 'LOW';

export interface FraudFlag {
  id: number;
  flagType: string;
  description: string;
  severity: Severity;
}

export interface FraudReport {
  claim: any;
  fraudScore?: number;
  riskLevel?: string;
  fraudFlags: FraudFlag[];
  totalFlags: number;
  highSeverityFlags: number;
  recommendation: string;
  documents?: ClaimDocument[];
}