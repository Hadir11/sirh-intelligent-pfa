import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
export interface ChatbotResponse {
  type: string;
  reponse: string;
  sources?: string[];
  confidence?: number;
}

@Injectable({ providedIn: 'root' })
export class ChatbotService {
  private apiUrl = `${environment.apiBaseUrl}/api/chatbot`;
  constructor(private http: HttpClient) {}

  demander(question: string): Observable<ChatbotResponse> {
    return this.http.post<ChatbotResponse>(`${this.apiUrl}/demander`, { question });
  }
}