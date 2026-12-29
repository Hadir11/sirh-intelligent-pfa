import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { OffreEmploiDTO } from '../models/offre.model';
import { PostulerResponseDTO } from '../models/public.model';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class PublicService {

  private apiUrl = `${environment.apiBaseUrl}/api/public`;
  constructor(private http: HttpClient) {}

  getOffresOuvertes(): Observable<OffreEmploiDTO[]> {
    return this.http.get<OffreEmploiDTO[]>(`${this.apiUrl}/offres`);
  }

  getOffreById(id: number): Observable<OffreEmploiDTO> {
    return this.http.get<OffreEmploiDTO>(`${this.apiUrl}/offres/${id}`);
  }

  postuler(data: FormData): Observable<PostulerResponseDTO> {
    return this.http.post<PostulerResponseDTO>(`${this.apiUrl}/postuler`, data);
  }
}