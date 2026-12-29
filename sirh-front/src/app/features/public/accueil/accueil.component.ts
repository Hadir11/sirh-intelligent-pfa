import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { PublicService } from '../../../core/services/public.service';
import { OffreEmploiDTO } from '../../../core/models/offre.model';

@Component({
  selector: 'app-accueil',
  standalone: true,
  imports: [CommonModule, RouterLink, MatIconModule, MatButtonModule, MatProgressSpinnerModule],
  templateUrl: './accueil.component.html',
  styleUrl: './accueil.component.scss'
})
export class AccueilComponent implements OnInit {
  offres: OffreEmploiDTO[] = [];
  loading = true;

  constructor(private publicService: PublicService, private router: Router) {}

  ngOnInit(): void {
    this.publicService.getOffresOuvertes().subscribe({
      next: data => { this.offres = data; this.loading = false; },
      error: () => this.loading = false
    });
  }

  postuler(offre: OffreEmploiDTO): void {
    this.router.navigate(['/postuler', offre.id]);
  }
}