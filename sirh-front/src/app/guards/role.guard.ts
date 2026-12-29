import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../core/services/auth.service';

export const adminGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.hasRole('ADMIN_RH')) return true;
  router.navigate(['/dashboard']);
  return false;
};

export const recruteurGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.hasRole('ADMIN_RH', 'RECRUTEUR')) return true;
  router.navigate(['/dashboard']);
  return false;
};

export const managerGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.hasRole('ADMIN_RH', 'MANAGER')) return true;
  router.navigate(['/dashboard']);
  return false;
};

export const candidatGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.hasRole('CANDIDAT')) return true;
  router.navigate(['/dashboard']);
  return false;
};