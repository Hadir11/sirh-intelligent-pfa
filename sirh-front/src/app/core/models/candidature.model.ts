export type StatutCandidature = 'EN_ATTENTE' | 'VALIDEE' | 'REJETEE';

export interface CandidatureDTO {
  id: number;
  dateSoumission: string;
  statut: StatutCandidature;
  scoreMatchingNLP: number | null;
  surqualifie: boolean;
  commentaireIA: string | null;
  offreId: number | null;
  offreTitre: string | null;
  candidatId: number | null;
  candidatNomComplet: string | null;
  candidatEmail: string | null;
  candidatCvDisponible: boolean;
  nombreEntretiens: number;
  viaMatchingIA?: boolean;
  candidatSituationFamiliale?: string | null;
  candidatAnneesExperience?: number | null;
  candidatPhotoDisponible?: boolean;
}

export interface CandidatureCreateDTO {
  offreId: number;
  candidatId: number;
  
}