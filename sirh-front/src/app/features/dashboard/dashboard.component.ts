import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { forkJoin } from 'rxjs';
import { FormationService } from '../../core/services/formation.service';
import { AuthService } from '../../core/services/auth.service';
import { StatsService } from '../../core/services/stats.service';
import { EmployeService } from '../../core/services/employe.service';
import { GpecService } from '../../core/services/gpec.service';
import { CandidatService } from '../../core/services/candidat.service';
import { CandidatureService } from '../../core/services/candidature.service';
import { PublicService } from '../../core/services/public.service';
import { CandidatDTO } from '../../core/models/candidat.model';
import { CandidatureDTO } from '../../core/models/candidature.model';
import { OffreEmploiDTO } from '../../core/models/offre.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    MatIconModule,
    MatButtonModule,
    MatProgressSpinnerModule
  ],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {

  roleLabel: string;
  prenom: string;
  authEmail: string;

  isAdmin = false;
  isRecruteur = false;
  isEmploye = false;
  isManager = false;
  isCandidat = false;

  loading = true;

  profilCandidat: CandidatDTO | null = null;
  candidaturesCandidat: CandidatureDTO[] = [];
  offresOuvertes: OffreEmploiDTO[] = [];
  uploadingCV = false;
  cvMessage = '';
  cvErreur = '';

  stats: any = null;
  equipeStats: any = null;

  today = new Date();

  private readonly roleLabels: Record<string, string> = {
    ADMIN_RH: 'Administrateur RH',
    MANAGER: 'Manager',
    EMPLOYE: 'Employé',
    RECRUTEUR: 'Recruteur',
    CANDIDAT: 'Candidat'
  };

  constructor(
    private authService: AuthService,
    private statsService: StatsService,
    private employeService: EmployeService,
    private gpecService: GpecService,
    private formationService: FormationService,
    private candidatService: CandidatService,
    private candidatureService: CandidatureService,
    private publicService: PublicService
  ) {
    const role = this.authService.getRole() ?? '';

    this.roleLabel = this.roleLabels[role] ?? role;

    this.prenom = this.authService.getEmail()?.split('@')[0] ?? '';
    this.authEmail = this.authService.getEmail() ?? '';

    this.isManager = this.authService.hasRole('MANAGER');

    this.isAdmin = this.authService.hasRole('ADMIN_RH');

    this.isRecruteur = this.authService.hasRole('RECRUTEUR');

    this.isEmploye = this.authService.hasRole('EMPLOYE');

    this.isCandidat = this.authService.hasRole('CANDIDAT');
  }

  ngOnInit(): void {

    // ─────────────────────────────────────────────
    // ADMIN RH
    // ─────────────────────────────────────────────
    if (this.isAdmin) {

      this.statsService.getDashboard().subscribe({

        next: data => {
          this.stats = data;
          this.loading = false;
        },

        error: error => {
          console.error('Erreur dashboard admin :', error);
          this.loading = false;
        }

      });

    }

    // ─────────────────────────────────────────────
    // MANAGER
    // ─────────────────────────────────────────────
    else if (this.isManager) {

      this.chargerDashboardManager();

    }

    // ─────────────────────────────────────────────
    // RECRUTEUR
    // ─────────────────────────────────────────────
    else if (this.isRecruteur) {

      this.statsService.getDashboardRecruteur().subscribe({

        next: data => {
          this.stats = data;
          this.loading = false;
        },

        error: error => {
          console.error('Erreur dashboard recruteur :', error);
          this.loading = false;
        }

      });

    }

    // ─────────────────────────────────────────────
    // EMPLOYÉ
    // ─────────────────────────────────────────────
    else if (this.isEmploye) {

      this.statsService.getDashboardEmploye().subscribe({

        next: data => {
          this.stats = data;
          this.loading = false;
        },

        error: error => {
          console.error('Erreur dashboard employé :', error);
          this.loading = false;
        }

      });

    }

    // ─────────────────────────────────────────────
    // CANDIDAT
    // ─────────────────────────────────────────────
    else if (this.isCandidat) {

      this.chargerDashboardCandidat();

    }

    // ─────────────────────────────────────────────
    // AUTRES RÔLES
    // ─────────────────────────────────────────────
    else {

      this.loading = false;

    }
  }

  // =====================================================
  // DASHBOARD MANAGER
  // =====================================================

private chargerDashboardManager(): void {
    forkJoin({
      equipe: this.employeService.getMonEquipe(),
      gpec: this.gpecService.getCompetencesManquantes(),
      formations: this.formationService.getAll()
    }).subscribe({
      next: ({ equipe, gpec, formations }) => {
        const idsEquipe = equipe.map(e => e.id);
        const gpecEquipe = gpec.filter((g: any) => idsEquipe.includes(g.employeId));

        const parPoste = new Map<string, number>();
        equipe.forEach(e => {
          const poste = e.posteIntitule || 'Sans poste';
          parPoste.set(poste, (parPoste.get(poste) || 0) + 1);
        });

        const alertesGpec = gpecEquipe.filter((g: any) => g.competencesManquantes.length > 0);
        const scoreMoyen = gpecEquipe.length > 0
          ? gpecEquipe.reduce((sum: number, g: any) => sum + g.scoreCompatibilite, 0) / gpecEquipe.length
          : 0;

        // Suggestions formation : croiser compétences manquantes de l'équipe avec le catalogue
        const suggestions: any[] = [];
        alertesGpec.forEach((alerte: any) => {
          const formationsMatch = formations.filter(f =>
            f.competencesCiblees.some(c => alerte.competencesManquantes.includes(c)));
          if (formationsMatch.length > 0) {
            suggestions.push({
              employeNom: alerte.employeNom,
              posteIntitule: alerte.posteIntitule,
              formation: formationsMatch[0]
            });
          }
        });

        this.equipeStats = {
          totalMembres: equipe.length,
          parPoste: Array.from(parPoste.entries()).map(([poste, nombre]) => ({ poste, nombre })),
          alertesGpec: alertesGpec.length,
          scoreMoyenEquipe: Math.round(scoreMoyen),
          membresAvecAlerte: alertesGpec.slice(0, 5),
          totalCompetences: equipe.reduce((sum, e) => sum + (e.competences?.length || 0), 0),
          suggestionsFormation: suggestions.slice(0, 4)
        };
        this.loading = false;
      },
      error: () => { this.loading = false; }
    });
  }

  // =====================================================
  // DASHBOARD CANDIDAT
  // =====================================================

  private chargerDashboardCandidat(): void {
    this.publicService.getOffresOuvertes().subscribe({
      next: offres => { this.offresOuvertes = offres; },
      error: () => { this.offresOuvertes = []; }
    });

    this.candidatService.getMonProfil().subscribe({
      next: profil => {
        this.profilCandidat = profil;
        this.prenom = profil.prenom || this.prenom;
        this.candidatureService.getByCandidat(profil.id).subscribe({
          next: candidatures => {
            this.candidaturesCandidat = candidatures.sort((a, b) =>
              (b.dateSoumission || '').localeCompare(a.dateSoumission || ''));
            this.loading = false;
          },
          error: () => { this.loading = false; }
        });
      },
      error: err => {
        console.error('Erreur profil candidat :', err);
        this.loading = false;
      }
    });
  }

  get nbCandidaturesEnAttente(): number {
    return this.candidaturesCandidat.filter(c => c.statut === 'EN_ATTENTE').length;
  }

  get idsOffresPostulees(): Set<number> {
    return new Set(
      this.candidaturesCandidat
        .map(c => c.offreId)
        .filter((id): id is number => id != null)
    );
  }

  get initialesCandidat(): string {
    if (!this.profilCandidat) return 'C';
    return ((this.profilCandidat.prenom?.[0] || '') + (this.profilCandidat.nom?.[0] || '')).toUpperCase();
  }

  uploaderCV(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    this.cvMessage = '';
    this.cvErreur = '';

    if (!file || !this.profilCandidat) return;
    if (!file.name.toLowerCase().endsWith('.pdf')) {
      this.cvErreur = 'Seuls les fichiers PDF sont acceptés.';
      input.value = '';
      return;
    }

    this.uploadingCV = true;
    this.candidatService.uploadCV(this.profilCandidat.id, file).subscribe({
      next: profil => {
        this.profilCandidat = profil;
        this.uploadingCV = false;
        this.cvMessage = 'CV mis à jour avec succès ! Vos compétences ont été analysées.';
        input.value = '';
      },
      error: err => {
        this.uploadingCV = false;
        this.cvErreur = err.error?.message || 'Erreur lors du téléversement du CV.';
        input.value = '';
      }
    });
  }

  // =====================================================
  // BARRE DE PROGRESSION
  // =====================================================

  getBarWidth(nombre: number): number {

    if (
      !this.stats?.effectifsParDepartement?.length
    ) {
      return 0;
    }

    const max = Math.max(
      ...this.stats.effectifsParDepartement
        .map((d: any) => d.nombre)
    );

    return max > 0
      ? (nombre / max) * 100
      : 0;
  }

  // =====================================================
  // STATUT CANDIDATURE
  // =====================================================

  getStatutLabel(statut: string): string {

    const labels: Record<string, string> = {

      EN_ATTENTE: 'En attente',

      VALIDEE: 'Validée',

      REJETEE: 'Rejetée'

    };

    return labels[statut] ?? statut;
  }

  getStatutColor(statut: string): string {

    if (statut === 'VALIDEE') {

      return '#27AE60';

    }

    if (statut === 'REJETEE') {

      return '#C0392B';

    }

    return '#F2790F';
  }

  // =====================================================
  // SCORE MATCHING
  // =====================================================

  getScoreColor(
    score: number | null
  ): string {

    if (score == null) {

      return '#9CA3AF';

    }

    if (score >= 75) {

      return '#27AE60';

    }

    if (score >= 50) {

      return '#F2790F';

    }

    return '#C0392B';
  }

  // =====================================================
  // TYPE ENTRETIEN
  // =====================================================

  getTypeLabel(type: string): string {

    return type === 'RH'
      ? 'RH'
      : 'Technique';

  }

}