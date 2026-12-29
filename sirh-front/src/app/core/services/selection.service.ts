import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ClassementDTO } from '../models/selection.model';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class SelectionService {
  private apiUrl = `${environment.apiBaseUrl}/api/selection`;
  constructor(private http: HttpClient) {}

  peutSelectionner(offreId: number): Observable<boolean> {
    return this.http.get<boolean>(`${this.apiUrl}/offre/${offreId}/peut-selectionner`);
  }

  getClassement(offreId: number): Observable<ClassementDTO[]> {
    return this.http.get<ClassementDTO[]>(`${this.apiUrl}/offre/${offreId}/classement`);
  }

  lancerSelection(offreId: number): Observable<string> {
    return this.http.post(`${this.apiUrl}/offre/${offreId}/lancer`, {}, { responseType: 'text' });
  }
}