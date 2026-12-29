export interface EmployeDTO {
  id: number;
  matricule: string;
  nom: string;
  prenom: string;
  dateNaissance: string | null;
  dateEmbauche: string | null;
  telephone: string | null;
  adresse: string | null;
  situationFamiliale: string | null;
  photo: string | null;
  utilisateurId: number | null;
  email: string | null;
  role: string | null;
  departementId: number | null;
  departementNom: string | null;
  posteId: number | null;
  posteIntitule: string | null;
  gradeId: number | null;
  gradeLibelle: string | null;
  gradeEchelon: number | null;
  competences: string[];
  equipeId: number | null;
  equipeNom: string | null;
}

export interface EmployeCreateDTO {
  matricule: string;
  nom: string;
  prenom: string;
  dateNaissance?: string | null;
  dateEmbauche?: string | null;
  telephone?: string | null;
  adresse?: string | null;
  situationFamiliale?: string | null;
  utilisateurId: number;
  departementId?: number | null;
  posteId?: number | null;
  gradeId?: number | null;
  competenceIds?: number[];
}

export interface EmployeUpdateDTO {
  nom?: string;
  prenom?: string;
  dateNaissance?: string | null;
  telephone?: string | null;
  adresse?: string | null;
  situationFamiliale?: string | null;
  departementId?: number | null;
  posteId?: number | null;
  gradeId?: number | null;
  equipeId?: number | null;
  competenceIds?: number[];
}