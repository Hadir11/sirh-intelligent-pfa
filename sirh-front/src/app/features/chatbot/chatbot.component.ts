import { Component, ElementRef, OnInit, ViewChild, AfterViewChecked } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ChatbotService } from '../../core/services/chatbot.service';
import { AuthService } from '../../core/services/auth.service';

interface Message {
  role: 'user' | 'bot';
  texte: string;
  timestamp: Date;
  sources?: string[];
}

@Component({
  selector: 'app-chatbot',
  standalone: true,
  imports: [CommonModule, FormsModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule],
  templateUrl: './chatbot.component.html',
  styleUrl: './chatbot.component.scss'
})
export class ChatbotComponent implements OnInit, AfterViewChecked {

  @ViewChild('messagesContainer') messagesContainer!: ElementRef;

  messages: Message[] = [];
  questionCourante = '';
  loading = false;

  private static readonly SUGGESTIONS_EMPLOYE = [
    'Quel est mon poste actuel ?',
    'Quel est mon âge ?',
    'Donner tous mes informations personnelles',
    'Quelles compétences me manquent ?',
    'Comment demander un congé ?'
  ];

  private static readonly SUGGESTIONS_CANDIDAT = [
    'Donner tous mes informations personnelles',
    'Quelles sont mes compétences ?',
    'Quel est mon poste actuel ?',
    'Comment demander un congé ?',
    'Quelles formations sont disponibles ?'
  ];

  private static readonly ACCUEIL_EMPLOYE =
    "Bonjour ! Je suis votre assistant RH. Posez-moi une question sur votre poste, votre âge, vos informations personnelles, vos compétences ou les procédures RH.";

  private static readonly ACCUEIL_CANDIDAT =
    "Bonjour ! Je suis votre assistant RH. Vous pouvez me poser des questions sur votre dossier candidat (informations personnelles, compétences, candidatures) ou sur la vie chez ArabSoft (congés, télétravail, formations...).";

  suggestions = [...ChatbotComponent.SUGGESTIONS_EMPLOYE];

  constructor(
    private chatbotService: ChatbotService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    const estCandidat = this.authService.hasRole('CANDIDAT');
    if (estCandidat) {
      this.suggestions = [...ChatbotComponent.SUGGESTIONS_CANDIDAT];
    }
    this.messages.push({
      role: 'bot',
      texte: estCandidat ? ChatbotComponent.ACCUEIL_CANDIDAT : ChatbotComponent.ACCUEIL_EMPLOYE,
      timestamp: new Date()
    });
  }

  ngAfterViewChecked(): void {
    this.scrollToBottom();
  }

  envoyer(question?: string): void {
    const texte = (question ?? this.questionCourante).trim();
    if (!texte || this.loading) return;

    this.messages.push({ role: 'user', texte, timestamp: new Date() });
    this.questionCourante = '';
    this.loading = true;

    this.chatbotService.demander(texte).subscribe({
      next: res => {
        this.messages.push({ role: 'bot', texte: (res.reponse || '').replace(/\*\*/g, ''), timestamp: new Date(), sources: res.sources || [] });
        this.loading = false;
      },
      error: () => {
        this.messages.push({
          role: 'bot',
          texte: "Une erreur est survenue. Réessayez ou contactez le service RH.",
          timestamp: new Date()
        });
        this.loading = false;
      }
    });
  }

  private scrollToBottom(): void {
    const container = this.messagesContainer?.nativeElement;
    if (container) {
      container.scrollTop = container.scrollHeight;
    }
  }
}