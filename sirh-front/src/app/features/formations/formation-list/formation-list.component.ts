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
import { debounceTime, distinctUntilChanged, Subject } from 'rxjs';
import { FormationService } from '../../../core/services/formation.service';
import { FormationDTO } from '../../../core/models/formation.model';
import { ConfirmDialogComponent } from '../../../shared/confirm-dialog/confirm-dialog.component';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-formation-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule, MatIconModule, MatButtonModule,
    MatTableModule, MatProgressSpinnerModule, MatSnackBarModule, MatDialogModule],
  templateUrl: './formation-list.component.html',
  styleUrl: './formation-list.component.scss'
})
export class FormationListComponent implements OnInit {

  formations: FormationDTO[] = [];
  loading = true;
  searchTerm = '';
  isAdmin = false;
  columns = ['titre', 'duree', 'lieu', 'niveau', 'competences', 'actions'];
  private searchSubject = new Subject<string>();

  constructor(
    private formationService: FormationService,
    private authService: AuthService,
    private snackBar: MatSnackBar,
    private dialog: MatDialog
  ) {
    this.searchSubject.pipe(debounceTime(350), distinctUntilChanged())
      .subscribe(term => this.executerRecherche(term));
  }

  ngOnInit(): void {
    this.isAdmin = this.authService.hasRole('ADMIN_RH');
    this.charger();
  }

  charger(): void {
    this.loading = true;
    this.formationService.getAll().subscribe({
      next: data => { this.formations = data; this.loading = false; },
      error: () => { this.loading = false; this.snackBar.open('Erreur chargement formations', 'Fermer', { duration: 4000 }); }
    });
  }

  onSearchChange(term: string): void { this.searchSubject.next(term); }

  private executerRecherche(term: string): void {
    const keyword = term.trim();
    if (!keyword) { this.charger(); return; }
    this.loading = true;
    this.formationService.rechercher(keyword).subscribe({
      next: data => { this.formations = data; this.loading = false; },
      error: () => { this.loading = false; }
    });
  }

  supprimer(formation: FormationDTO): void {
    this.dialog.open(ConfirmDialogComponent, {
      data: { title: 'Supprimer cette formation ?', message: `"${formation.titre}" sera définitivement supprimée.` }
    }).afterClosed().subscribe(ok => {
      if (!ok) return;
      this.formationService.supprimer(formation.id).subscribe({
        next: () => { this.snackBar.open('Formation supprimée', 'Fermer', { duration: 3000 }); this.charger(); },
        error: () => this.snackBar.open('Erreur suppression', 'Fermer', { duration: 4000 })
      });
    });
  }
}