import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CompetenceService } from '../../../core/services/competence.service';
import { CompetenceCreateDTO, CompetenceUpdateDTO } from '../../../core/models/competence.model';

@Component({
  selector: 'app-competence-form',
  standalone: true,
  imports: [
    CommonModule, RouterLink, ReactiveFormsModule,
    MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatIconModule,
    MatSnackBarModule, MatProgressSpinnerModule
  ],
  templateUrl: './competence-form.component.html',
  styleUrl: './competence-form.component.scss'
})
export class CompetenceFormComponent implements OnInit {

  form!: FormGroup;
  isEdit = false;
  competenceId: number | null = null;
  loading = false;
  saving = false;

  types = [
    { value: 'TECHNIQUE', label: 'Technique' },
    { value: 'FONCTIONNELLE', label: 'Fonctionnelle' },
    { value: 'LINGUISTIQUE', label: 'Linguistique' }
  ];

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private competenceService: CompetenceService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    this.isEdit = !!idParam;
    this.competenceId = idParam ? Number(idParam) : null;

    this.form = this.fb.group({
      libelle: ['', Validators.required],
      type: ['TECHNIQUE', Validators.required]
    });

    if (this.isEdit) {
      this.chargerCompetence();
    }
  }

  private chargerCompetence(): void {
    if (!this.competenceId) return;
    this.loading = true;
    this.competenceService.getById(this.competenceId).subscribe({
      next: c => {
        this.form.patchValue({ libelle: c.libelle, type: c.type });
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Impossible de charger la compétence', 'Fermer', { duration: 4000 });
      }
    });
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving = true;
    const v = this.form.getRawValue();

    if (this.isEdit && this.competenceId) {
      const dto: CompetenceUpdateDTO = { libelle: v.libelle, type: v.type };
      this.competenceService.modifier(this.competenceId, dto).subscribe({
        next: () => {
          this.snackBar.open('Compétence modifiée', 'Fermer', { duration: 3000 });
          this.router.navigate(['/competences']);
        },
        error: err => {
          this.saving = false;
          this.snackBar.open(err.error?.message ?? 'Erreur lors de la modification', 'Fermer', { duration: 4000 });
        }
      });
    } else {
      const dto: CompetenceCreateDTO = { libelle: v.libelle, type: v.type };
      this.competenceService.creer(dto).subscribe({
        next: () => {
          this.snackBar.open('Compétence créée', 'Fermer', { duration: 3000 });
          this.router.navigate(['/competences']);
        },
        error: err => {
          this.saving = false;
          this.snackBar.open(err.error?.message ?? 'Erreur lors de la création', 'Fermer', { duration: 4000 });
        }
      });
    }
  }
}