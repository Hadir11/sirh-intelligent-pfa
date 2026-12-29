import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { CandidatureService } from '../../../core/services/candidature.service';
import { CandidatureDTO } from '../../../core/models/candidature.model';

@Component({
  selector: 'app-candidatures',
  standalone: true,
  imports: [CommonModule, RouterLink, MatIconModule, MatProgressSpinnerModule, MatSnackBarModule, MatTooltipModule],
  templateUrl: './candidatures.component.html',
  styleUrl: './candidatures.component.scss'
})
export class CandidaturesComponent implements OnInit {

  candidatures: CandidatureDTO[] = [];
  loading = true;
  filtreStatut: 'TOUS' | 'EN_ATTENTE' | 'VALIDEE' | 'REJETEE' = 'TOUS';

  constructor(
    private candidatureService: CandidatureService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.candidatureService.getAll().subscribe({
      next: data => {
        this.candidatures = data.sort((a, b) =>
          new Date(b.dateSoumission).getTime() - new Date(a.dateSoumission).getTime()
        );
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Erreur chargement candidatures', 'Fermer', { duration: 4000 });
      }
    });
  }

  get candidaturesAffichees(): CandidatureDTO[] {
    if (this.filtreStatut === 'TOUS') return this.candidatures;
    return this.candidatures.filter(c => c.statut === this.filtreStatut);
  }

  get groupesParOffre(): { offre: string; items: CandidatureDTO[] }[] {
    const groupes = new Map<string, CandidatureDTO[]>();
    for (const c of this.candidaturesAffichees) {
      const key = c.offreTitre || 'Sans offre';
      if (!groupes.has(key)) groupes.set(key, []);
      groupes.get(key)!.push(c);
    }
    return Array.from(groupes.entries()).map(([offre, items]) => ({ offre, items }));
  }

  statutLabel(statut: string): string {
    const labels: Record<string, string> = { EN_ATTENTE: 'En attente', VALIDEE: 'Validée', REJETEE: 'Rejetée' };
    return labels[statut] ?? statut;
  }
}