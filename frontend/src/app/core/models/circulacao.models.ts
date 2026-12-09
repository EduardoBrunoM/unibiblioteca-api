export type StatusEmprestimo = 'ATIVO' | 'ATRASADO' | 'CONCLUIDO';
export type StatusReserva = 'ATIVA' | 'ATENDIDA' | 'CANCELADA' | 'EXPIRADA';
export type StatusPagamento = 'PENDENTE' | 'PAGA';

export interface ReservaRequest {
  idUsuario: number;
  idObra: number;
}

export interface ReservaResponse {
  idReserva: number;
  idUsuario: number;
  nomeUsuario: string;
  matriculaUsuario: string;
  idObra: number;
  tituloObra: string;
  dataReserva: string;
  posicaoFila: number;
  status: StatusReserva;
}

export interface EmprestimoRequest {
  matriculaUsuario: string;
  codigoEtiqueta: string;
}

export interface DevolucaoBalcaoRequest {
  codigoEtiqueta: string;
}

export interface MultaResponse {
  idMulta: number;
  idEmprestimo: number;
  idUsuario: number;
  nomeUsuario: string;
  matriculaUsuario: string;
  tituloObra: string;
  valor: number;
  dataGeracao: string;
  dataPagamento: string | null;
  statusPagamento: StatusPagamento;
}

export interface EmprestimoResponse {
  idEmprestimo: number;
  idUsuario: number;
  nomeUsuario: string;
  matriculaUsuario: string;
  idExemplar: number;
  codigoEtiqueta: string;
  idObra: number;
  tituloObra: string;
  dataEmprestimo: string;
  dataDevolucaoPrevista: string;
  dataDevolucaoEfetiva: string | null;
  qtdRenovacoes: number;
  status: StatusEmprestimo;
  multa: MultaResponse | null;
}

export interface NotificacaoAtrasoResponse {
  totalAtrasadosIdentificados?: number;
  totalNotificacoesEnviadas?: number;
  mensagem?: string;
}

export interface FiltroReservasParams {
  idUsuario?: number;
  idObra?: number;
  status?: StatusReserva | '';
  page?: number;
  size?: number;
}

export interface FiltroEmprestimosParams {
  matricula?: string;
  codigoEtiqueta?: string;
  status?: StatusEmprestimo | '';
  page?: number;
  size?: number;
}

export interface FiltroMultasParams {
  idUsuario?: number;
  matricula?: string;
  statusPagamento?: StatusPagamento | '';
  page?: number;
  size?: number;
}
