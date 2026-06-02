import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { adminGuard } from './core/guards/role.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },

  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login')
      .then(m => m.LoginComponent)
  },
  {
    path: 'register',
    loadComponent: () => import('./features/auth/register/register')
      .then(m => m.RegisterComponent)
  },

  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () => import('./features/user/dashboard/dashboard')
      .then(m => m.Dashboard)
  },
  {
    path: 'claims/new',
    canActivate: [authGuard],
    loadComponent: () => import('./features/user/new-claim/new-claim')
      .then(m => m.NewClaim)
  },
  {
    path: 'claims/my',
    canActivate: [authGuard],
    loadComponent: () => import('./features/user/my-claims/my-claims')
      .then(m => m.MyClaims)
  },

  {
    path: 'admin',
    canActivate: [authGuard, adminGuard],
    children: [
      {
        path: 'claims',
        loadComponent: () => import('./features/admin/claim-list/claim-list')
          .then(m => m.ClaimList)
      },
      {
        path: 'claims/:id',
        loadComponent: () => import('./features/admin/claim-detail/claim-detail')
          .then(m => m.ClaimDetail)
      },
      {
        path: 'reports/:id',
        loadComponent: () => import('./features/admin/fraud-report/fraud-report')
          .then(m => m.FraudReportComponent)
      }
    ]
  },

  { path: '**', redirectTo: 'login' }
];