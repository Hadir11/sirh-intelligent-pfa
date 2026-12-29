import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, map, tap } from 'rxjs';
import { LoginRequest, LoginResponse } from '../models/auth.model';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class AuthService {

  private apiUrl = `${environment.apiBaseUrl}/api/auth`;

  constructor(private http: HttpClient, private router: Router) {}

  login(credentials: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.apiUrl}/login`, credentials).pipe(
      tap(response => {
        localStorage.setItem('token', response.token);
        localStorage.setItem('role', response.role);
        localStorage.setItem('email', response.email);
        localStorage.setItem('utilisateurId', String(response.utilisateurId));
      })
    );
  }

  me(): Observable<LoginResponse> {
    return this.http.get<Omit<LoginResponse, 'token'>>(`${this.apiUrl}/me`).pipe(
      map(response => ({ ...response, token: this.getToken() ?? '' })),
      tap(response => {
        localStorage.setItem('role', response.role);
        localStorage.setItem('email', response.email);
        localStorage.setItem('utilisateurId', String(response.utilisateurId));
      })
    );
  }

  logout(): void {
    localStorage.clear();
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  getRole(): string | null {
    return localStorage.getItem('role');
  }

  getEmail(): string | null {
    return localStorage.getItem('email');
  }

  getUtilisateurId(): number | null {
    const id = localStorage.getItem('utilisateurId');
    return id ? Number(id) : null;
  }

  hasRole(...roles: string[]): boolean {
    const role = this.getRole();
    return !!role && roles.includes(role);
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }
}