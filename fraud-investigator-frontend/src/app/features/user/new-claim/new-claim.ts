import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatStepperModule } from '@angular/material/stepper';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { ToastrService } from 'ngx-toastr';
import { ClaimService } from '../../../core/services/claim.service';
import { DocumentService } from '../../../core/services/document.service';
import { DocumentType } from '../../../core/models/document.model';

@Component({
  selector: 'app-new-claim',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatCardModule,
    MatStepperModule,
    MatSelectModule,
    MatIconModule
  ],
  templateUrl: './new-claim.html'
})
export class NewClaim {
  private claimService = inject(ClaimService);
  private documentService = inject(DocumentService);
  private router = inject(Router);
  private toastr = inject(ToastrService);

  createdClaimId = signal<number | null>(null);
  isSubmitting = signal(false);

  claimForm = inject(FormBuilder).group({
    vehicleNumber: ['', Validators.required],
    chassisNumber: ['', Validators.required],
    accidentDate: ['', Validators.required],
    accidentLocation: ['', Validators.required],
  });

  uploadedFiles: Record<DocumentType, File | null> = {
    ACCIDENT_PHOTO: null,
    FIR: null,
    REPAIR_BILL: null,
    VEHICLE_INFO: null,
  };

  documentTypes: DocumentType[] = ['ACCIDENT_PHOTO', 'FIR', 'REPAIR_BILL', 'VEHICLE_INFO'];

  getFileName(type: DocumentType): string {
    return this.uploadedFiles[type]?.name ?? '';
  }

  onFileChange(event: Event, type: DocumentType) {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files[0]) {
      this.uploadedFiles[type] = input.files[0];
    }
  }

  submitClaim() {
    if (this.claimForm.invalid) return;
    this.isSubmitting.set(true);
    this.claimService.createClaim(this.claimForm.value as any).subscribe({
      next: (response) => {
        const claimId = response.data?.id ?? response.id;
        this.createdClaimId.set(claimId);
        this.toastr.success('Claim created successfully!');
        this.isSubmitting.set(false);
      },
      error: () => {
        this.toastr.error('Failed to create claim');
        this.isSubmitting.set(false);
      }
    });
  }

  uploadFile(type: DocumentType) {
    const file = this.uploadedFiles[type];
    const claimId = this.createdClaimId();
    if (!file || !claimId) return;

    this.documentService.uploadDocument(claimId, file, type).subscribe({
      next: () => this.toastr.success(`${type} uploaded successfully!`),
      error: () => this.toastr.error(`Failed to upload ${type}`)
    });
  }

  finalSubmit() {
    const claimId = this.createdClaimId();
    if (!claimId) return;
    this.isSubmitting.set(true);
    this.claimService.analyzeClaim(claimId).subscribe({
      next: () => {
        this.toastr.success('Claim submitted for analysis!');
        this.router.navigate(['/claims/my']);
      },
      error: () => {
        this.toastr.error('Analysis failed');
        this.isSubmitting.set(false);
      }
    });
  }
}