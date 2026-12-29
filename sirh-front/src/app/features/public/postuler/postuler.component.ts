import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { PublicService } from '../../../core/services/public.service';
import { AuthService } from '../../../core/services/auth.service';
import { CandidatService } from '../../../core/services/candidat.service';
import { OffreEmploiDTO } from '../../../core/models/offre.model';

@Component({
  selector: 'app-postuler',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatSelectModule,
  ],
  templateUrl: './postuler.component.html',
  styleUrl: './postuler.component.scss'
})
export class PostulerComponent implements OnInit {

  offre: OffreEmploiDTO | null = null;
  loadingOffre = true;
  sending = false;
  submitted = false;
  errorMessage = '';
  messageSucces = '';
  candidatEmail = '';
  motDePasseTemporaire: string | null = null;
  mdpCopie = false;

  cvFile: File | null = null;
  cvError = '';

  photoFile: File | null = null;
  photoError = '';

  infoForm!: FormGroup;
  estCandidatConnecte = false;

  constructor(
    private route: ActivatedRoute,
    private fb: FormBuilder,
    private publicService: PublicService,
    private authService: AuthService,
    private candidatService: CandidatService
  ) {}

  ngOnInit(): void {
    const offreId = Number(this.route.snapshot.paramMap.get('id'));

    this.infoForm = this.fb.group({
      nom: ['', Validators.required],
      prenom: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      telephone: [''],
      situationFamiliale: [''],
      anneesExperience: [0, [Validators.required, Validators.min(0)]]
    });

    this.estCandidatConnecte = this.authService.hasRole('CANDIDAT');
    if (this.estCandidatConnecte) {
      this.candidatService.getMonProfil().subscribe({
        next: p => {
          this.infoForm.patchValue({
            nom: p.nom,
            prenom: p.prenom,
            email: p.email,
            telephone: p.telephone ?? '',
            situationFamiliale: p.situationFamiliale ?? '',
            anneesExperience: p.anneesExperience ?? 0
          });
        },
        error: () => {
          this.infoForm.patchValue({ email: this.authService.getEmail() ?? '' });
        }
      });
    }

    this.publicService.getOffreById(offreId).subscribe({
      next: o => {
        this.offre = o;
        this.loadingOffre = false;
      },
      error: () => {
        this.loadingOffre = false;
        this.errorMessage = 'Offre introuvable.';
      }
    });
  }

  onCvSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.cvError = '';

    if (input.files && input.files[0]) {
      const file = input.files[0];

      if (!file.name.toLowerCase().endsWith('.pdf')) {
        this.cvError = 'Seuls les fichiers PDF sont acceptés.';
        this.cvFile = null;
        return;
      }

      if (file.size > 10 * 1024 * 1024) {
        this.cvError = 'Le fichier ne doit pas dépasser 10 Mo.';
        this.cvFile = null;
        return;
      }

      this.cvFile = file;
    }
  }

  onPhotoSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.photoError = '';

    if (input.files && input.files[0]) {
      const file = input.files[0];

      if (!file.type.startsWith('image/')) {
        this.photoError = 'Le fichier doit être une image.';
        this.photoFile = null;
        return;
      }

      this.photoFile = file;
    }
  }

  onSubmit(): void {
    if (this.infoForm.invalid) {
      this.infoForm.markAllAsTouched();
      return;
    }

    if (!this.cvFile) {
      this.cvError = 'Le CV est obligatoire.';
      return;
    }

    if (!this.offre) {
      return;
    }

    this.sending = true;
    this.errorMessage = '';

    const formData = new FormData();

    const dto = {
      ...this.infoForm.value,
      offreId: this.offre.id
    };

    formData.append(
      'data',
      new Blob([JSON.stringify(dto)], { type: 'application/json' })
    );

    formData.append('cv', this.cvFile);

    if (this.photoFile) {
      formData.append('photo', this.photoFile);
    }

    this.publicService.postuler(formData).subscribe({
      next: res => {
        this.submitted = true;
        this.sending = false;
        this.messageSucces = res.message;
        this.candidatEmail = res.candidatEmail;
        this.motDePasseTemporaire = res.motDePasseTemporaire ?? null;
      },
      error: err => {
        this.sending = false;
        this.errorMessage =
          err.error?.message ??
          err.error ??
          'Erreur lors de la soumission.';
      }
    });
  }

  copierMotDePasse(): void {
    if (!this.motDePasseTemporaire) return;
    navigator.clipboard.writeText(this.motDePasseTemporaire).then(() => {
      this.mdpCopie = true;
      setTimeout(() => (this.mdpCopie = false), 2500);
    }).catch(() => {});
  }
}