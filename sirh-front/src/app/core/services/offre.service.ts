import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { OffreEmploiDTO, OffreEmploiCreateDTO, OffreEmploiUpdateDTO } from '../models/offre.model';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class OffreService {
  private apiUrl = `${environment.apiBaseUrl}/api/offres`;
  constructor(private http: HttpClient) {}

  getAll(): Observable<OffreEmploiDTO[]> { return this.http.get<OffreEmploiDTO[]>(this.apiUrl); }
  getById(id: number): Observable<OffreEmploiDTO> { return this.http.get<OffreEmploiDTO>(`${this.apiUrl}/${id}`); }
  rechercher(keyword: string): Observable<OffreEmploiDTO[]> { return this.http.get<OffreEmploiDTO[]>(`${this.apiUrl}/search`, { params: { keyword } }); }
  creer(dto: OffreEmploiCreateDTO): Observable<OffreEmploiDTO> { return this.http.post<OffreEmploiDTO>(this.apiUrl, dto); }
  modifier(id: number, dto: OffreEmploiUpdateDTO): Observable<OffreEmploiDTO> { return this.http.put<OffreEmploiDTO>(`${this.apiUrl}/${id}`, dto); }
  supprimer(id: number): Observable<void> { return this.http.delete<void>(`${this.apiUrl}/${id}`); }
}