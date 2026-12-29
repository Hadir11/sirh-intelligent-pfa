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
import { PosteService } from '../../../core/services/poste.service';
import { DepartementService } from '../../../core/services/departement.service';
import { CompetenceService } from '../../../core/services/competence.service';
import { PosteCreateDTO, PosteUpdateDTO } from '../../../core/models/poste.model';
import { DepartementDTO } from '../../../core/models/departement.model';
import { CompetenceDTO } from '../../../core/models/competence.model';

@Component({
  selector: 'app-poste-form',
  standalone: true,
  imports: [
    CommonModule, RouterLink, ReactiveFormsModule,
    MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatIconModule,
    MatSnackBarModule, MatProgressSpinnerModule
  ],
  templateUrl: './poste-form.component.html',
  styleUrl: './poste-form.component.scss'
})
export class PosteFormComponent implements OnInit {

  form!: FormGroup;
  isEdit = false;
  posteId: number | null = null;
  loading = false;
  saving = false;
  departements: DepartementDTO[] = [];
  competences: CompetenceDTO[] = [];
  typesContrat = ['CDI', 'CDD', 'SIVP', 'Stage', 'Intérim', 'Freelance / Consultant', 'Apprentissage'];

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private posteService: PosteService,
    private departementService: DepartementService,
    private competenceService: CompetenceService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    this.isEdit = !!idParam;
    this.posteId = idParam ? Number(idParam) : null;

    this.form = this.fb.group({
      intitule: ['', Validators.required],
      niveau: [''],
      typeContrat: [''],
      statut: ['OUVERT', Validators.required],
      departementId: [null, Validators.required],
      competenceIds: [[]],

    });

    this.loading = true;
    forkJoin({
      departements: this.departementService.getAll(),
      competences: this.competenceService.getAll()
    }).subscribe({
      next: ({ departements, competences }) => {
        this.departements = departements;
        this.competences = competences;

        if (this.isEdit) {
          this.chargerPoste();
        } else {
          this.loading = false;
        }
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Erreur lors du chargement des listes de référence', 'Fermer', { duration: 4000 });
      }
    });
  }

  private chargerPoste(): void {
    if (!this.posteId) return;
    this.posteService.getById(this.posteId).subscribe({
      next: p => {
        const competenceIds = this.competences
          .filter(c => p.competences?.includes(c.libelle))
          .map(c => c.id);

        this.form.patchValue({
          intitule: p.intitule,
          niveau: p.niveau,
          typeContrat: p.typeContrat,
          statut: p.statut,
          
          departementId: p.departementId,
          competenceIds
        });
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Impossible de charger le poste', 'Fermer', { duration: 4000 });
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

    if (this.isEdit && this.posteId) {
      const dto: PosteUpdateDTO = {
        intitule: v.intitule,
        niveau: v.niveau,
        typeContrat: v.typeContrat,
        statut: v.statut,
        departementId: v.departementId,
        competenceIds: v.competenceIds,
        
      };
      this.posteService.modifier(this.posteId, dto).subscribe({
        next: () => {
          this.snackBar.open('Poste modifié', 'Fermer', { duration: 3000 });
          this.router.navigate(['/postes']);
        },
        error: err => {
          this.saving = false;
          this.snackBar.open(err.error?.message ?? 'Erreur lors de la modification', 'Fermer', { duration: 4000 });
        }
      });
    } else {
      const dto: PosteCreateDTO = {
        intitule: v.intitule,
        niveau: v.niveau,
        typeContrat: v.typeContrat,
        statut: v.statut,
        departementId: v.departementId,
        competenceIds: v.competenceIds,
        
      };
      this.posteService.creer(dto).subscribe({
        next: () => {
          this.snackBar.open('Poste créé', 'Fermer', { duration: 3000 });
          this.router.navigate(['/postes']);
        },
        error: err => {
          this.saving = false;
          this.snackBar.open(err.error?.message ?? 'Erreur lors de la création', 'Fermer', { duration: 4000 });
        }
      });
    }
  }
}