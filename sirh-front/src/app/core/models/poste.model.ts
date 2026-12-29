export interface PosteDTO {
  id: number;
  intitule: string;
  niveau: string | null;
  typeContrat: string | null;
  statut: 'OUVERT' | 'FERME';
  departementId: number | null;
  departementNom: string | null;
  competences: string[];
  nombreEmployes: number;
  
}

export interface PosteCreateDTO {
  intitule: string;
  niveau?: string | null;
  typeContrat?: string | null;
  statut: 'OUVERT' | 'FERME';
  departementId: number;
  competenceIds?: number[];
  
}

export interface PosteUpdateDTO {
  intitule?: string;
  niveau?: string | null;
  typeContrat?: string | null;
  statut?: 'OUVERT' | 'FERME';
  departementId?: number;
  competenceIds?: number[];nombreCandidatsNecessaires?: number;
}