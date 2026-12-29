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
import { FormationService } from '../../../core/services/formation.service';
import { CompetenceService } from '../../../core/services/competence.service';
import { FormationCreateDTO, FormationUpdateDTO } from '../../../core/models/formation.model';
import { CompetenceDTO } from '../../../core/models/competence.model';

@Component({
  selector: 'app-formation-form',
  standalone: true,
  imports: [CommonModule, RouterLink, ReactiveFormsModule, MatFormFieldModule, MatInputModule,
    MatSelectModule, MatButtonModule, MatIconModule, MatSnackBarModule, MatProgressSpinnerModule],
  templateUrl: './formation-form.component.html',
  styleUrl: './formation-form.component.scss'
})
export class FormationFormComponent implements OnInit {

  form!: FormGroup;
  isEdit = false;
  formationId: number | null = null;
  loading = false;
  saving = false;
  competences: CompetenceDTO[] = [];

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private formationService: FormationService,
    private competenceService: CompetenceService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    this.isEdit = !!idParam;
    this.formationId = idParam ? Number(idParam) : null;

    this.form = this.fb.group({
      titre: ['', Validators.required],
      dureeHeures: [null],
      lieu: [''],
      niveau: [''],
      competenceIds: [[]]
    });

    this.loading = true;
    this.competenceService.getAll().subscribe({
      next: data => {
        this.competences = data;
        if (this.isEdit) this.chargerFormation();
        else this.loading = false;
      },
      error: () => { this.loading = false; }
    });
  }

  private chargerFormation(): void {
    if (!this.formationId) return;
    this.formationService.getById(this.formationId).subscribe({
      next: f => {
        const competenceIds = this.competences
          .filter(c => f.competencesCiblees?.includes(c.libelle))
          .map(c => c.id);
        this.form.patchValue({
          titre: f.titre, dureeHeures: f.dureeHeures, lieu: f.lieu,
          niveau: f.niveau, competenceIds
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

    if (this.isEdit && this.formationId) {
      const dto: FormationUpdateDTO = { titre: v.titre, dureeHeures: v.dureeHeures, lieu: v.lieu, niveau: v.niveau, competenceIds: v.competenceIds };
      this.formationService.modifier(this.formationId, dto).subscribe({
        next: () => { this.snackBar.open('Formation modifiée', 'Fermer', { duration: 3000 }); this.router.navigate(['/formations']); },
        error: err => { this.saving = false; this.snackBar.open(err.error?.message ?? 'Erreur modification', 'Fermer', { duration: 4000 }); }
      });
    } else {
      const dto: FormationCreateDTO = { titre: v.titre, dureeHeures: v.dureeHeures, lieu: v.lieu, niveau: v.niveau, competenceIds: v.competenceIds };
      this.formationService.creer(dto).subscribe({
        next: () => { this.snackBar.open('Formation créée', 'Fermer', { duration: 3000 }); this.router.navigate(['/formations']); },
        error: err => { this.saving = false; this.snackBar.open(err.error?.message ?? 'Erreur création', 'Fermer', { duration: 4000 }); }
      });
    }
  }
}