export interface DepartementDTO {
  id: number;
  nom: string;
  service: string;
  nombreEmployes: number;
}

export interface DepartementCreateDTO {
  nom: string;
  service: string;
}

export interface DepartementUpdateDTO {
  nom?: string;
  service?: string;
}