import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatTooltipModule } from '@angular/material/tooltip';
import { EntretienService } from '../../../../core/services/entretien.service';
import { EntretienDTO } from '../../../../core/models/entretien.model';
import { NoteDialogComponent } from '../../../../shared/note-dialog/note-dialog.component';

@Component({
  selector: 'app-entretien-list',
  standalone: true,
  imports: [
    CommonModule, FormsModule, MatIconModule, MatButtonModule, MatTableModule,
    MatProgressSpinnerModule, MatSnackBarModule, MatDialogModule, MatTooltipModule
  ],
  templateUrl: './entretien-list.component.html',
  styleUrl: './entretien-list.component.scss'
})
export class EntretienListComponent implements OnInit {

  entretiens: EntretienDTO[] = [];
  loading = true;
  filtreStatut: 'TOUS' | 'PLANIFIE' | 'TERMINE' = 'PLANIFIE';
  columns = ['candidat', 'offre', 'type', 'dateHeure', 'lieu', 'statut', 'note', 'actions'];

  constructor(
    private entretienService: EntretienService,
    private snackBar: MatSnackBar,
    private dialog: MatDialog
  ) {}

  ngOnInit(): void { this.charger(); }

  charger(): void {
    this.loading = true;
    this.entretienService.getAll().subscribe({
      next: data => {
        this.entretiens = data;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Erreur chargement entretiens', 'Fermer', { duration: 4000 });
      }
    });
  }

  get entretiensAffiches(): EntretienDTO[] {
    if (this.filtreStatut === 'TOUS') return this.entretiens;
    return this.entretiens.filter(e => e.statut === this.filtreStatut);
  }

  marquerTermine(entretien: EntretienDTO): void {
    this.dialog.open(NoteDialogComponent, {
      data: { entretien }
    }).afterClosed().subscribe(result => {
      if (!result) return;
      this.entretienService.modifier(entretien.id, {
        statut: 'TERMINE',
        noteGlobale: result.note
      }).subscribe({
        next: () => {
          this.snackBar.open('Entretien clôturé — note enregistrée', 'Fermer', { duration: 3000 });
          this.charger(); // recharge toute la liste proprement
        },
        error: () => this.snackBar.open('Erreur lors de la mise à jour', 'Fermer', { duration: 4000 })
      });
    });
  }
}