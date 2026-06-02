import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';
import { DatePipe, SlicePipe } from '@angular/common';
import { ToastrService } from 'ngx-toastr';
import { ClaimService } from '../../../core/services/claim.service';
import { Claim, ClaimStatus } from '../../../core/models/claim.model';
import { ClaimDocument } from '../../../core/models/document.model';
import { DocumentService } from '../../../core/services/document.service';

@Component({
  selector: 'app-claim-detail',
  standalone: true,
  imports: [RouterLink, MatCardModule, MatButtonModule, MatIconModule, MatDividerModule, DatePipe, SlicePipe],
  templateUrl: './claim-detail.html'
})
export class ClaimDetail implements OnInit {
  private route = inject(ActivatedRoute);
  private claimService = inject(ClaimService);
  private documentService = inject(DocumentService);
  private router = inject(Router);
  private toastr = inject(ToastrService);

  claim = signal<Claim | null>(null);
  documents = signal<ClaimDocument[]>([]);
  isLoading = signal(true);

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.claimService.getClaimById(id).subscribe({
      next: (response) => {
        this.claim.set(response.data ?? response);
        this.isLoading.set(false);
      }
    });
    this.documentService.getDocuments(id).subscribe({
      next: (response) => {
        this.documents.set(response.data ?? response);
      }
    });
  }

  updateStatus(status: ClaimStatus) {
    const id = this.claim()?.id;
    if (!id) return;
    this.claimService.updateStatus(id, status).subscribe({
      next: () => {
        this.toastr.success(`Status updated to ${status}`);
        this.router.navigate(['/admin/claims']);
      },
      error: () => this.toastr.error('Failed to update status')
    });
  }

  viewReport() {
    this.router.navigate(['/admin/reports', this.claim()?.id]);
  }
}