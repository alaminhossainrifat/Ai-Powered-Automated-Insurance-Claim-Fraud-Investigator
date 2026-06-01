import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { ClaimService } from '../../../core/services/claim.service';
import { Claim } from '../../../core/models/claim.model';
import { DatePipe } from '@angular/common';

@Component({
  selector: 'app-my-claims',
  standalone: true,
  imports: [RouterLink, MatCardModule, MatButtonModule, MatIconModule, DatePipe],
  templateUrl: './my-claims.html'
})
export class MyClaims implements OnInit {
  private claimService = inject(ClaimService);

  claims = signal<Claim[]>([]);
  isLoading = signal(true);

  ngOnInit() {
    this.claimService.getMyClaims().subscribe({
      next: (response) => {
        const data = response.data ?? response;
        this.claims.set(data);
        this.isLoading.set(false);
      },
      error: () => this.isLoading.set(false)
    });
  }
}