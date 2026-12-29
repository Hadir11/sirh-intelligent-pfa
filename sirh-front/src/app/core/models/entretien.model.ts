export type TypeEntretien = 'RH' | 'TECHNIQUE';
export type StatutEntretien = 'PLANIFIE' | 'TERMINE';

export interface EntretienDTO {
  id: number;
  dateHeure: string;
  lieu: string | null;
  type: TypeEntretien;
  statut: StatutEntretien;
  noteGlobale: number | null;
  candidatureId: number;
  candidatNomComplet: string | null;
  offreTitre: string | null;
}

export interface EntretienCreateDTO {
  candidatureId: number;
  dateHeure: string;
  lieu?: string;
  type: TypeEntretien;
}

export interface EntretienUpdateDTO {
  dateHeure?: string;
  lieu?: string;
  statut?: StatutEntretien;
  noteGlobale?: number;
}