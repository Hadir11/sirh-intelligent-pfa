import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { EquipeDTO, EquipeCreateDTO, EquipeUpdateDTO } from '../models/equipe.model';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class EquipeService {
  private apiUrl = `${environment.apiBaseUrl}/api/equipes`;
  constructor(private http: HttpClient) {}

  getAll(): Observable<EquipeDTO[]> { return this.http.get<EquipeDTO[]>(this.apiUrl); }
  getById(id: number): Observable<EquipeDTO> { return this.http.get<EquipeDTO>(`${this.apiUrl}/${id}`); }
  getByDepartement(deptId: number): Observable<EquipeDTO[]> { return this.http.get<EquipeDTO[]>(`${this.apiUrl}/departement/${deptId}`); }
  creer(dto: EquipeCreateDTO): Observable<EquipeDTO> { return this.http.post<EquipeDTO>(this.apiUrl, dto); }
  modifier(id: number, dto: EquipeUpdateDTO): Observable<EquipeDTO> { return this.http.put<EquipeDTO>(`${this.apiUrl}/${id}`, dto); }
  supprimer(id: number): Observable<void> { return this.http.delete<void>(`${this.apiUrl}/${id}`); }
  affecter(equipeId: number, employeId: number): Observable<void> { return this.http.put<void>(`${this.apiUrl}/${equipeId}/affecter/${employeId}`, {}); }
  retirer(employeId: number): Observable<void> { return this.http.put<void>(`${this.apiUrl}/retirer/${employeId}`, {}); }
}