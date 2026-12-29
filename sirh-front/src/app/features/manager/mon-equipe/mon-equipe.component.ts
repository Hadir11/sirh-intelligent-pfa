import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatButtonModule } from '@angular/material/button';
import { EmployeService } from '../../../core/services/employe.service';
import { GpecService } from '../../../core/services/gpec.service';
import { EmployeDTO } from '../../../core/models/employe.model';

@Component({
  selector: 'app-mon-equipe',
  standalone: true,
  imports: [CommonModule, MatIconModule, MatProgressSpinnerModule, MatSnackBarModule, MatButtonModule],
  templateUrl: './mon-equipe.component.html',
  styleUrl: './mon-equipe.component.scss'
})
export class MonEquipeComponent implements OnInit {

  equipe: EmployeDTO[] = [];
  loading = true;
  loadingGpec = false;
  gpecResultats: any[] = [];
  gpecVisible = false;

  constructor(
    private employeService: EmployeService,
    private gpecService: GpecService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.employeService.getMonEquipe().subscribe({
      next: data => { this.equipe = data; this.loading = false; },
      error: () => {
        this.loading = false;
        this.snackBar.open('Impossible de charger votre équipe', 'Fermer', { duration: 4000 });
      }
    });
  }

  analyserGpec(): void {
    this.loadingGpec = true;
    this.gpecService.getCompetencesManquantes().subscribe({
      next: data => {
        // Filtrer uniquement les membres de l'équipe
        const ids = this.equipe.map(e => e.id);
        this.gpecResultats = data.filter((r: any) => ids.includes(r.employeId));
        this.gpecVisible = true;
        this.loadingGpec = false;
      },
      error: () => {
        this.loadingGpec = false;
        this.snackBar.open('Microservice IA non disponible', 'Fermer', { duration: 4000 });
      }
    });
  }

  scoreColor(score: number): string {
    if (score >= 80) return '#27AE60';
    if (score >= 60) return '#F2790F';
    return '#C0392B';
  }
}