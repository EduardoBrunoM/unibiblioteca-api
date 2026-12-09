export type RoleUsuario =
  | 'ROLE_ALUNO'
  | 'ROLE_PROFESSOR'
  | 'ROLE_FUNCIONARIO'
  | 'ROLE_ADMIN';

export type TipoUsuario = 'ALUNO' | 'PROFESSOR' | 'FUNCIONARIO' | 'ADMIN';

export type StatusConta = 'ATIVA' | 'BLOQUEADA' | 'INATIVA';

export interface LoginRequest {
  email: string;
  senha: string;
}

export interface TokenResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  idUsuario: number;
  nome: string;
  perfil: RoleUsuario;
}

export interface UsuarioResponse {
  idUsuario: number;
  nome: string;
  email: string;
  matricula: string;
  tipoUsuario: TipoUsuario;
  statusConta: StatusConta;
}

export interface SessaoUsuario {
  accessToken: string;
  tokenType: string;
  expiraEmEpochMs: number;
  idUsuario: number;
  nome: string;
  email: string | null;
  matricula: string | null;
  perfil: RoleUsuario;
}

export interface JwtPayloadClaims {
  sub?: string;
  exp?: number;
  iat?: number;
  idUsuario?: number;
  matricula?: string;
  nome?: string;
  roles?: string[];
}
