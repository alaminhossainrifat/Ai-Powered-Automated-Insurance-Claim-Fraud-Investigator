import { Component, inject, OnInit, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { ClaimService } from '../../../core/services/claim.service';
import { AuthService } from '../../../core/services/auth.service';
import { Claim } from '../../../core/models/claim.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [RouterLink, MatCardModule, MatButtonModule, MatIconModule],
  templateUrl: './dashboard.html'
})
export class Dashboard implements OnInit {
  private claimService = inject(ClaimService);
  private authService = inject(AuthService);
  private router = inject(Router);

  claims = signal<Claim[]>([]);
  totalClaims = signal(0);
  pendingClaims = signal(0);
  approvedClaims = signal(0);
  rejectedClaims = signal(0);

  ngOnInit() {
    this.claimService.getMyClaims().subscribe({
      next: (response) => {
        const data = response.data ?? response;
        this.claims.set(data);
        this.totalClaims.set(data.length);
        this.pendingClaims.set(data.filter((c: Claim) => c.status === 'PENDING').length);
        this.approvedClaims.set(data.filter((c: Claim) => c.status === 'APPROVED').length);
        this.rejectedClaims.set(data.filter((c: Claim) => c.status === 'REJECTED').length);
      }
    });
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}