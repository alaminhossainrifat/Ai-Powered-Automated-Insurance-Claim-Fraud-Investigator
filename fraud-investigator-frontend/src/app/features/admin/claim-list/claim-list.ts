import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { DatePipe } from '@angular/common';
import { ClaimService } from '../../../core/services/claim.service';
import { Claim, ClaimStatus } from '../../../core/models/claim.model';
import { AuthService } from '../../../core/services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-claim-list',
  standalone: true,
  imports: [RouterLink, MatCardModule, MatButtonModule, MatIconModule, MatTableModule, DatePipe],
  templateUrl: './claim-list.html'
})
export class ClaimList implements OnInit {
  private claimService = inject(ClaimService);
  private authService = inject(AuthService);
  private router = inject(Router);

  allClaims = signal<Claim[]>([]);
  filterStatus = signal<ClaimStatus | 'ALL'>('ALL');

  filteredClaims = computed(() => {
    const status = this.filterStatus();
    if (status === 'ALL') return this.allClaims();
    return this.allClaims().filter(c => c.status === status);
  });

  statuses: (ClaimStatus | 'ALL')[] = ['ALL', 'PENDING', 'REVIEW', 'APPROVED', 'REJECTED'];
  displayedColumns = ['vehicleNumber', 'accidentLocation', 'accidentDate', 'status', 'fraudScore', 'actions'];

  ngOnInit() {
    this.claimService.getAllClaims().subscribe({
      next: (response) => {
        const data = response.data ?? response;
        this.allClaims.set(data);
      }
    });
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}