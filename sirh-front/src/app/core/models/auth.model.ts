export interface LoginRequest {
  email: string;
  motDePasse: string;
}

export interface LoginResponse {
  token: string;
  email: string;
  role: string;
  utilisateurId: number;
}

export interface JwtPayload {
  sub: string;
  role: string;
  iat: number;
  exp: number;
}