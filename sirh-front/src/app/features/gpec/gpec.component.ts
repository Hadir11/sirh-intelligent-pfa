import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTabsModule } from '@angular/material/tabs';
import { MatSelectModule } from '@angular/material/select';
import { MatFormFieldModule } from '@angular/material/form-field';
import { GpecService } from '../../core/services/gpec.service';
import { PosteService } from '../../core/services/poste.service';
import { PosteDTO } from '../../core/models/poste.model';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-gpec',
  standalone: true,
  imports: [
    CommonModule, FormsModule, MatIconModule, MatButtonModule,
    MatProgressSpinnerModule, MatSnackBarModule, MatTabsModule,
    MatSelectModule, MatFormFieldModule
  ],
  templateUrl: './gpec.component.html',
  styleUrl: './gpec.component.scss'
})
export class GpecComponent implements OnInit {

  loadingManquantes = false;
  loadingTalents    = false;

  competencesManquantes: any[] = [];
  talentsCaches: any[]         = [];
  

  postes: PosteDTO[]       = [];


  constructor(
    private gpecService: GpecService,
    private posteService: PosteService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.posteService.getAll().subscribe({
      next: data => this.postes = data.filter(p => p.statut === 'OUVERT')
    });
  }

  chargerCompetencesManquantes(): void {
    this.loadingManquantes = true;
    this.gpecService.getCompetencesManquantes().subscribe({
      next: data => { this.competencesManquantes = data; this.loadingManquantes = false; },
      error: () => {
        this.loadingManquantes = false;
        this.snackBar.open('Microservice IA non disponible', 'Fermer', { duration: 4000 });
      }
    });
  }
  notifierFormation(item: any): void {
    this.gpecService.notifierFormation(item.employeId, item.posteIntitule, item.competencesManquantes)
      .subscribe({
        next: msg => {
          this.snackBar.open(msg, 'Fermer', { duration: 4000 });
          item.formationNotifieeAt = new Date().toISOString();
        },
        error: () => this.snackBar.open('Erreur envoi', 'Fermer', { duration: 4000 })
      });
  }
propositions: any[] = [];

  chargerTalentsCaches(): void {
    this.loadingTalents = true;
    this.gpecService.getTalentsCaches().subscribe({
      next: data => {
        this.talentsCaches = data;
        this.loadingTalents = false;
        this.gpecService.getPropositionsMobilite().subscribe({
          next: props => this.propositions = props
        });
      },
      error: () => {
        this.loadingTalents = false;
        this.snackBar.open('Microservice IA non disponible', 'Fermer', { duration: 4000 });
      }
    });
  }

  hasProposition(employeId: number, posteSuggereId: number): any {
    return this.propositions.find(p =>
      p.employeId === employeId && p.posteSuggereId === posteSuggereId);
  }

  proposerMobilite(talent: any): void {
    this.gpecService.proposerMobilite(talent.employeId, talent.posteSuggereId, talent.scoreMeilleurPoste)
      .subscribe({
        next: msg => {
          this.snackBar.open(msg, 'Fermer', { duration: 4000 });
          this.gpecService.getPropositionsMobilite().subscribe(props => this.propositions = props);
        },
        error: err => this.snackBar.open(err.error?.message ?? 'Erreur', 'Fermer', { duration: 4000 })
      });
  }



  scoreColor(score: number): string {
    if (score >= 80) return '#27AE60';
    if (score >= 60) return '#F2790F';
    return '#C0392B';
  }
}