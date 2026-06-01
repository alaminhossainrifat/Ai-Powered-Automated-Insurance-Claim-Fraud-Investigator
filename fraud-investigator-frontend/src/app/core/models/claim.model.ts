export type ClaimStatus = 'PENDING' | 'REVIEW' | 'APPROVED' | 'REJECTED';

export interface Claim {
  id: number;
  userId: number;
  vehicleNumber: string;
  chassisNumber: string;
  accidentDate: string;
  accidentLocation: string;
  status: ClaimStatus;
  fraudScore: number;
  createdAt: string;
}

export interface CreateClaimRequest {
  vehicleNumber: string;
  chassisNumber: string;
  accidentDate: string;
  accidentLocation: string;
}