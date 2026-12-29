import { Component, Inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-candidat-detail-dialog',
  standalone: true,
  imports: [CommonModule, MatDialogModule, MatButtonModule, MatIconModule],
  template: `
    <h2 mat-dialog-title>Fiche candidat</h2>
    <mat-dialog-content class="detail-content">

      <div class="header-row">
        <img *ngIf="data.photoUrl" [src]="data.photoUrl" class="photo" alt="Photo candidat">
        <div *ngIf="!data.photoUrl" class="photo-placeholder">{{ data.nom?.[0] }}</div>
        <div class="identite">
          <span class="nom">{{ data.nom }}</span>
          <span class="email">{{ data.email }}</span>
          <span class="telephone" *ngIf="data.telephone">{{ data.telephone }}</span>
        </div>
      </div>

      <div class="info-grid">
        <div class="info-item">
          <span class="label">Situation familiale</span>
          <span class="value">{{ data.situationFamiliale || '—' }}</span>
        </div>
        <div class="info-item">
          <span class="label">Années d'expérience</span>
          <span class="value">{{ data.anneesExperience ?? '—' }} an(s)</span>
        </div>
        <div class="info-item">
          <span class="label">Score NLP</span>
          <span class="value">{{ data.score != null ? (data.score | number:'1.0-1') + '%' : '—' }}</span>
        </div>
        <div class="info-item">
          <span class="label">Surqualifié</span>
          <span class="value">{{ data.surqualifie ? 'Oui' : 'Non' }}</span>
        </div>
      </div>

      <div class="commentaire" *ngIf="data.commentaireIA">
        <mat-icon>psychology</mat-icon>
        <p>{{ data.commentaireIA }}</p>
      </div>

      <div class="competences" *ngIf="data.competences?.length">
        <span class="section-label">Compétences</span>
        <div class="chips">
          <span class="chip" *ngFor="let c of data.competences">{{ c }}</span>
        </div>
      </div>

      <a *ngIf="data.cvUrl" mat-stroked-button [href]="data.cvUrl" target="_blank" class="cv-link">
        <mat-icon>picture_as_pdf</mat-icon> Voir le CV
      </a>

    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="dialogRef.close()">Fermer</button>
    </mat-dialog-actions>
  `,
  styles: [`
    .detail-content { min-width: 420px; }
    .header-row { display: flex; align-items: center; gap: 1rem; margin-bottom: 1.25rem; }
    .photo, .photo-placeholder { width: 64px; height: 64px; border-radius: 50%; object-fit: cover; flex-shrink: 0; }
    .photo-placeholder { background: #1B4D8C; color: #fff; display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 1.3rem; }
    .identite { display: flex; flex-direction: column; gap: 2px; }
    .nom { font-weight: 700; font-size: 1.05rem; }
    .email, .telephone { font-size: 0.85rem; color: #6B7280; }
    .info-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 0.75rem; margin-bottom: 1rem; }
    .info-item { display: flex; flex-direction: column; gap: 2px; }
    .label { font-size: 0.72rem; color: #6B7280; text-transform: uppercase; font-weight: 600; }
    .value { font-size: 0.9rem; }
    .commentaire { display: flex; gap: 8px; background: #F7F8FA; border-radius: 8px; padding: 0.75rem; margin-bottom: 1rem;
      mat-icon { color: #1B4D8C; flex-shrink: 0; } p { margin: 0; font-size: 0.85rem; color: #6B7280; } }
    .section-label { font-size: 0.75rem; font-weight: 600; color: #6B7280; text-transform: uppercase; }
    .chips { display: flex; flex-wrap: wrap; gap: 0.3rem; margin-top: 0.4rem; }
    .chip { background: rgba(27,77,140,0.08); color: #1B4D8C; border-radius: 999px; padding: 0.15rem 0.6rem; font-size: 0.8rem; }
    .cv-link { margin-top: 1rem; display: flex; align-items: center; gap: 6px; width: fit-content; }
  `]
})
export class CandidatDetailDialogComponent {
  constructor(
    public dialogRef: MatDialogRef<CandidatDetailDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: any
  ) {}
}