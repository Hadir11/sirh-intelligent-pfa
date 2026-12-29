import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CandidatDTO, CandidatCreateDTO } from '../models/candidat.model';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class CandidatService {
  private apiUrl = `${environment.apiBaseUrl}/api/candidats`;
  constructor(private http: HttpClient) {}

  getMonProfil(): Observable<CandidatDTO> { return this.http.get<CandidatDTO>(`${this.apiUrl}/moi`); }
  getAll(): Observable<CandidatDTO[]> { return this.http.get<CandidatDTO[]>(this.apiUrl); }
  getById(id: number): Observable<CandidatDTO> { return this.http.get<CandidatDTO>(`${this.apiUrl}/${id}`); }
  rechercher(keyword: string): Observable<CandidatDTO[]> { return this.http.get<CandidatDTO[]>(`${this.apiUrl}/search`, { params: { keyword } }); }
  creer(dto: CandidatCreateDTO): Observable<CandidatDTO> { return this.http.post<CandidatDTO>(this.apiUrl, dto); }
  supprimer(id: number): Observable<void> { return this.http.delete<void>(`${this.apiUrl}/${id}`); }

  uploadCV(candidatId: number, file: File): Observable<CandidatDTO> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<CandidatDTO>(`${this.apiUrl}/${candidatId}/upload-cv`, formData);
  }
}