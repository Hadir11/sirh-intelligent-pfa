export interface EquipeDTO {
  id: number;
  nom: string;
  description: string | null;
  departementId: number;
  departementNom: string;
  managerId: number | null;
  managerNomComplet: string | null;
  nombreMembres: number;
}

export interface EquipeCreateDTO {
  nom: string;
  description?: string;
  departementId: number;
  managerId?: number | null;
}

export interface EquipeUpdateDTO {
  nom?: string;
  description?: string;
  managerId?: number | null;
}