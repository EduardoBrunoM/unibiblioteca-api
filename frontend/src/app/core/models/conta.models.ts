import { UsuarioResponse } from './auth.models';
import { EmprestimoResponse, MultaResponse } from './circulacao.models';

export type StatusSugestao = 'PENDENTE' | 'APROVADA' | 'REJEITADA';

export interface HistoricoDebitosResponse {
  usuario: UsuarioResponse;
  emprestimosAtivos: EmprestimoResponse[];
  historicoEmprestimos: EmprestimoResponse[];
  multas: MultaResponse[];
  totalMultasPendentes: number;
}

export interface SugestaoAquisicaoRequest {
  titulo: string;
  autor: string;
  editora: string;
  edicao: string;
  disciplina: string;
}

export interface SugestaoAquisicaoResponse {
  idSugestao: number;
  idProfessor: number;
  nomeProfessor: string;
  titulo: string;
  autor: string;
  editora: string;
  edicao: string;
  disciplina: string;
  status: StatusSugestao;
  dataSugestao: string;
}
