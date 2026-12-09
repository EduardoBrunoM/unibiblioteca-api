import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  ExemplarRequest,
  ExemplarResponse,
  FiltroExemplaresParams,
  FiltroObrasParams,
  ObraRequest,
  ObraResponse
} from '../models/acervo.models';
import { PaginaResponse } from '../models/common.models';

@Injectable({
  providedIn: 'root'
})
export class AcervoService {
  private readonly http = inject(HttpClient);

  pesquisarObras(filtros: FiltroObrasParams = {}): Observable<PaginaResponse<ObraResponse>> {
    let params = new HttpParams()
      .set('page', String(filtros.page ?? 0))
      .set('size', String(filtros.size ?? 20))
      .set('sort', filtros.sort ?? 'titulo,asc');

    if (filtros.titulo?.trim()) {
      params = params.set('titulo', filtros.titulo.trim());
    }
    if (filtros.autor?.trim()) {
      params = params.set('autor', filtros.autor.trim());
    }
    if (filtros.isbn?.trim()) {
      params = params.set('isbn', filtros.isbn.trim());
    }
    if (filtros.categoria?.trim()) {
      params = params.set('categoria', filtros.categoria.trim());
    }

    return this.http.get<PaginaResponse<ObraResponse>>('/api/obras', { params });
  }

  buscarObraPorId(idObra: number): Observable<ObraResponse> {
    return this.http.get<ObraResponse>(`/api/obras/${idObra}`);
  }

  cadastrarObra(dto: ObraRequest): Observable<ObraResponse> {
    return this.http.post<ObraResponse>('/api/obras', dto);
  }

  atualizarObra(idObra: number, dto: ObraRequest): Observable<ObraResponse> {
    return this.http.put<ObraResponse>(`/api/obras/${idObra}`, dto);
  }

  excluirObra(idObra: number): Observable<void> {
    return this.http.delete<void>(`/api/obras/${idObra}`);
  }

  listarExemplares(filtros: FiltroExemplaresParams = {}): Observable<PaginaResponse<ExemplarResponse>> {
    let params = new HttpParams()
      .set('page', String(filtros.page ?? 0))
      .set('size', String(filtros.size ?? 20));

    if (filtros.idObra !== undefined && filtros.idObra !== null) {
      params = params.set('idObra', String(filtros.idObra));
    }
    if (filtros.codigoEtiqueta?.trim()) {
      params = params.set('codigoEtiqueta', filtros.codigoEtiqueta.trim());
    }
    if (filtros.status) {
      params = params.set('status', filtros.status);
    }

    return this.http.get<PaginaResponse<ExemplarResponse>>('/api/exemplares', { params });
  }

  cadastrarExemplar(dto: ExemplarRequest): Observable<ExemplarResponse> {
    return this.http.post<ExemplarResponse>('/api/exemplares', dto);
  }

  atualizarExemplar(idExemplar: number, dto: ExemplarRequest): Observable<ExemplarResponse> {
    return this.http.put<ExemplarResponse>(`/api/exemplares/${idExemplar}`, dto);
  }

  excluirExemplar(idExemplar: number): Observable<void> {
    return this.http.delete<void>(`/api/exemplares/${idExemplar}`);
  }
}
