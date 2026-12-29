export interface GradeDTO {
  id: number;
  libelle: string;
  echelon: number;
  indice: number | null;
  valeurPoint: number | null;
  salaireBase: number | null;
  nombreEmployes: number;
}

export interface GradeCreateDTO {
  libelle: string;
  echelon: number;
  indice?: number | null;
  valeurPoint?: number | null;
  salaireBase?: number | null;
}

export interface GradeUpdateDTO {
  libelle?: string;
  echelon?: number;
  indice?: number | null;
  valeurPoint?: number | null;
  salaireBase?: number | null;
}