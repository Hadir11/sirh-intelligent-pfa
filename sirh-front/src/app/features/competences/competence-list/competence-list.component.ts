import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatTooltipModule } from '@angular/material/tooltip';
import { debounceTime, distinctUntilChanged, Subject } from 'rxjs';
import { CompetenceService } from '../../../core/services/competence.service';
import { CompetenceDTO } from '../../../core/models/competence.model';
import { ConfirmDialogComponent } from '../../../shared/confirm-dialog/confirm-dialog.component';
import { AuthService } from '../../../core/services/auth.service';
@Component({
  selector: 'app-competence-list',
  standalone: true,
  imports: [
    CommonModule, RouterLink, FormsModule, MatIconModule, MatButtonModule,
    MatTableModule, MatProgressSpinnerModule, MatSnackBarModule, MatDialogModule, MatTooltipModule
  ],
  templateUrl: './competence-list.component.html',
  styleUrl: './competence-list.component.scss'
})
export class CompetenceListComponent implements OnInit {

  competences: CompetenceDTO[] = [];
  loading = true;
  searchTerm = '';
  columns = ['libelle', 'type', 'source', 'employes', 'postes', 'actions'];
  isAdmin = false;
  readonly typeLabels: Record<string, string> = {
    TECHNIQUE: 'Technique',
    FONCTIONNELLE: 'Fonctionnelle',
    LINGUISTIQUE: 'Linguistique'
  };

  readonly sourceLabels: Record<string, string> = {
    MANUELLE: 'Manuelle',
    CV: 'CV (IA)'
  };

  private searchSubject = new Subject<string>();

  constructor(
    private competenceService: CompetenceService,
    private snackBar: MatSnackBar,
    private dialog: MatDialog,
    private authService: AuthService
  ) {
    this.searchSubject.pipe(debounceTime(350), distinctUntilChanged())
      .subscribe(term => this.executerRecherche(term));
  }
  
  ngOnInit(): void {
    this.charger();
    this.isAdmin = this.authService.hasRole('ADMIN_RH');
  }

  charger(): void {
    this.loading = true;
    this.competenceService.getAll().subscribe({
      next: data => { this.competences = data; this.loading = false; },
      error: () => {
        this.loading = false;
        this.snackBar.open('Erreur lors du chargement des compétences', 'Fermer', { duration: 4000 });
      }
    });
  }

  onSearchChange(term: string): void {
    this.searchSubject.next(term);
  }

  private executerRecherche(term: string): void {
    const keyword = term.trim();
    if (!keyword) { this.charger(); return; }

    this.loading = true;
    this.competenceService.rechercher(keyword).subscribe({
      next: data => { this.competences = data; this.loading = false; },
      error: () => {
        this.loading = false;
        this.snackBar.open('Erreur lors de la recherche', 'Fermer', { duration: 4000 });
      }
    });
  }

  supprimer(competence: CompetenceDTO): void {
    if (competence.nombreEmployes > 0 || competence.nombrePostes > 0) {
      this.snackBar.open(
        `Impossible de supprimer : utilisée par ${competence.nombreEmployes} employé(s) et ${competence.nombrePostes} poste(s)`,
        'Fermer',
        { duration: 5000 }
      );
      return;
    }

    const ref = this.dialog.open(ConfirmDialogComponent, {
      data: {
        title: 'Supprimer cette compétence ?',
        message: `La compétence "${competence.libelle}" sera définitivement supprimée.`
      }
    });

    ref.afterClosed().subscribe(confirmed => {
      if (!confirmed) return;
      this.competenceService.supprimer(competence.id).subscribe({
        next: () => {
          this.snackBar.open('Compétence supprimée', 'Fermer', { duration: 3000 });
          this.charger();
        },
        error: () => this.snackBar.open('Erreur lors de la suppression', 'Fermer', { duration: 4000 })
      });
    });
  }
}