import { Component, Inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { EntretienCreateDTO } from '../../core/models/entretien.model';

export interface EntretienDialogData { candidatureId: number; }

@Component({
  selector: 'app-entretien-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule,
            MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Planifier un entretien</h2>
    <mat-dialog-content>
      <form [formGroup]="form" class="dialog-form">
        <mat-form-field appearance="outline" class="full-width">
          <mat-label>Date et heure</mat-label>
          <input matInput type="datetime-local" formControlName="dateHeure">
        </mat-form-field>
        <mat-form-field appearance="outline" class="full-width">
          <mat-label>Lieu</mat-label>
          <input matInput formControlName="lieu" placeholder="Salle A">
        </mat-form-field>
        <mat-form-field appearance="outline" class="full-width">
          <mat-label>Type</mat-label>
          <mat-select formControlName="type">
            <mat-option value="RH">RH</mat-option>
            <mat-option value="TECHNIQUE">Technique</mat-option>
          </mat-select>
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="dialogRef.close()">Annuler</button>
      <button mat-raised-button [disabled]="form.invalid" (click)="confirmer()"
              style="background: #F2790F; color: #fff;">Planifier</button>
    </mat-dialog-actions>
  `,
  styles: [`.dialog-form { display: flex; flex-direction: column; gap: 0.5rem; min-width: 380px; padding-top: 0.5rem; }
            .full-width { width: 100%; }`]
})
export class EntretienDialogComponent implements OnInit {
  form!: FormGroup;

  constructor(
    public dialogRef: MatDialogRef<EntretienDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: EntretienDialogData,
    private fb: FormBuilder
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      dateHeure: ['', Validators.required],
      lieu: [''],
      type: ['RH', Validators.required]
    });
  }

  confirmer(): void {
    if (this.form.invalid) return;
    const v = this.form.getRawValue();
    const dto: EntretienCreateDTO = {
      candidatureId: this.data.candidatureId,
      dateHeure: v.dateHeure,
      lieu: v.lieu,
      type: v.type
    };
    this.dialogRef.close(dto);
  }
}