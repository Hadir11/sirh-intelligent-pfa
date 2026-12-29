import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { PublicService } from '../../core/services/public.service';
import { CandidatService } from '../../core/services/candidat.service';
import { CandidatureService } from '../../core/services/candidature.service';
import { OffreEmploiDTO } from '../../core/models/offre.model';

@Component({
  selector: 'app-offres-disponibles',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    FormsModule,
    MatIconModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    MatFormFieldModule,
    MatInputModule
  ],
  templateUrl: './offres-disponibles.component.html',
  styleUrl: './offres-disponibles.component.scss'
})
export class OffresDisponiblesComponent implements OnInit {

  offres: OffreEmploiDTO[] = [];
  offresPostulees = new Set<number>();
  loading = true;
  recherche = '';
  offreDetailOuverte: number | null = null;

  constructor(
    private publicService: PublicService,
    private candidatService: CandidatService,
    private candidatureService: CandidatureService
  ) {}

  ngOnInit(): void {
    this.publicService.getOffresOuvertes().subscribe({
      next: offres => {
        this.offres = offres;
        this.loading = false;
      },
      error: () => {
        this.offres = [];
        this.loading = false;
      }
    });

    this.candidatService.getMonProfil().subscribe({
      next: profil => {
        this.candidatureService.getByCandidat(profil.id).subscribe({
          next: candidatures => {
            this.offresPostulees = new Set(
              candidatures
                .map(c => c.offreId)
                .filter((id): id is number => id != null)
            );
          }
        });
      }
    });
  }

  get offresFiltrees(): OffreEmploiDTO[] {
    const term = this.recherche.trim().toLowerCase();
    if (!term) return this.offres;
    return this.offres.filter(o =>
      (o.titre || '').toLowerCase().includes(term) ||
      (o.description || '').toLowerCase().includes(term) ||
      (o.posteIntitule || '').toLowerCase().includes(term)
    );
  }

  dejaPostule(offreId: number): boolean {
    return this.offresPostulees.has(offreId);
  }

  toggleDetail(offreId: number): void {
    this.offreDetailOuverte = this.offreDetailOuverte === offreId ? null : offreId;
  }
}
