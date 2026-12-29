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
import { EmployeService } from '../../../core/services/employe.service';
import { EmployeDTO } from '../../../core/models/employe.model';
import { ConfirmDialogComponent } from '../../../shared/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'app-employe-list',
  standalone: true,
  imports: [
    CommonModule, RouterLink, FormsModule, MatIconModule, MatButtonModule,
    MatTableModule, MatProgressSpinnerModule, MatSnackBarModule, MatDialogModule
  ],
  templateUrl: './employe-list.component.html',
  styleUrl: './employe-list.component.scss'
})
export class EmployeListComponent implements OnInit {

  employes: EmployeDTO[] = [];
  loading = true;
  searchTerm = '';
  columns = ['matricule', 'nom', 'email', 'departement', 'poste', 'grade', 'echelon', 'actions'];

  private searchSubject = new Subject<string>();

  constructor(
    private employeService: EmployeService,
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
    this.employeService.getAll().subscribe({
      next: data => { this.employes = data; this.loading = false; },
      error: () => {
        this.loading = false;
        this.snackBar.open('Erreur lors du chargement des employés', 'Fermer', { duration: 4000 });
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
    this.employeService.rechercher(keyword).subscribe({
      next: data => { this.employes = data; this.loading = false; },
      error: () => {
        this.loading = false;
        this.snackBar.open('Erreur lors de la recherche', 'Fermer', { duration: 4000 });
      }
    });
  }

  supprimer(employe: EmployeDTO): void {
    const ref = this.dialog.open(ConfirmDialogComponent, {
      data: {
        title: 'Supprimer cet employé ?',
        message: `${employe.prenom} ${employe.nom} (${employe.matricule}) sera définitivement supprimé.`
      }
    });

    ref.afterClosed().subscribe(confirmed => {
      if (!confirmed) return;
      this.employeService.supprimer(employe.id).subscribe({
        next: () => {
          this.snackBar.open('Employé supprimé', 'Fermer', { duration: 3000 });
          this.charger();
        },
        error: () => this.snackBar.open('Erreur lors de la suppression', 'Fermer', { duration: 4000 })
      });
    });
  }
}