import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { AuthService } from '../../core/services/auth.service';

interface NavItem {
  icon: string;
  label: string;
  roles: string[];
  route?: string;
}

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive, RouterOutlet, MatIconModule, MatButtonModule],
  templateUrl: './main-layout.component.html',
  styleUrl: './main-layout.component.scss'
})
export class MainLayoutComponent {

  role: string;
  email: string;

  private readonly roleLabels: Record<string, string> = {
    ADMIN_RH: 'Administrateur RH',
    MANAGER: 'Manager',
    EMPLOYE: 'Employé',
    RECRUTEUR: 'Recruteur',
    CANDIDAT: 'Candidat'
  };
  isAdmin(): boolean {
    return this.role === 'ADMIN_RH';
  }

  private readonly allNavItems: NavItem[] = [
    { icon: 'dashboard', label: 'Tableau de bord', roles: ['ADMIN_RH', 'MANAGER', 'EMPLOYE', 'RECRUTEUR', 'CANDIDAT'], route: '/dashboard' },
    { icon: 'groups', label: 'Employés', roles: ['ADMIN_RH'], route: '/employes' },
    { icon: 'diversity_3', label: 'Équipes', roles: ['ADMIN_RH'], route: '/equipes' },
    { icon: 'apartment', label: 'Départements', roles: ['ADMIN_RH'], route: '/departements' },
    { icon: 'military_tech', label: 'Grades', roles: ['ADMIN_RH'], route: '/grades' },
    { icon: 'work_outline', label: 'Postes', roles: ['ADMIN_RH'], route: '/postes' },
    { icon: 'extension', label: 'Compétences', roles: ['ADMIN_RH'], route: '/competences' },
    { icon: 'insights', label: 'Analyse GPEC', roles: ['ADMIN_RH'], route: '/gpec' },
    { icon: 'supervisor_account', label: 'Mon équipe', roles: ['MANAGER'], route: '/mon-equipe' },
    
    { icon: 'school', label: 'Formations', roles: ['ADMIN_RH', 'MANAGER', 'EMPLOYE'], route: '/formations' },
    { icon: 'person', label: 'Ma fiche', roles: ['EMPLOYE', 'RECRUTEUR'], route: '/ma-fiche' },
    { icon: 'auto_awesome', label: 'Recommandations IA', roles: ['EMPLOYE'], route: '/recommandations' },
    { icon: 'chat', label: 'Chatbot RH', roles: ['EMPLOYE', 'MANAGER', 'RECRUTEUR', 'ADMIN_RH', 'CANDIDAT'], route: '/chatbot' },
    { icon: 'work', label: "Offres d'emploi", roles: ['RECRUTEUR', 'ADMIN_RH'], route: '/offres' },
    { icon: 'manage_search', label: 'Matching Global IA', roles: ['RECRUTEUR', 'ADMIN_RH'], route: '/matching-global' },
    { icon: 'description', label: 'Candidatures', roles: ['RECRUTEUR', 'ADMIN_RH'], route: '/candidatures' },
    { icon: 'event', label: 'Entretiens', roles: ['RECRUTEUR', 'ADMIN_RH'], route: '/entretiens' },
    { icon: 'work', label: 'Offres disponibles', roles: ['CANDIDAT'], route: '/offres-disponibles' },
    { icon: 'assignment_turned_in', label: 'Mes candidatures', roles: ['CANDIDAT'], route: '/mes-candidatures' },
  ];

  constructor(private authService: AuthService) {
    this.role = this.authService.getRole() ?? '';
    this.email = this.authService.getEmail() ?? '';
  }

  get roleLabel(): string {
    return this.roleLabels[this.role] ?? this.role;
  }

  get navItems(): NavItem[] {
    return this.allNavItems.filter(item => item.roles.includes(this.role));
  }

  logout(): void {
    this.authService.logout();
  }
}


