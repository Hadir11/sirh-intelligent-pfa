import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { DepartementDTO, DepartementCreateDTO, DepartementUpdateDTO } from '../models/departement.model';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class DepartementService {

  private apiUrl = `${environment.apiBaseUrl}/api/departements`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<DepartementDTO[]> {
    return this.http.get<DepartementDTO[]>(this.apiUrl);
  }

  getById(id: number): Observable<DepartementDTO> {
    return this.http.get<DepartementDTO>(`${this.apiUrl}/${id}`);
  }

  rechercher(keyword: string): Observable<DepartementDTO[]> {
    return this.http.get<DepartementDTO[]>(`${this.apiUrl}/search`, { params: { keyword } });
  }

  creer(dto: DepartementCreateDTO): Observable<DepartementDTO> {
    return this.http.post<DepartementDTO>(this.apiUrl, dto);
  }

  modifier(id: number, dto: DepartementUpdateDTO): Observable<DepartementDTO> {
    return this.http.put<DepartementDTO>(`${this.apiUrl}/${id}`, dto);
  }

  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}