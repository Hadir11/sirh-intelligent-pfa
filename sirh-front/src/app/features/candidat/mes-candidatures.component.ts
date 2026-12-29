import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CandidatService } from '../../core/services/candidat.service';
import { CandidatureService } from '../../core/services/candidature.service';
import { PublicService } from '../../core/services/public.service';
import { CandidatureDTO } from '../../core/models/candidature.model';

@Component({
  selector: 'app-mes-candidatures',
  standalone: true,
  imports: [CommonModule, RouterLink, MatIconModule, MatButtonModule, MatProgressSpinnerModule],
  templateUrl: './mes-candidatures.component.html',
  styleUrl: './mes-candidatures.component.scss'
})
export class MesCandidaturesComponent implements OnInit {

  candidatures: CandidatureDTO[] = [];
  offresOuvertesIds = new Set<number>();
  loading = true;
  erreur = '';

  constructor(
    private candidatService: CandidatService,
    private candidatureService: CandidatureService,
    private publicService: PublicService
  ) {}

  ngOnInit(): void {
    this.publicService.getOffresOuvertes().subscribe({
      next: offres => {
        this.offresOuvertesIds = new Set(offres.map(o => o.id));
      }
    });

    this.candidatService.getMonProfil().subscribe({
      next: profil => {
        this.candidatureService.getByCandidat(profil.id).subscribe({
          next: list => {
            this.candidatures = list.sort((a, b) =>
              (b.dateSoumission || '').localeCompare(a.dateSoumission || ''));
            this.loading = false;
          },
          error: () => {
            this.erreur = 'Impossible de charger vos candidatures.';
            this.loading = false;
          }
        });
      },
      error: () => {
        this.erreur = 'Profil candidat introuvable pour ce compte.';
        this.loading = false;
      }
    });
  }

  get nbEnAttente(): number {
    return this.candidatures.filter(c => c.statut === 'EN_ATTENTE').length;
  }

  get nbValidees(): number {
    return this.candidatures.filter(c => c.statut === 'VALIDEE').length;
  }

  get nbRejetees(): number {
    return this.candidatures.filter(c => c.statut === 'REJETEE').length;
  }

  getStatutLabel(statut: string): string {
    const labels: Record<string, string> = {
      EN_ATTENTE: 'En attente',
      VALIDEE: 'Validée',
      REJETEE: 'Rejetée'
    };
    return labels[statut] ?? statut;
  }

  getStatutColor(statut: string): string {
    if (statut === 'VALIDEE') return '#27AE60';
    if (statut === 'REJETEE') return '#C0392B';
    return '#D97706';
  }

  getScoreColor(score: number | null): string {
    if (score == null) return '#9CA3AF';
    if (score >= 75) return '#27AE60';
    if (score >= 50) return '#F2790F';
    return '#C0392B';
  }
}
