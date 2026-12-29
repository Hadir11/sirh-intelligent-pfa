import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTabsModule } from '@angular/material/tabs';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatchingGlobalService } from '../../../core/services/matching-global.service';

@Component({
  selector: 'app-matching-global',
  standalone: true,
  imports: [CommonModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule,
    MatSnackBarModule, MatTabsModule, MatTooltipModule, MatCheckboxModule],
  templateUrl: './matching-global.component.html',
  styleUrl: './matching-global.component.scss'
})
export class MatchingGlobalComponent implements OnInit {

  loading = false;
  sending = false;
  parCandidat: any[] = [];
  parOffre: any[] = [];
  selectionnes: Set<string> = new Set();
  calcule = false;

  constructor(
    private matchingService: MatchingGlobalService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {}

  calculer(): void {
    this.loading = true;
    this.selectionnes.clear();
    this.matchingService.getMatchingGlobal().subscribe({
      next: data => {
        this.parCandidat = data.parCandidat || [];
        this.parOffre    = data.parOffre    || [];
        this.calcule = true;
        this.loading = false;
        if (this.parCandidat.length === 0) {
          this.snackBar.open(
            data.message || 'Aucun match trouvé — vérifiez que des candidats avec compétences et des offres ouvertes existent.',
            'Fermer', { duration: 5000 });
        }
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Microservice IA non disponible', 'Fermer', { duration: 4000 });
      }
    });
  }

  toggleSelection(candidatId: number, offreId: number): void {
    const key = `${candidatId}_${offreId}`;
    if (this.selectionnes.has(key)) this.selectionnes.delete(key);
    else this.selectionnes.add(key);
  }

  isSelected(candidatId: number, offreId: number): boolean {
    return this.selectionnes.has(`${candidatId}_${offreId}`);
  }

  envoyerPropositions(): void {
    if (this.selectionnes.size === 0) {
      this.snackBar.open('Sélectionnez au moins un match à proposer', 'Fermer', { duration: 3000 });
      return;
    }

    const propositions = [...this.selectionnes].map(key => {
      const [candidatId, offreId] = key.split('_').map(Number);
      const candidat = this.parCandidat.find(c => c.candidatId === candidatId);
      return { candidatId, offreId, score: candidat?.score ?? 0 };
    });

    this.sending = true;
    this.matchingService.envoyerPropositions(propositions).subscribe({
      next: msg => {
        this.snackBar.open(msg, 'Fermer', { duration: 4000 });
        this.selectionnes.clear();
        this.sending = false;
      },
      error: () => {
        this.sending = false;
        this.snackBar.open('Erreur envoi', 'Fermer', { duration: 4000 });
      }
    });
  }

  scoreColor(score: number): string {
    if (score >= 75) return '#27AE60';
    if (score >= 50) return '#F2790F';
    return '#C0392B';
  }

  getTopCandidats(classement: any[], n: number = 3): any[] {
    return classement.slice(0, n);
  }
}