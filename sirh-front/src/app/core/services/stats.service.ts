import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class StatsService {
  private apiUrl = `${environment.apiBaseUrl}/api/stats`;
  constructor(private http: HttpClient) {}
  getDashboard(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/dashboard`);
  }
  getDashboardRecruteur(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/dashboard-recruteur`);
  }
  getDashboardEmploye(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/dashboard-employe`);
  }
}