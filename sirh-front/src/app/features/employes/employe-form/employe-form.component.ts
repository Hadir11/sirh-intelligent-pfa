import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { forkJoin } from 'rxjs';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { EmployeService } from '../../../core/services/employe.service';
import { EmployeCreateDTO, EmployeUpdateDTO } from '../../../core/models/employe.model';
import { DepartementService } from '../../../core/services/departement.service';
import { DepartementDTO } from '../../../core/models/departement.model';
import { GradeService } from '../../../core/services/grade.service';
import { GradeDTO } from '../../../core/models/grade.model';
import { PosteService } from '../../../core/services/poste.service';
import { PosteDTO } from '../../../core/models/poste.model';
import { CompetenceService } from '../../../core/services/competence.service';
import { CompetenceDTO } from '../../../core/models/competence.model';

import { environment } from '../../../../environments/environment';
@Component({
  selector: 'app-employe-form',
  standalone: true,
  imports: [
    CommonModule, RouterLink, ReactiveFormsModule,
    MatFormFieldModule, MatInputModule, MatSelectModule,
    MatButtonModule, MatIconModule, MatSnackBarModule, MatProgressSpinnerModule
  ],
  templateUrl: './employe-form.component.html',
  styleUrl: './employe-form.component.scss'
})
export class EmployeFormComponent implements OnInit {

  form!: FormGroup;
  isEdit = false;
  employeId: number | null = null;
  loading = false;
  saving = false;
  roles = ['ADMIN_RH', 'MANAGER', 'EMPLOYE', 'RECRUTEUR'];

  departements: DepartementDTO[] = [];
  postes: PosteDTO[] = [];
  grades: GradeDTO[] = [];
  competences: CompetenceDTO[] = [];

  private authApiUrl = `${environment.apiBaseUrl}/api/auth`;

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private employeService: EmployeService,
    private departementService: DepartementService,
    private gradeService: GradeService,
    private posteService: PosteService,
    private competenceService: CompetenceService,
    private http: HttpClient,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    this.isEdit = !!idParam;
    this.employeId = idParam ? Number(idParam) : null;

    this.form = this.fb.group({
      matricule: ['', Validators.required],
      nom: ['', Validators.required],
      prenom: ['', Validators.required],
      dateNaissance: [null],
      dateEmbauche: [null],
      telephone: [''],
      adresse: [''],
      situationFamiliale: [''],
      departementId: [null],
      posteId: [null],
      gradeId: [null],
      competenceIds: [[]],
      email: [''],
      motDePasse: [''],
      role: ['EMPLOYE']
    });

    if (this.isEdit) {
      this.form.get('matricule')?.disable();
    } else {
      this.form.get('email')?.addValidators([Validators.required, Validators.email]);
      this.form.get('motDePasse')?.addValidators([Validators.required, Validators.minLength(6)]);
    }

    this.loading = true;
    forkJoin({
      departements: this.departementService.getAll(),
      postes: this.posteService.getAll(),
      grades: this.gradeService.getAll(),
      competences: this.competenceService.getAll()
    }).subscribe({
      next: ({ departements, postes, grades, competences }) => {
        this.departements = departements;
        this.postes = postes;
        this.grades = grades;
        this.competences = competences;

        if (this.isEdit) {
          this.chargerEmploye();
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

  private chargerEmploye(): void {
    if (!this.employeId) return;
    this.employeService.getById(this.employeId).subscribe({
      next: e => {
        const competenceIds = this.competences
          .filter(c => e.competences?.includes(c.libelle))
          .map(c => c.id);

        this.form.patchValue({
          matricule: e.matricule,
          nom: e.nom,
          prenom: e.prenom,
          dateNaissance: e.dateNaissance,
          dateEmbauche: e.dateEmbauche,
          telephone: e.telephone,
          adresse: e.adresse,
          situationFamiliale: e.situationFamiliale,
          departementId: e.departementId,
          posteId: e.posteId,
          gradeId: e.gradeId,
          competenceIds
        });
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snackBar.open("Impossible de charger l'employé", 'Fermer', { duration: 4000 });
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

    if (this.isEdit && this.employeId) {
      const dto: EmployeUpdateDTO = {
        nom: v.nom,
        prenom: v.prenom,
        dateNaissance: v.dateNaissance,
        telephone: v.telephone,
        adresse: v.adresse,
        situationFamiliale: v.situationFamiliale,
        departementId: v.departementId,
        posteId: v.posteId,
        gradeId: v.gradeId,
        competenceIds: v.competenceIds
      };

      this.employeService.modifier(this.employeId, dto).subscribe({
        next: () => {
          this.snackBar.open('Employé modifié', 'Fermer', { duration: 3000 });
          this.router.navigate(['/employes']);
        },
        error: () => {
          this.saving = false;
          this.snackBar.open('Erreur lors de la modification', 'Fermer', { duration: 4000 });
        }
      });

    } else {
      this.http.post<{ utilisateurId: number }>(`${this.authApiUrl}/register`, {
        email: v.email,
        motDePasse: v.motDePasse,
        role: v.role
      }).subscribe({
        next: authResponse => {
          const dto: EmployeCreateDTO = {
            matricule: v.matricule,
            nom: v.nom,
            prenom: v.prenom,
            dateNaissance: v.dateNaissance,
            dateEmbauche: v.dateEmbauche,
            telephone: v.telephone,
            adresse: v.adresse,
            situationFamiliale: v.situationFamiliale,
            utilisateurId: authResponse.utilisateurId,
            departementId: v.departementId,
            posteId: v.posteId,
            gradeId: v.gradeId,
            competenceIds: v.competenceIds
          };

          this.employeService.creer(dto).subscribe({
            next: () => {
              this.snackBar.open('Employé créé', 'Fermer', { duration: 3000 });
              this.router.navigate(['/employes']);
            },
            error: () => {
              this.saving = false;
              this.snackBar.open("Compte créé, mais erreur lors de la création de l'employé", 'Fermer', { duration: 5000 });
            }
          });
        },
        error: () => {
          this.saving = false;
          this.snackBar.open('Erreur lors de la création du compte (email déjà utilisé ?)', 'Fermer', { duration: 5000 });
        }
      });
    }
  }
}