import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { OffreService } from '../../../../core/services/offre.service';
import { PosteService } from '../../../../core/services/poste.service';
import { EmployeService } from '../../../../core/services/employe.service';
import { OffreEmploiCreateDTO, OffreEmploiUpdateDTO } from '../../../../core/models/offre.model';
import { PosteDTO } from '../../../../core/models/poste.model';
import { EmployeDTO } from '../../../../core/models/employe.model';

@Component({
  selector: 'app-offre-form',
  standalone: true,
  imports: [CommonModule, RouterLink, ReactiveFormsModule,
    MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatIconModule,
    MatSnackBarModule, MatProgressSpinnerModule],
  templateUrl: './offre-form.component.html',
  styleUrl: './offre-form.component.scss'
})
export class OffreFormComponent implements OnInit {
  form!: FormGroup;
  isEdit = false;
  offreId: number | null = null;
  loading = false;
  saving = false;
  postes: PosteDTO[] = [];
  recruteurs: EmployeDTO[] = [];

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private offreService: OffreService,
    private posteService: PosteService,
    private employeService: EmployeService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    this.isEdit = !!idParam;
    this.offreId = idParam ? Number(idParam) : null;

    this.form = this.fb.group({
      titre: ['', Validators.required],
      description: [''],
      datePublication: [new Date().toISOString().split('T')[0], Validators.required],
      dateExpiration: [''],
      statut: ['OUVERTE', Validators.required],
      posteId: [null, Validators.required],
      recruteurId: [null, Validators.required],
      nombreCandidatsNecessaires: [null, Validators.min(1)]
    });

    this.loading = true;
    forkJoin({
      postes: this.posteService.getAll(),
      employes: this.employeService.getAll()
    }).subscribe({
      next: ({ postes, employes }) => {
        this.postes = postes;
        this.recruteurs = employes.filter(e => e.role === 'RECRUTEUR' || e.role === 'ADMIN_RH');
        if (this.isEdit) this.chargerOffre();
        else this.loading = false;
      },
      error: () => { this.loading = false; this.snackBar.open('Erreur chargement', 'Fermer', { duration: 4000 }); }
    });
  }

  private chargerOffre(): void {
    if (!this.offreId) return;
    this.offreService.getById(this.offreId).subscribe({
      next: o => {
        this.form.patchValue({
          titre: o.titre, description: o.description,
          datePublication: o.datePublication, dateExpiration: o.dateExpiration,
          statut: o.statut, posteId: o.posteId, recruteurId: o.recruteurId,nombreCandidatsNecessaires: o.nombreCandidatsNecessaires
        });
        this.loading = false;
      },
      error: () => { this.loading = false; }
    });
  }

  onSubmit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.saving = true;
    const v = this.form.getRawValue();

    if (this.isEdit && this.offreId) {
      const dto: OffreEmploiUpdateDTO = { titre: v.titre, description: v.description, dateExpiration: v.dateExpiration, statut: v.statut,nombreCandidatsNecessaires: v.nombreCandidatsNecessaires };
      this.offreService.modifier(this.offreId, dto).subscribe({
        next: () => { this.snackBar.open('Offre modifiée', 'Fermer', { duration: 3000 }); this.router.navigate(['/offres']); },
        error: err => { this.saving = false; this.snackBar.open(err.error?.message ?? 'Erreur modification', 'Fermer', { duration: 4000 }); }
      });
    } else {
      const dto: OffreEmploiCreateDTO = { titre: v.titre, description: v.description, datePublication: v.datePublication, dateExpiration: v.dateExpiration, statut: v.statut, posteId: v.posteId, recruteurId: v.recruteurId };
      this.offreService.creer(dto).subscribe({
        next: () => { this.snackBar.open('Offre créée', 'Fermer', { duration: 3000 }); this.router.navigate(['/offres']); },
        error: err => { this.saving = false; this.snackBar.open(err.error?.message ?? 'Erreur création', 'Fermer', { duration: 4000 }); }
      });
    }
  }
}