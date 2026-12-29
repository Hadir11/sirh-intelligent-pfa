export interface OffreEmploiDTO {
  id: number;
  titre: string;
  description: string | null;
  datePublication: string;
  dateExpiration: string | null;
  statut: 'OUVERTE' | 'CLOTUREE';
  genereeParIA: boolean;
  posteId: number | null;
  posteIntitule: string | null;
  recruteurId: number | null;
  recruteurNomComplet: string | null;
  nombreCandidatures: number;
  nombreCandidatsNecessaires?: number;
}

export interface OffreEmploiCreateDTO {
  titre: string;
  description?: string;
  datePublication: string;
  dateExpiration?: string;
  statut: 'OUVERTE' | 'CLOTUREE';
  posteId: number;
  recruteurId: number;
  nombreCandidatsNecessaires?: number;
}

export interface OffreEmploiUpdateDTO {
  titre?: string;
  description?: string;
  dateExpiration?: string;
  statut?: 'OUVERTE' | 'CLOTUREE';
  nombreCandidatsNecessaires?: number;
}