export interface PostulerDTO {
  nom: string;
  prenom: string;
  email: string;
  telephone?: string;
  offreId: number;
  situationFamiliale?: string;
  anneesExperience?: number;
}

export interface PostulerResponseDTO {
  candidatureId: number;
  message: string;
  candidatEmail: string;
  compteCreee: boolean;
  motDePasseTemporaire?: string;
}