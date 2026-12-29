import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatTooltipModule } from '@angular/material/tooltip';
import { forkJoin } from 'rxjs';
import { CandidatDetailDialogComponent } from '../../../../shared/candidat-detail-dialog/candidat-detail-dialog.component';

import { OffreService } from '../../../../core/services/offre.service';
import { CandidatureService } from '../../../../core/services/candidature.service';
import { EntretienService } from '../../../../core/services/entretien.service';
import { SelectionService } from '../../../../core/services/selection.service';

import { OffreEmploiDTO } from '../../../../core/models/offre.model';
import { CandidatureDTO } from '../../../../core/models/candidature.model';
import { ClassementDTO } from '../../../../core/models/selection.model';

import { EntretienDialogComponent } from '../../../../shared/entretien-dialog/entretien-dialog.component';
import { ConfirmDialogComponent } from '../../../../shared/confirm-dialog/confirm-dialog.component';

import { environment } from '../../../../../environments/environment';
@Component({
  selector: 'app-offre-detail',
  standalone: true,
  imports: [
  CommonModule, RouterLink, MatIconModule, MatButtonModule, MatTableModule,
  MatProgressSpinnerModule, MatSnackBarModule, MatDialogModule, MatTooltipModule
],
  templateUrl: './offre-detail.component.html',
  styleUrl: './offre-detail.component.scss'
})
export class OffreDetailComponent implements OnInit {

  offre: OffreEmploiDTO | null = null;
  candidatures: CandidatureDTO[] = [];
  loading = true;

  columns = ['candidat', 'cv', 'statut', 'score', 'surqualifie', 'entretiens', 'actions'];

  // === Sélection IA ===
  classement: ClassementDTO[] = [];
  peutSelectionner = false;
  classementVisible = false;
  selectionLancee = false;
  loadingClassement = false;

  constructor(
    private route: ActivatedRoute,
    private offreService: OffreService,
    private candidatureService: CandidatureService,
    private entretienService: EntretienService,
    private selectionService: SelectionService,
    private snackBar: MatSnackBar,
    private dialog: MatDialog
  ) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loading = true;

    forkJoin({
      offre: this.offreService.getById(id),
      candidatures: this.candidatureService.getByOffre(id)
    }).subscribe({
      next: ({ offre, candidatures }) => {
        this.offre = offre;
        this.candidatures = candidatures;
        this.loading = false;

        // Vérifie si tous les entretiens sont terminés
        this.selectionService.peutSelectionner(id).subscribe({
          next: peut => this.peutSelectionner = peut,
          error: () => this.peutSelectionner = false
        });
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Erreur chargement', 'Fermer', {
          duration: 4000
        });
      }
    });
  }
  nettoyerCommentaire(commentaire: string | null | undefined): string {
  if (!commentaire) return '';
  return commentaire.replace('[MATCHING_IA]', '').trim();
}
ouvrirCV(c: CandidatureDTO): void {
    const url = `${environment.apiBaseUrl}/api/public/cv/candidat/${c.candidatId}/offre/${c.offreId}`;
    window.open(url, '_blank');
  }
  ouvrirDetail(c: CandidatureDTO): void {
    this.dialog.open(CandidatDetailDialogComponent, {
      data: {
        nom: c.candidatNomComplet,
        email: c.candidatEmail,
        situationFamiliale: c.candidatSituationFamiliale,
        anneesExperience: c.candidatAnneesExperience,
        score: c.scoreMatchingNLP,
        surqualifie: c.surqualifie,
        commentaireIA: c.commentaireIA,
        competences: [], // optionnel : à enrichir si besoin
        cvUrl: c.candidatCvDisponible ? this.getCvUrl(c) : null,
        photoUrl: c.candidatPhotoDisponible
          ? `${environment.apiBaseUrl}/api/public/photo/candidat/${c.candidatId}`
          : null
      }
    });
  }
  valider(c: CandidatureDTO): void {
    this.candidatureService.valider(c.id).subscribe({
      next: updated => {
        const idx = this.candidatures.findIndex(x => x.id === c.id);
        if (idx !== -1) {
          this.candidatures[idx] = updated;
        }
        this.candidatures = [...this.candidatures];
        this.snackBar.open('Candidature validée', 'Fermer', {
          duration: 3000
        });
      },
      error: () => {
        this.snackBar.open('Erreur validation', 'Fermer', {
          duration: 4000
        });
      }
    });
  }
