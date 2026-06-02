import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { ToastrService } from 'ngx-toastr';
import { ClaimService } from '../../../core/services/claim.service';
import { FraudReport } from '../../../core/models/fraud-report.model';
import { ClaimStatus } from '../../../core/models/claim.model';

@Component({
  selector: 'app-fraud-report',
  standalone: true,
  imports: [
    RouterLink,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatDividerModule,
    MatProgressBarModule
  ],
  templateUrl: './fraud-report.html'
})
export class FraudReportComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private claimService = inject(ClaimService);
  private router = inject(Router);
  private toastr = inject(ToastrService);

  report = signal<FraudReport | null>(null);
  isLoading = signal(true);

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.claimService.getFraudReport(id).subscribe({
      next: (response) => {
        this.report.set(response.data ?? response); 
        this.isLoading.set(false);
      },
      error: () => this.isLoading.set(false)
    });
  }

  updateStatus(status: ClaimStatus) {
    const id = this.report()?.claim?.id;
    if (!id) return;
    this.claimService.updateStatus(id, status).subscribe({
      next: () => {
        this.toastr.success(`Status updated to ${status}`);
        this.router.navigate(['/admin/claims']);
      },
      error: () => this.toastr.error('Failed to update status')
    });
  }
}