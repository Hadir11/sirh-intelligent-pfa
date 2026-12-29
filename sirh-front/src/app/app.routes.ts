import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';
import { adminGuard, recruteurGuard, candidatGuard } from './guards/role.guard';

export const routes: Routes = [

  // Redirection par défaut
  { path: '', redirectTo: 'accueil', pathMatch: 'full' },

  // Connexion
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/login/login.component')
        .then(m => m.LoginComponent)
  },

  // ── ROUTES PUBLIQUES (sans authentification) ─────────────────────
  {
    path: 'accueil',
    loadComponent: () =>
      import('./features/public/accueil/accueil.component')
        .then(m => m.AccueilComponent)
  },
  {
    path: 'postuler/:id',
    loadComponent: () =>
      import('./features/public/postuler/postuler.component')
        .then(m => m.PostulerComponent)
  },

  // ── ROUTES PROTÉGÉES ──────────────────────────────────────────────
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./layout/main-layout/main-layout.component')
        .then(m => m.MainLayoutComponent),
    children: [
      { path: 'chatbot', loadComponent: () => import('./features/chatbot/chatbot.component').then(m => m.ChatbotComponent) },
      { path: 'recommandations', loadComponent: () => import('./features/employe/recommandations/recommandations.component').then(m => m.RecommandationsComponent) },
      { path: 'formations', loadComponent: () => import('./features/formations/formation-list/formation-list.component').then(m => m.FormationListComponent) },
      { path: 'formations/nouveau', canActivate: [adminGuard], loadComponent: () => import('./features/formations/formation-form/formation-form.component').then(m => m.FormationFormComponent) },
      { path: 'formations/:id/modifier', canActivate: [adminGuard], loadComponent: () => import('./features/formations/formation-form/formation-form.component').then(m => m.FormationFormComponent) },
      { path: 'candidatures', canActivate: [recruteurGuard], loadComponent: () => import('./features/recrutement/candidatures/candidatures.component').then(m => m.CandidaturesComponent) },
      { path: 'matching-global', canActivate: [recruteurGuard], loadComponent: () => import('./features/recrutement/matching-global/matching-global.component').then(m => m.MatchingGlobalComponent) },
      { path: 'gpec', canActivate: [adminGuard], loadComponent: () => import('./features/gpec/gpec.component').then(m => m.GpecComponent) },
      { path: 'dashboard', loadComponent: () => import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent) },
      { path: 'ma-fiche', loadComponent: () => import('./features/employe/ma-fiche/ma-fiche.component').then(m => m.MaFicheComponent) },
      { path: 'mon-equipe', loadComponent: () => import('./features/manager/mon-equipe/mon-equipe.component').then(m => m.MonEquipeComponent) },
      { path: 'equipes', canActivate: [adminGuard], loadComponent: () => import('./features/admin/equipes/equipes.component').then(m => m.EquipesComponent) },
      // Employés
      { path: 'employes', loadComponent: () => import('./features/employes/employe-list/employe-list.component').then(m => m.EmployeListComponent) },
      { path: 'employes/nouveau', canActivate: [adminGuard], loadComponent: () => import('./features/employes/employe-form/employe-form.component').then(m => m.EmployeFormComponent) },
      { path: 'employes/:id/modifier', canActivate: [adminGuard], loadComponent: () => import('./features/employes/employe-form/employe-form.component').then(m => m.EmployeFormComponent) },

      // Départements
      { path: 'departements', canActivate: [adminGuard], loadComponent: () => import('./features/departements/departement-list/departement-list.component').then(m => m.DepartementListComponent) },
      { path: 'departements/nouveau', canActivate: [adminGuard], loadComponent: () => import('./features/departements/departement-form/departement-form.component').then(m => m.DepartementFormComponent) },
      { path: 'departements/:id/modifier', canActivate: [adminGuard], loadComponent: () => import('./features/departements/departement-form/departement-form.component').then(m => m.DepartementFormComponent) },

      // Grades
      { path: 'grades', canActivate: [adminGuard], loadComponent: () => import('./features/grades/grade-list/grade-list.component').then(m => m.GradeListComponent) },
      { path: 'grades/nouveau', canActivate: [adminGuard], loadComponent: () => import('./features/grades/grade-form/grade-form.component').then(m => m.GradeFormComponent) },
      { path: 'grades/:id/modifier', canActivate: [adminGuard], loadComponent: () => import('./features/grades/grade-form/grade-form.component').then(m => m.GradeFormComponent) },

      // Postes
      { path: 'postes', canActivate: [adminGuard], loadComponent: () => import('./features/postes/poste-list/poste-list.component').then(m => m.PosteListComponent) },
      { path: 'postes/nouveau', canActivate: [adminGuard], loadComponent: () => import('./features/postes/poste-form/poste-form.component').then(m => m.PosteFormComponent) },
      { path: 'postes/:id/modifier', canActivate: [adminGuard], loadComponent: () => import('./features/postes/poste-form/poste-form.component').then(m => m.PosteFormComponent) },

      // Compétences
      { path: 'competences', canActivate: [adminGuard], loadComponent: () => import('./features/competences/competence-list/competence-list.component').then(m => m.CompetenceListComponent) },
      { path: 'competences/nouveau', canActivate: [adminGuard], loadComponent: () => import('./features/competences/competence-form/competence-form.component').then(m => m.CompetenceFormComponent) },
      { path: 'competences/:id/modifier', canActivate: [adminGuard], loadComponent: () => import('./features/competences/competence-form/competence-form.component').then(m => m.CompetenceFormComponent) },

      // ── RECRUTEMENT ─────────────────────────────────────────

      { 
        path: 'entretiens',
        canActivate: [recruteurGuard],
        loadComponent: () => import('./features/recrutement/entretiens/entretien-list/entretien-list.component')
          .then(m => m.EntretienListComponent)
      },

      { path: 'offres', loadComponent: () => import('./features/recrutement/offres/offre-list/offre-list.component').then(m => m.OffreListComponent) },
      { path: 'offres/nouveau', canActivate: [recruteurGuard], loadComponent: () => import('./features/recrutement/offres/offre-form/offre-form.component').then(m => m.OffreFormComponent) },
      { path: 'offres/:id', loadComponent: () => import('./features/recrutement/offres/offre-detail/offre-detail.component').then(m => m.OffreDetailComponent) },
      { path: 'offres/:id/modifier', canActivate: [recruteurGuard], loadComponent: () => import('./features/recrutement/offres/offre-form/offre-form.component').then(m => m.OffreFormComponent) },

      // ── ESPACE CANDIDAT ──────────────────────────────────────
      { path: 'offres-disponibles', canActivate: [candidatGuard], loadComponent: () => import('./features/candidat/offres-disponibles.component').then(m => m.OffresDisponiblesComponent) },
      { path: 'mes-candidatures', canActivate: [candidatGuard], loadComponent: () => import('./features/candidat/mes-candidatures.component').then(m => m.MesCandidaturesComponent) },

    ]
  },

  // Route inconnue
  { path: '**', redirectTo: 'login' }

];