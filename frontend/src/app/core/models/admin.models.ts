import { StatusConta, TipoUsuario } from './auth.models';

export interface UsuarioRequest {
  nome: string;
  email: string;
  matricula: string;
  senha?: string;
  tipoUsuario: TipoUsuario;
  statusConta: StatusConta;
}

export interface ParametroCirculacaoRequest {
  taxaMultaDiaria: number;
  prazoDiasAluno: number;
  limiteObrasAluno: number;
  prazoDiasProfessor: number;
  limiteObrasProfessor: number;
  prazoRenovacaoDias: number;
  limiteMaxRenovacoes: number;
}

export interface ParametroCirculacaoResponse extends ParametroCirculacaoRequest {
  atualizadoEm?: string;
}

export interface FiltroUsuariosParams {
  nome?: string;
  matricula?: string;
  tipoUsuario?: TipoUsuario | '';
  statusConta?: StatusConta | '';
  page?: number;
  size?: number;
}

export interface FiltroRelatorioCirculacao {
  dataInicio: string;
  dataFim: string;
  formato: 'PDF' | 'CSV';
  categoria?: string;
}
