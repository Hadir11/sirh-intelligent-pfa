import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { GradeDTO, GradeCreateDTO, GradeUpdateDTO } from '../models/grade.model';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class GradeService {

  private apiUrl = `${environment.apiBaseUrl}/api/grades`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<GradeDTO[]> {
    return this.http.get<GradeDTO[]>(this.apiUrl);
  }

  getById(id: number): Observable<GradeDTO> {
    return this.http.get<GradeDTO>(`${this.apiUrl}/${id}`);
  }

  rechercher(keyword: string): Observable<GradeDTO[]> {
    return this.http.get<GradeDTO[]>(`${this.apiUrl}/search`, { params: { keyword } });
  }

  creer(dto: GradeCreateDTO): Observable<GradeDTO> {
    return this.http.post<GradeDTO>(this.apiUrl, dto);
  }

  modifier(id: number, dto: GradeUpdateDTO): Observable<GradeDTO> {
    return this.http.put<GradeDTO>(`${this.apiUrl}/${id}`, dto);
  }

  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}