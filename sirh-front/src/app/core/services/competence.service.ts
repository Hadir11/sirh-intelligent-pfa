import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CompetenceDTO, CompetenceCreateDTO, CompetenceUpdateDTO } from '../models/competence.model';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class CompetenceService {

  private apiUrl = `${environment.apiBaseUrl}/api/competences`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<CompetenceDTO[]> {
    return this.http.get<CompetenceDTO[]>(this.apiUrl);
  }

  getById(id: number): Observable<CompetenceDTO> {
    return this.http.get<CompetenceDTO>(`${this.apiUrl}/${id}`);
  }

  rechercher(keyword: string): Observable<CompetenceDTO[]> {
    return this.http.get<CompetenceDTO[]>(`${this.apiUrl}/search`, { params: { keyword } });
  }

  creer(dto: CompetenceCreateDTO): Observable<CompetenceDTO> {
    return this.http.post<CompetenceDTO>(this.apiUrl, dto);
  }

  modifier(id: number, dto: CompetenceUpdateDTO): Observable<CompetenceDTO> {
    return this.http.put<CompetenceDTO>(`${this.apiUrl}/${id}`, dto);
  }

  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}