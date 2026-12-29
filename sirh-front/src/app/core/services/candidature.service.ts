import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CandidatureDTO, CandidatureCreateDTO } from '../models/candidature.model';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class CandidatureService {
  private apiUrl = `${environment.apiBaseUrl}/api/candidatures`;
  constructor(private http: HttpClient) {}

  getAll(): Observable<CandidatureDTO[]> { return this.http.get<CandidatureDTO[]>(this.apiUrl); }
  getById(id: number): Observable<CandidatureDTO> { return this.http.get<CandidatureDTO>(`${this.apiUrl}/${id}`); }
  getByOffre(offreId: number): Observable<CandidatureDTO[]> { return this.http.get<CandidatureDTO[]>(`${this.apiUrl}/offre/${offreId}`); }
  getByCandidat(candidatId: number): Observable<CandidatureDTO[]> { return this.http.get<CandidatureDTO[]>(`${this.apiUrl}/candidat/${candidatId}`); }
  soumettre(dto: CandidatureCreateDTO): Observable<CandidatureDTO> { return this.http.post<CandidatureDTO>(this.apiUrl, dto); }
  valider(id: number): Observable<CandidatureDTO> { return this.http.put<CandidatureDTO>(`${this.apiUrl}/${id}/valider`, {}); }
  rejeter(id: number): Observable<CandidatureDTO> { return this.http.put<CandidatureDTO>(`${this.apiUrl}/${id}/rejeter`, {}); }
  transformer(id: number): Observable<string> { return this.http.post(`${this.apiUrl}/${id}/transformer`, {}, { responseType: 'text' }); }
  
}