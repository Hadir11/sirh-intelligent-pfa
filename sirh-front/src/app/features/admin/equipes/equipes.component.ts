import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatDialogModule, MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatTooltipModule } from '@angular/material/tooltip';
import { forkJoin } from 'rxjs';
import { EquipeService } from '../../../core/services/equipe.service';
import { EmployeService } from '../../../core/services/employe.service';
import { DepartementService } from '../../../core/services/departement.service';
import { EquipeDTO } from '../../../core/models/equipe.model';
import { EmployeDTO } from '../../../core/models/employe.model';
import { DepartementDTO } from '../../../core/models/departement.model';
import { ConfirmDialogComponent } from '../../../shared/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'app-equipes',
  standalone: true,
  imports: [
    CommonModule, FormsModule, ReactiveFormsModule, MatIconModule, MatButtonModule,
    MatProgressSpinnerModule, MatSnackBarModule, MatDialogModule, MatFormFieldModule,
    MatInputModule, MatSelectModule, MatTooltipModule
  ],
  templateUrl: './equipes.component.html',
  styleUrl: './equipes.component.scss'
})
export class EquipesComponent implements OnInit {

  equipes: EquipeDTO[] = [];
  employes: EmployeDTO[] = [];
  departements: DepartementDTO[] = [];
  managers: EmployeDTO[] = [];
  loading = true;
  saving = false;

  formVisible = false;
  affectationVisible: number | null = null;
  employeAAffecter: number | null = null;
  form!: FormGroup;

  constructor(
    private equipeService: EquipeService,
    private employeService: EmployeService,
    private departementService: DepartementService,
    private fb: FormBuilder,
    private snackBar: MatSnackBar,
    private dialog: MatDialog
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      nom: ['', Validators.required],
      description: [''],
      departementId: [null, Validators.required],
      managerId: [null]
    });

    this.loading = true;
    forkJoin({
      equipes: this.equipeService.getAll(),
      employes: this.employeService.getAll(),
      departements: this.departementService.getAll()
    }).subscribe({
      next: ({ equipes, employes, departements }) => {
        this.equipes = equipes;
        this.employes = employes;
        this.managers = employes.filter(e => e.role === 'MANAGER');
        this.departements = departements;
        this.loading = false;
      },
      error: () => { this.loading = false; }
    });
  }
getEquipesByDept(departementId: number): EquipeDTO[] {
    return this.equipes.filter(e => e.departementId === departementId);
  }
  getMembresByEquipe(equipeId: number): EmployeDTO[] {
    return this.employes.filter(e => e.equipeId === equipeId);
  }

getEmployesSansEquipeDuDept(departementId: number, managerId: number | null): EmployeDTO[] {
    return this.employes.filter(e =>
      e.departementId === departementId &&
      !e.equipeId &&
      e.id !== managerId
    );
  }

  creerEquipe(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.saving = true;
    this.equipeService.creer(this.form.getRawValue()).subscribe({
      next: equipe => {
        this.equipes.push(equipe);
        this.employes = [...this.employes];
        this.formVisible = false;
        this.form.reset();
        this.saving = false;
        this.snackBar.open('Équipe créée', 'Fermer', { duration: 3000 });
      },
      error: err => {
        this.saving = false;
        this.snackBar.open(err.error?.message ?? 'Erreur création', 'Fermer', { duration: 4000 });
      }
    });
  }

  affecter(equipeId: number): void {
    if (!this.employeAAffecter) return;
    this.equipeService.affecter(equipeId, this.employeAAffecter).subscribe({
      next: () => {
        const emp = this.employes.find(e => e.id === this.employeAAffecter);
        if (emp) { emp.equipeId = equipeId; emp.equipeNom = this.equipes.find(eq => eq.id === equipeId)?.nom ?? ''; }
        const eq = this.equipes.find(e => e.id === equipeId);
        if (eq) eq.nombreMembres++;
        this.employeAAffecter = null;
        this.affectationVisible = null;
        this.snackBar.open('Employé affecté', 'Fermer', { duration: 3000 });
      },
      error: err => this.snackBar.open(err.error?.message ?? 'Erreur affectation', 'Fermer', { duration: 4000 })
    });
  }

  retirer(employeId: number, equipeId: number): void {
    this.dialog.open(ConfirmDialogComponent, {
      data: { title: 'Retirer de l\'équipe ?', message: 'Cet employé n\'aura plus d\'équipe assignée.' }
    }).afterClosed().subscribe(ok => {
      if (!ok) return;
      this.equipeService.retirer(employeId).subscribe({
        next: () => {
          const emp = this.employes.find(e => e.id === employeId);
          if (emp) { emp.equipeId = null as any; emp.equipeNom = null as any; }
          const eq = this.equipes.find(e => e.id === equipeId);
          if (eq) eq.nombreMembres--;
          this.snackBar.open('Employé retiré', 'Fermer', { duration: 3000 });
        }
      });
    });
  }

  supprimerEquipe(equipe: EquipeDTO): void {
    if (equipe.nombreMembres > 0) {
      this.snackBar.open('Impossible : retirez d\'abord tous les membres', 'Fermer', { duration: 4000 });
      return;
    }
    this.dialog.open(ConfirmDialogComponent, {
      data: { title: 'Supprimer cette équipe ?', message: `"${equipe.nom}" sera supprimée.` }
    }).afterClosed().subscribe(ok => {
      if (!ok) return;
      this.equipeService.supprimer(equipe.id).subscribe({
        next: () => {
          this.equipes = this.equipes.filter(e => e.id !== equipe.id);
          this.snackBar.open('Équipe supprimée', 'Fermer', { duration: 3000 });
        }
      });
    });
  }
}