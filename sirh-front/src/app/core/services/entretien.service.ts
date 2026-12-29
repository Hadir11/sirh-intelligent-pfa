import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { EntretienDTO, EntretienCreateDTO, EntretienUpdateDTO } from '../models/entretien.model';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class EntretienService {
  private apiUrl = `${environment.apiBaseUrl}/api/entretiens`;
  constructor(private http: HttpClient) {}

  getAll(): Observable<EntretienDTO[]> { return this.http.get<EntretienDTO[]>(this.apiUrl); }
  getByCandidature(candidatureId: number): Observable<EntretienDTO[]> { return this.http.get<EntretienDTO[]>(`${this.apiUrl}/candidature/${candidatureId}`); }
  planifier(dto: EntretienCreateDTO): Observable<EntretienDTO> { return this.http.post<EntretienDTO>(this.apiUrl, dto); }
  modifier(id: number, dto: EntretienUpdateDTO): Observable<EntretienDTO> { return this.http.put<EntretienDTO>(`${this.apiUrl}/${id}`, dto); }
  supprimer(id: number): Observable<void> { return this.http.delete<void>(`${this.apiUrl}/${id}`); }
}