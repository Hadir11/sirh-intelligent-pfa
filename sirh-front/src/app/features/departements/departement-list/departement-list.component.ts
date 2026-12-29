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
import { DepartementService } from '../../../core/services/departement.service';
import { DepartementDTO } from '../../../core/models/departement.model';
import { ConfirmDialogComponent } from '../../../shared/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'app-departement-list',
  standalone: true,
  imports: [
    CommonModule, RouterLink, FormsModule, MatIconModule, MatButtonModule,
    MatTableModule, MatProgressSpinnerModule, MatSnackBarModule, MatDialogModule, MatTooltipModule
  ],
  templateUrl: './departement-list.component.html',
  styleUrl: './departement-list.component.scss'
})
export class DepartementListComponent implements OnInit {

  departements: DepartementDTO[] = [];
  loading = true;
  searchTerm = '';
  columns = ['nom', 'service', 'nombreEmployes', 'actions'];

  private searchSubject = new Subject<string>();

  constructor(
    private departementService: DepartementService,
    private snackBar: MatSnackBar,
    private dialog: MatDialog
  ) {
    this.searchSubject.pipe(debounceTime(350), distinctUntilChanged())
      .subscribe(term => this.executerRecherche(term));
  }

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.loading = true;
    this.departementService.getAll().subscribe({
      next: data => { this.departements = data; this.loading = false; },
      error: () => {
        this.loading = false;
        this.snackBar.open('Erreur lors du chargement des départements', 'Fermer', { duration: 4000 });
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
    this.departementService.rechercher(keyword).subscribe({
      next: data => { this.departements = data; this.loading = false; },
      error: () => {
        this.loading = false;
        this.snackBar.open('Erreur lors de la recherche', 'Fermer', { duration: 4000 });
      }
    });
  }

  supprimer(departement: DepartementDTO): void {
    if (departement.nombreEmployes > 0) {
      this.snackBar.open(
        `Impossible de supprimer : ${departement.nombreEmployes} employé(s) y sont rattaché(s)`,
        'Fermer',
        { duration: 5000 }
      );
      return;
    }

    const ref = this.dialog.open(ConfirmDialogComponent, {
      data: {
        title: 'Supprimer ce département ?',
        message: `Le département "${departement.nom}" sera définitivement supprimé.`
      }
    });

    ref.afterClosed().subscribe(confirmed => {
      if (!confirmed) return;
      this.departementService.supprimer(departement.id).subscribe({
        next: () => {
          this.snackBar.open('Département supprimé', 'Fermer', { duration: 3000 });
          this.charger();
        },
        error: () => this.snackBar.open('Erreur lors de la suppression', 'Fermer', { duration: 4000 })
      });
    });
  }
}