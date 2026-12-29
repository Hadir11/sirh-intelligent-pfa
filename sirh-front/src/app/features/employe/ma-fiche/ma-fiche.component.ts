import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { EmployeService } from '../../../core/services/employe.service';
import { EmployeDTO } from '../../../core/models/employe.model';

@Component({
  selector: 'app-ma-fiche',
  standalone: true,
  imports: [CommonModule, MatIconModule, MatProgressSpinnerModule, MatSnackBarModule],
  templateUrl: './ma-fiche.component.html',
  styleUrl: './ma-fiche.component.scss'
})
export class MaFicheComponent implements OnInit {

  employe: EmployeDTO | null = null;
  loading = true;

  constructor(
    private employeService: EmployeService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.employeService.getMonProfil().subscribe({
      next: data => { this.employe = data; this.loading = false; },
      error: () => {
        this.loading = false;
        this.snackBar.open('Impossible de charger votre fiche', 'Fermer', { duration: 4000 });
      }
    });
  }
}