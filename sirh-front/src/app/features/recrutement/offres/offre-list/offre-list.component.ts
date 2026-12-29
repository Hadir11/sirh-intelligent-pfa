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
import { OffreService } from '../../../../core/services/offre.service';
import { OffreEmploiDTO } from '../../../../core/models/offre.model';
import { ConfirmDialogComponent } from '../../../../shared/confirm-dialog/confirm-dialog.component';
import { AuthService } from '../../../../core/services/auth.service';

@Component({
  selector: 'app-offre-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule, MatIconModule, MatButtonModule,
    MatTableModule, MatProgressSpinnerModule, MatSnackBarModule, MatDialogModule, MatTooltipModule],
  templateUrl: './offre-list.component.html',
  styleUrl: './offre-list.component.scss'
})
export class OffreListComponent implements OnInit {
  offres: OffreEmploiDTO[] = [];
  loading = true;
  searchTerm = '';
  isRecruteurOrAdmin = false;
  columns = ['titre', 'poste', 'statut', 'datePublication', 'candidatures', 'actions'];
  private searchSubject = new Subject<string>();

  constructor(
    private offreService: OffreService,
    private snackBar: MatSnackBar,
    private dialog: MatDialog,
    private authService: AuthService
  ) {
    this.searchSubject.pipe(debounceTime(350), distinctUntilChanged())
      .subscribe(term => this.executerRecherche(term));
  }

  ngOnInit(): void {
    this.isRecruteurOrAdmin = this.authService.hasRole('ADMIN_RH', 'RECRUTEUR');
    this.charger();
  }

  charger(): void {
    this.loading = true;
    this.offreService.getAll().subscribe({
      next: data => { this.offres = data; this.loading = false; },
      error: () => { this.loading = false; this.snackBar.open('Erreur chargement offres', 'Fermer', { duration: 4000 }); }
    });
  }

  onSearchChange(term: string): void { this.searchSubject.next(term); }

  private executerRecherche(term: string): void {
    const keyword = term.trim();
    if (!keyword) { this.charger(); return; }
    this.loading = true;
    this.offreService.rechercher(keyword).subscribe({
      next: data => { this.offres = data; this.loading = false; },
      error: () => { this.loading = false; }
    });
  }

  supprimer(offre: OffreEmploiDTO): void {
    if (offre.nombreCandidatures > 0) {
      this.snackBar.open(`Impossible : ${offre.nombreCandidatures} candidature(s) liée(s)`, 'Fermer', { duration: 5000 });
      return;
    }
    this.dialog.open(ConfirmDialogComponent, {
      data: { title: 'Supprimer cette offre ?', message: `"${offre.titre}" sera définitivement supprimée.` }
    }).afterClosed().subscribe(ok => {
      if (!ok) return;
      this.offreService.supprimer(offre.id).subscribe({
        next: () => { this.snackBar.open('Offre supprimée', 'Fermer', { duration: 3000 }); this.charger(); },
        error: () => this.snackBar.open('Erreur suppression', 'Fermer', { duration: 4000 })
      });
    });
  }
}