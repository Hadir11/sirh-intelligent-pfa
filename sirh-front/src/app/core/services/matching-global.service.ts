import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class MatchingGlobalService {
  private apiUrl = `${environment.apiBaseUrl}/api/matching`;
  constructor(private http: HttpClient) {}

  getMatchingGlobal(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/global`);
  }

  envoyerPropositions(propositions: any[]): Observable<string> {
    return this.http.post(`${this.apiUrl}/envoyer-propositions`, propositions, { responseType: 'text' });
  }
}