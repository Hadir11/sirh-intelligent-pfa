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
import { DepartementService } from '../../../core/services/departement.service';
import { DepartementCreateDTO, DepartementUpdateDTO } from '../../../core/models/departement.model';

@Component({
  selector: 'app-departement-form',
  standalone: true,
  imports: [
    CommonModule, RouterLink, ReactiveFormsModule,
    MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule,
    MatSnackBarModule, MatProgressSpinnerModule
  ],
  templateUrl: './departement-form.component.html',
  styleUrl: './departement-form.component.scss'
})
export class DepartementFormComponent implements OnInit {

  form!: FormGroup;
  isEdit = false;
  departementId: number | null = null;
  loading = false;
  saving = false;

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private departementService: DepartementService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    this.isEdit = !!idParam;
    this.departementId = idParam ? Number(idParam) : null;

    this.form = this.fb.group({
      nom: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
      service: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]]
    });

    if (this.isEdit) {
      this.chargerDepartement();
    }
  }

  private chargerDepartement(): void {
    if (!this.departementId) return;
    this.loading = true;
    this.departementService.getById(this.departementId).subscribe({
      next: d => {
        this.form.patchValue({ nom: d.nom, service: d.service });
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Impossible de charger le département', 'Fermer', { duration: 4000 });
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

    if (this.isEdit && this.departementId) {
      const dto: DepartementUpdateDTO = { nom: v.nom, service: v.service };
      this.departementService.modifier(this.departementId, dto).subscribe({
        next: () => {
          this.snackBar.open('Département modifié', 'Fermer', { duration: 3000 });
          this.router.navigate(['/departements']);
        },
        error: err => {
          this.saving = false;
          this.snackBar.open(err.error?.message ?? 'Erreur lors de la modification', 'Fermer', { duration: 4000 });
        }
      });
    } else {
      const dto: DepartementCreateDTO = { nom: v.nom, service: v.service };
      this.departementService.creer(dto).subscribe({
        next: () => {
          this.snackBar.open('Département créé', 'Fermer', { duration: 3000 });
          this.router.navigate(['/departements']);
        },
        error: err => {
          this.saving = false;
          this.snackBar.open(err.error?.message ?? 'Erreur lors de la création', 'Fermer', { duration: 4000 });
        }
      });
    }
  }
}