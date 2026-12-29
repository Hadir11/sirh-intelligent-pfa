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
import { GradeService } from '../../../core/services/grade.service';
import { GradeDTO } from '../../../core/models/grade.model';
import { ConfirmDialogComponent } from '../../../shared/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'app-grade-list',
  standalone: true,
  imports: [
    CommonModule, RouterLink, FormsModule, MatIconModule, MatButtonModule,
    MatTableModule, MatProgressSpinnerModule, MatSnackBarModule, MatDialogModule, MatTooltipModule
  ],
  templateUrl: './grade-list.component.html',
  styleUrl: './grade-list.component.scss'
})
export class GradeListComponent implements OnInit {

  grades: GradeDTO[] = [];
  loading = true;
  searchTerm = '';
  columns = ['libelle', 'echelon', 'indice', 'salaireBase', 'nombreEmployes', 'actions'];

  private searchSubject = new Subject<string>();

  constructor(
    private gradeService: GradeService,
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
    this.gradeService.getAll().subscribe({
      next: data => { this.grades = data; this.loading = false; },
      error: () => {
        this.loading = false;
        this.snackBar.open('Erreur lors du chargement des grades', 'Fermer', { duration: 4000 });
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
    this.gradeService.rechercher(keyword).subscribe({
      next: data => { this.grades = data; this.loading = false; },
      error: () => {
        this.loading = false;
        this.snackBar.open('Erreur lors de la recherche', 'Fermer', { duration: 4000 });
      }
    });
  }

  supprimer(grade: GradeDTO): void {
    if (grade.nombreEmployes > 0) {
      this.snackBar.open(
        `Impossible de supprimer : ${grade.nombreEmployes} employé(s) y sont rattaché(s)`,
        'Fermer',
        { duration: 5000 }
      );
      return;
    }

    const ref = this.dialog.open(ConfirmDialogComponent, {
      data: {
        title: 'Supprimer ce grade ?',
        message: `Le grade "${grade.libelle}" sera définitivement supprimé.`
      }
    });

    ref.afterClosed().subscribe(confirmed => {
      if (!confirmed) return;
      this.gradeService.supprimer(grade.id).subscribe({
        next: () => {
          this.snackBar.open('Grade supprimé', 'Fermer', { duration: 3000 });
          this.charger();
        },
        error: () => this.snackBar.open('Erreur lors de la suppression', 'Fermer', { duration: 4000 })
      });
    });
  }
}