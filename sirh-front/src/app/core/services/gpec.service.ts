import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class GpecService {
  private apiUrl = `${environment.apiBaseUrl}/api/gpec`;
  constructor(private http: HttpClient) {}

  getCompetencesManquantes(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/competences-manquantes`);
  }

  getTalentsCaches(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/talents-caches`);
  }

  getMatchingInterne(posteId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/matching-interne/${posteId}`);
  }
  proposerMobilite(employeId: number, posteSuggereId: number, score: number): Observable<string> {
    return this.http.post(`${environment.apiBaseUrl}/api/mobilite/proposer`,
      { employeId, posteSuggereId, score }, { responseType: 'text' });
  }
  notifierFormation(employeId: number, posteIntitule: string, competencesManquantes: string[]): Observable<string> {
    return this.http.post(`${environment.apiBaseUrl}/api/gpec/notifier-formation`,
      { employeId, posteIntitule, competencesManquantes }, { responseType: 'text' });
  }

  getPropositionsMobilite(): Observable<any[]> {
    return this.http.get<any[]>(`${environment.apiBaseUrl}/api/mobilite`);
  }
}