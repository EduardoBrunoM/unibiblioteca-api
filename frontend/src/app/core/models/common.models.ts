export interface PaginaResponse<T> {
  conteudo: T[];
  paginaAtual: number;
  tamanhoPagina: number;
  totalElementos: number;
  totalPaginas: number;
  ultima: boolean;
}

export interface CampoInvalidoErro {
  campo: string;
  mensagem: string;
}

export interface ErroResposta {
  timestamp?: string;
  status: number;
  erro?: string;
  mensagem: string;
  caminho?: string;
  camposInvalidos?: CampoInvalidoErro[];
}
