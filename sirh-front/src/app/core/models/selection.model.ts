export type ReponseSelection = 'EN_ATTENTE' | 'ACCEPTE' | 'REFUSE' | 'EXPIRE';

export interface ClassementDTO {
  candidatureId: number;
  candidatId: number;
  candidatNomComplet: string;
  candidatEmail: string;
  rang: number;
  scoreNLP: number;
  scoreMoyenEntretiens: number;
  scoreNormalise: number;
  scoreFinal: number;
  reponse: ReponseSelection | null;
  selectionne: boolean;
  cvDisponible: boolean;
  dansListePrincipale: boolean;
}