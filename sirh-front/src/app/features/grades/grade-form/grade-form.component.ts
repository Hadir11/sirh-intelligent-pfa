import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { GradeService } from '../../../core/services/grade.service';
import { GradeCreateDTO, GradeUpdateDTO } from '../../../core/models/grade.model';

@Component({
  selector: 'app-grade-form',
  standalone: true,
  imports: [
    CommonModule, RouterLink, ReactiveFormsModule,
    MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule,
    MatSnackBarModule, MatProgressSpinnerModule
  ],
  templateUrl: './grade-form.component.html',
  styleUrl: './grade-form.component.scss'
})
export class GradeFormComponent implements OnInit {

  form!: FormGroup;
  isEdit = false;
  gradeId: number | null = null;
  loading = false;
  saving = false;

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private gradeService: GradeService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    this.isEdit = !!idParam;
    this.gradeId = idParam ? Number(idParam) : null;

    this.form = this.fb.group({
      libelle: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
      echelon: [null, [Validators.required, Validators.min(1)]],
      indice: [null],
      valeurPoint: [null],
      salaireBase: [null]
    });

    if (this.isEdit) {
      this.chargerGrade();
    }
  }

  private chargerGrade(): void {
    if (!this.gradeId) return;
    this.loading = true;
    this.gradeService.getById(this.gradeId).subscribe({
      next: g => {
        this.form.patchValue({
          libelle: g.libelle,
          echelon: g.echelon,
          indice: g.indice,
          valeurPoint: g.valeurPoint,
          salaireBase: g.salaireBase
        });
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Impossible de charger le grade', 'Fermer', { duration: 4000 });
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

    if (this.isEdit && this.gradeId) {
      const dto: GradeUpdateDTO = {
        libelle: v.libelle,
        echelon: v.echelon,
        indice: v.indice,
        valeurPoint: v.valeurPoint,
        salaireBase: v.salaireBase
      };
      this.gradeService.modifier(this.gradeId, dto).subscribe({
        next: () => {
          this.snackBar.open('Grade modifié', 'Fermer', { duration: 3000 });
          this.router.navigate(['/grades']);
        },
        error: err => {
          this.saving = false;
          this.snackBar.open(err.error?.message ?? 'Erreur lors de la modification', 'Fermer', { duration: 4000 });
        }
      });
    } else {
      const dto: GradeCreateDTO = {
        libelle: v.libelle,
        echelon: v.echelon,
        indice: v.indice,
        valeurPoint: v.valeurPoint,
        salaireBase: v.salaireBase
      };
      this.gradeService.creer(dto).subscribe({
        next: () => {
          this.snackBar.open('Grade créé', 'Fermer', { duration: 3000 });
          this.router.navigate(['/grades']);
        },
        error: err => {
          this.saving = false;
          this.snackBar.open(err.error?.message ?? 'Erreur lors de la création', 'Fermer', { duration: 4000 });
        }
      });
    }
  }
}