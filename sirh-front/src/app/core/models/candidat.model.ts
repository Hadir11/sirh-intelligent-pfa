export interface CandidatDTO {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  telephone: string | null;
  datePostulation: string | null;
  cvPath: string | null;
  cvDisponible: boolean;
  utilisateurId: number | null;
  competences: string[];
  situationFamiliale?: string | null;
  anneesExperience?: number | null;
  photoPath?: string | null;
  photoDisponible?: boolean;
}

export interface CandidatCreateDTO {
  nom: string;
  prenom: string;
  email: string;
  telephone?: string;
  datePostulation?: string;
  utilisateurId: number;
}