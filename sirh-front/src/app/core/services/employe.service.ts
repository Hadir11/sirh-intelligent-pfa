import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { EmployeDTO, EmployeCreateDTO, EmployeUpdateDTO } from '../models/employe.model';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class EmployeService {

  private apiUrl = `${environment.apiBaseUrl}/api/employes`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<EmployeDTO[]> {
    return this.http.get<EmployeDTO[]>(this.apiUrl);
  }

  getById(id: number): Observable<EmployeDTO> {
    return this.http.get<EmployeDTO>(`${this.apiUrl}/${id}`);
  }

  // À vérifier contre EmployeController.java
  getByDepartement(departementId: number): Observable<EmployeDTO[]> {
    return this.http.get<EmployeDTO[]>(`${this.apiUrl}/departement/${departementId}`);
  }

  // À vérifier contre EmployeController.java
  rechercher(keyword: string): Observable<EmployeDTO[]> {
    return this.http.get<EmployeDTO[]>(`${this.apiUrl}/search`, { params: { keyword } });
  }

  creer(dto: EmployeCreateDTO): Observable<EmployeDTO> {
    return this.http.post<EmployeDTO>(this.apiUrl, dto);
  }

  modifier(id: number, dto: EmployeUpdateDTO): Observable<EmployeDTO> {
    return this.http.put<EmployeDTO>(`${this.apiUrl}/${id}`, dto);
  }
  getToutesEquipes(): Observable<Record<string, EmployeDTO[]>> {
    return this.http.get<Record<string, EmployeDTO[]>>(`${this.apiUrl}/equipes`);
  }
  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
  getMonProfil(): Observable<EmployeDTO> {
    return this.http.get<EmployeDTO>(`${this.apiUrl}/moi`);
  }

  getMonEquipe(): Observable<EmployeDTO[]> {
    return this.http.get<EmployeDTO[]>(`${this.apiUrl}/mon-equipe`);
  }
}