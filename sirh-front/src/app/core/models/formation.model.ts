export interface FormationDTO {
  id: number;
  titre: string;
  dureeHeures: number | null;
  lieu: string | null;
  niveau: string | null;
  recommandeeParIA: boolean;
  competencesCiblees: string[];
}

export interface FormationCreateDTO {
  titre: string;
  dureeHeures?: number;
  lieu?: string;
  niveau?: string;
  competenceIds?: number[];
}

export interface FormationUpdateDTO {
  titre?: string;
  dureeHeures?: number;
  lieu?: string;
  niveau?: string;
  competenceIds?: number[];
}