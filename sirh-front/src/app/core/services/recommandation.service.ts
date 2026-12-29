import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class RecommandationService {
  private apiUrl = `${environment.apiBaseUrl}/api/recommandations`;
  constructor(private http: HttpClient) {}

  getMesRecommandations(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/mes-recommandations`);
  }
}