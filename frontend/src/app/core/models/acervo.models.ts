export type StatusExemplar = 'DISPONIVEL' | 'EMPRESTADO' | 'RESERVADO' | 'INDISPONIVEL';

export interface ObraRequest {
  titulo: string;
  autor: string;
  isbn: string;
  editora: string;
  categoria: string;
}

export interface ObraResponse {
  idObra: number;
  titulo: string;
  autor: string;
  isbn: string;
  editora: string;
  categoria: string;
  totalExemplares: number;
  exemplaresDisponiveis: number;
}

export interface ExemplarRequest {
  codigoEtiqueta: string;
  status: StatusExemplar;
  idObra: number;
}

export interface ExemplarResponse {
  idExemplar: number;
  codigoEtiqueta: string;
  status: StatusExemplar;
  idObra: number;
  tituloObra: string;
  isbnObra: string;
}

export interface FiltroObrasParams {
  titulo?: string;
  autor?: string;
  isbn?: string;
  categoria?: string;
  page?: number;
  size?: number;
  sort?: string;
}

export interface FiltroExemplaresParams {
  idObra?: number;
  codigoEtiqueta?: string;
  status?: StatusExemplar | '';
  page?: number;
  size?: number;
}
