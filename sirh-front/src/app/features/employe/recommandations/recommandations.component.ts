import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { RecommandationService } from '../../../core/services/recommandation.service';

@Component({
  selector: 'app-recommandations',
  standalone: true,
  imports: [CommonModule, RouterLink, MatIconModule, MatProgressSpinnerModule, MatButtonModule, MatSnackBarModule],
  templateUrl: './recommandations.component.html',
  styleUrl: './recommandations.component.scss'
})
export class RecommandationsComponent implements OnInit {

  loading = true;
  data: any = null;

  constructor(
    private recommandationService: RecommandationService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.recommandationService.getMesRecommandations().subscribe({
      next: d => { this.data = d; this.loading = false; },
      error: () => {
        this.loading = false;
        this.snackBar.open('Microservice IA non disponible', 'Fermer', { duration: 4000 });
      }
    });
  }

  scoreColor(score: number): string {
    if (score >= 80) return '#27AE60';
    if (score >= 65) return '#F2790F';
    return '#C0392B';
  }
}