import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  FiltroRelatorioCirculacao,
  FiltroUsuariosParams,
  ParametroCirculacaoRequest,
  ParametroCirculacaoResponse,
  UsuarioRequest
} from '../models/admin.models';
import { UsuarioResponse } from '../models/auth.models';
import { PaginaResponse } from '../models/common.models';
import {
  HistoricoDebitosResponse,
  SugestaoAquisicaoRequest,
  SugestaoAquisicaoResponse
} from '../models/conta.models';

@Injectable({
  providedIn: 'root'
})
export class ContaAdminService {
  private readonly http = inject(HttpClient);

  obterHistoricoEDebitos(idUsuario: number): Observable<HistoricoDebitosResponse> {
    return this.http.get<HistoricoDebitosResponse>(
      `/api/usuarios/${idUsuario}/historico-debitos`
    );
  }

  enviarSugestao(dto: SugestaoAquisicaoRequest): Observable<SugestaoAquisicaoResponse> {
    return this.http.post<SugestaoAquisicaoResponse>('/api/sugestoes-aquisicao', dto);
  }

  listarSugestoes(
    idProfessor?: number,
    page = 0,
    size = 20
  ): Observable<PaginaResponse<SugestaoAquisicaoResponse>> {
    let params = new HttpParams().set('page', String(page)).set('size', String(size));
    if (idProfessor) {
      params = params.set('idProfessor', String(idProfessor));
    }
    return this.http.get<PaginaResponse<SugestaoAquisicaoResponse>>('/api/sugestoes-aquisicao', {
      params
    });
  }

  listarUsuarios(filtros: FiltroUsuariosParams = {}): Observable<PaginaResponse<UsuarioResponse>> {
    let params = new HttpParams()
      .set('page', String(filtros.page ?? 0))
      .set('size', String(filtros.size ?? 20));
    if (filtros.nome?.trim()) params = params.set('nome', filtros.nome.trim());
    if (filtros.matricula?.trim()) params = params.set('matricula', filtros.matricula.trim());
    if (filtros.tipoUsuario) params = params.set('tipoUsuario', filtros.tipoUsuario);
    if (filtros.statusConta) params = params.set('statusConta', filtros.statusConta);
    return this.http.get<PaginaResponse<UsuarioResponse>>('/api/usuarios', { params });
  }

  cadastrarUsuario(dto: UsuarioRequest): Observable<UsuarioResponse> {
    return this.http.post<UsuarioResponse>('/api/usuarios', dto);
  }

  atualizarUsuario(idUsuario: number, dto: UsuarioRequest): Observable<UsuarioResponse> {
    return this.http.put<UsuarioResponse>(`/api/usuarios/${idUsuario}`, dto);
  }

  excluirUsuario(idUsuario: number): Observable<void> {
    return this.http.delete<void>(`/api/usuarios/${idUsuario}`);
  }

  obterParametros(): Observable<ParametroCirculacaoResponse> {
    return this.http.get<ParametroCirculacaoResponse>('/api/parametros');
  }

  atualizarParametros(dto: ParametroCirculacaoRequest): Observable<ParametroCirculacaoResponse> {
    return this.http.put<ParametroCirculacaoResponse>('/api/parametros', dto);
  }

  exportarRelatorio(filtro: FiltroRelatorioCirculacao): Observable<Blob> {
    let params = new HttpParams()
      .set('dataInicio', filtro.dataInicio)
      .set('dataFim', filtro.dataFim)
      .set('formato', filtro.formato);
    if (filtro.categoria?.trim()) {
      params = params.set('categoria', filtro.categoria.trim());
    }
    return this.http.get('/api/relatorios/circulacao', {
      params,
      responseType: 'blob'
    });
  }
}
