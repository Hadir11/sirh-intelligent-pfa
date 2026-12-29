export type TypeCompetence = 'TECHNIQUE' | 'FONCTIONNELLE' | 'LINGUISTIQUE';
export type SourceCompetence = 'CV' | 'MANUELLE';

export interface CompetenceDTO {
  id: number;
  libelle: string;
  type: TypeCompetence;
  source: SourceCompetence;
  nombreEmployes: number;
  nombrePostes: number;
}

export interface CompetenceCreateDTO {
  libelle: string;
  type: TypeCompetence;
}

export interface CompetenceUpdateDTO {
  libelle?: string;
  type?: TypeCompetence;
}