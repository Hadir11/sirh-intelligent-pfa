import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PosteDTO, PosteCreateDTO, PosteUpdateDTO } from '../models/poste.model';

import { environment } from '../../../environments/environment';
@Injectable({ providedIn: 'root' })
export class PosteService {

  private apiUrl = `${environment.apiBaseUrl}/api/postes`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<PosteDTO[]> {
    return this.http.get<PosteDTO[]>(this.apiUrl);
  }

  getById(id: number): Observable<PosteDTO> {
    return this.http.get<PosteDTO>(`${this.apiUrl}/${id}`);
  }

  rechercher(keyword: string): Observable<PosteDTO[]> {
    return this.http.get<PosteDTO[]>(`${this.apiUrl}/search`, { params: { keyword } });
  }

  creer(dto: PosteCreateDTO): Observable<PosteDTO> {
    return this.http.post<PosteDTO>(this.apiUrl, dto);
  }

  modifier(id: number, dto: PosteUpdateDTO): Observable<PosteDTO> {
    return this.http.put<PosteDTO>(`${this.apiUrl}/${id}`, dto);
  }

  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}