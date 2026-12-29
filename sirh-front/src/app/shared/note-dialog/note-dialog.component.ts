import { Component, Inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { EntretienDTO } from '../../core/models/entretien.model';

export interface NoteDialogData { entretien: EntretienDTO; }

@Component({
  selector: 'app-note-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule,
            MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule],
  template: `
    <h2 mat-dialog-title>
      <mat-icon style="vertical-align:middle;margin-right:6px;color:#1B4D8C">grade</mat-icon>
      Clôturer l'entretien
    </h2>
    <mat-dialog-content>
      <div class="entretien-recap">
        <span><strong>Candidat :</strong> {{ data.entretien.candidatNomComplet }}</span>
        <span><strong>Offre :</strong> {{ data.entretien.offreTitre }}</span>
        <span><strong>Type :</strong> {{ data.entretien.type === 'RH' ? 'Entretien RH' : 'Entretien Technique' }}</span>
      </div>
      <form [formGroup]="form">
        <mat-form-field appearance="outline" style="width:100%;margin-top:1rem">
          <mat-label>Note globale (sur 20)</mat-label>
          <input matInput type="number" min="0" max="20" step="0.5" formControlName="note"
                 placeholder="ex: 16.5">
          <mat-hint>Entre 0 et 20</mat-hint>
          <mat-error *ngIf="form.get('note')?.hasError('required')">La note est obligatoire</mat-error>
          <mat-error *ngIf="form.get('note')?.hasError('min') || form.get('note')?.hasError('max')">
            La note doit être entre 0 et 20
          </mat-error>
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="dialogRef.close()">Annuler</button>
      <button mat-raised-button [disabled]="form.invalid" (click)="confirmer()"
              style="background:#1B4D8C;color:#fff">
        <mat-icon>check</mat-icon> Confirmer et clôturer
      </button>
    </mat-dialog-actions>
  `,
  styles: [`
    .entretien-recap {
      display: flex; flex-direction: column; gap: 0.4rem;
      background: #F7F8FA; border-radius: 8px; padding: 0.75rem 1rem;
      font-size: 0.88rem; color: #6B7280; min-width: 380px;
      span strong { color: #12141A; }
    }
  `]
})
export class NoteDialogComponent implements OnInit {
  form!: FormGroup;

  constructor(
    public dialogRef: MatDialogRef<NoteDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: NoteDialogData,
    private fb: FormBuilder
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      note: [null, [Validators.required, Validators.min(0), Validators.max(20)]]
    });
  }

  confirmer(): void {
    if (this.form.invalid) return;
    this.dialogRef.close({ note: this.form.value.note });
  }
}