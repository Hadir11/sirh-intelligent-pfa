import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { FormationDTO, FormationCreateDTO, FormationUpdateDTO } from '../models/formation.model';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class FormationService {
  private apiUrl = `${environment.apiBaseUrl}/api/formations`;
  constructor(private http: HttpClient) {}

  getAll(): Observable<FormationDTO[]> { return this.http.get<FormationDTO[]>(this.apiUrl); }
  getById(id: number): Observable<FormationDTO> { return this.http.get<FormationDTO>(`${this.apiUrl}/${id}`); }
  rechercher(keyword: string): Observable<FormationDTO[]> { return this.http.get<FormationDTO[]>(`${this.apiUrl}/search`, { params: { keyword } }); }
  creer(dto: FormationCreateDTO): Observable<FormationDTO> { return this.http.post<FormationDTO>(this.apiUrl, dto); }
  modifier(id: number, dto: FormationUpdateDTO): Observable<FormationDTO> { return this.http.put<FormationDTO>(`${this.apiUrl}/${id}`, dto); }
  supprimer(id: number): Observable<void> { return this.http.delete<void>(`${this.apiUrl}/${id}`); }
}