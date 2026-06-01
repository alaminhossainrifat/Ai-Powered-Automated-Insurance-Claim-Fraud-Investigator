export type DocumentType = 'ACCIDENT_PHOTO' | 'FIR' | 'REPAIR_BILL' | 'VEHICLE_INFO';

export interface ClaimDocument {
  id: number;
  claimId: number;
  documentType: DocumentType;
  filePath: string;
  extractedText: string;
  ocrStatus: 'PENDING' | 'DONE' | 'FAILED';
  uploadedAt: string;
}