getCvUrl(c: CandidatureDTO): string {
    return `${environment.apiBaseUrl}/api/public/cv/candidat/${c.candidatId}/offre/${c.offreId}`;
  }

  rejeter(c: CandidatureDTO): void {
    this.candidatureService.rejeter(c.id).subscribe({
      next: updated => {
        const idx = this.candidatures.findIndex(x => x.id === c.id);
        if (idx !== -1) {
          this.candidatures[idx] = updated;
        }
        this.candidatures = [...this.candidatures];
        this.snackBar.open('Candidature rejetée', 'Fermer', {
          duration: 3000
        });
      },
      error: () => {
        this.snackBar.open('Erreur rejet', 'Fermer', {
          duration: 4000
        });
      }
    });
  }

  planifierEntretien(c: CandidatureDTO): void {
    this.dialog.open(EntretienDialogComponent, {
      data: {
        candidatureId: c.id
      }
    }).afterClosed().subscribe(dto => {
      if (!dto) {
        return;
      }

      this.entretienService.planifier(dto).subscribe({
        next: () => {
          const idx = this.candidatures.findIndex(x => x.id === c.id);

          if (idx !== -1) {
            this.candidatures[idx] = {
              ...c,
              nombreEntretiens: c.nombreEntretiens + 1
            };
          }

          this.candidatures = [...this.candidatures];

          this.snackBar.open('Entretien planifié', 'Fermer', {
            duration: 3000
          });
        },
        error: () => {
          this.snackBar.open('Erreur planification', 'Fermer', {
            duration: 4000
          });
        }
      });
    });
  }

  transformer(c: CandidatureDTO): void {
    this.dialog.open(ConfirmDialogComponent, {
      data: {
        title: 'Transformer en employé ?',
        message: `${c.candidatNomComplet} deviendra un employé dans le système.`
      }
    }).afterClosed().subscribe(ok => {
      if (!ok) {
        return;
      }

      this.candidatureService.transformer(c.id).subscribe({
        next: msg => {
          this.snackBar.open(msg, 'Fermer', {
            duration: 5000
          });
        },
        error: err => {
          this.snackBar.open(
            err.error?.message ?? 'Erreur transformation',
            'Fermer',
            { duration: 5000 }
          );
        }
      });
    });
  }

  voirClassement(): void {
    if (!this.offre) {
      return;
    }

    this.loadingClassement = true;

    this.selectionService.getClassement(this.offre.id).subscribe({
      next: data => {
        this.classement = data;
        this.classementVisible = true;
        this.selectionLancee = data.some(d => d.selectionne);
        this.loadingClassement = false;
      },
      error: err => {
        this.loadingClassement = false;
        this.snackBar.open(
          err.error?.message ?? 'Erreur calcul classement',
          'Fermer',
          { duration: 5000 }
        );
      }
    });
  }

  lancerSelection(): void {
    if (!this.offre) {
      return;
    }

    this.dialog.open(ConfirmDialogComponent, {
      data: {
        title: 'Lancer la sélection ?',
        message: 'Les emails de confirmation seront envoyés aux candidats sélectionnés. Cette action est irréversible.'
      }
    }).afterClosed().subscribe(ok => {
      if (!ok) {
        return;
      }

      this.selectionService.lancerSelection(this.offre!.id).subscribe({
        next: msg => {
          this.snackBar.open(msg, 'Fermer', {
            duration: 6000
          });
          this.voirClassement();
        },
        error: err => {
          this.snackBar.open(
            err.error?.message ?? 'Erreur',
            'Fermer',
            { duration: 5000 }
          );
        }
      });
    });
  }
  verifierClassement(): void {
    if (!this.offre) return;
    this.selectionService.peutSelectionner(this.offre.id).subscribe({
      next: peut => {
        this.peutSelectionner = peut;
        if (peut) {
          this.snackBar.open('Tous les entretiens sont terminés — vous pouvez calculer le classement.', 'OK', { duration: 4000 });
        } else {
          this.snackBar.open('Des entretiens sont encore en cours ou non notés.', 'Fermer', { duration: 4000 });
        }
      }
    });
  }
get nbSelectionnes(): number {
  return this.classement.filter(
    c => c.selectionne && c.reponse === 'EN_ATTENTE'
  ).length;
}

get nbRejetes(): number {
  return this.classement.filter(
    c => c.reponse === 'REFUSE' && !c.selectionne
  ).length;
}


}