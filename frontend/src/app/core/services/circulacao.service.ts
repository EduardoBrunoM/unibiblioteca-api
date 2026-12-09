import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  DevolucaoBalcaoRequest,
  EmprestimoRequest,
  EmprestimoResponse,
  FiltroEmprestimosParams,
  FiltroMultasParams,
  FiltroReservasParams,
  MultaResponse,
  NotificacaoAtrasoResponse,
  ReservaRequest,
  ReservaResponse
} from '../models/circulacao.models';
import { PaginaResponse } from '../models/common.models';

@Injectable({
  providedIn: 'root'
})
export class CirculacaoService {
  private readonly http = inject(HttpClient);

  solicitarReserva(payload: ReservaRequest): Observable<ReservaResponse> {
    return this.http.post<ReservaResponse>('/api/reservas', payload);
  }

  listarReservas(filtros: FiltroReservasParams = {}): Observable<PaginaResponse<ReservaResponse>> {
    let params = new HttpParams()
      .set('page', String(filtros.page ?? 0))
      .set('size', String(filtros.size ?? 20));

    if (filtros.idUsuario) {
      params = params.set('idUsuario', String(filtros.idUsuario));
    }
    if (filtros.idObra) {
      params = params.set('idObra', String(filtros.idObra));
    }
    if (filtros.status) {
      params = params.set('status', filtros.status);
    }

    return this.http.get<PaginaResponse<ReservaResponse>>('/api/reservas', { params });
  }

  cancelarReserva(idReserva: number, idUsuario?: number): Observable<ReservaResponse> {
    let params = new HttpParams();
    if (idUsuario) {
      params = params.set('idUsuario', String(idUsuario));
    }
    return this.http.patch<ReservaResponse>(`/api/reservas/${idReserva}/cancelar`, null, {
      params
    });
  }

  registrarEmprestimoBalcao(payload: EmprestimoRequest): Observable<EmprestimoResponse> {
    return this.http.post<EmprestimoResponse>('/api/emprestimos/balcao', payload);
  }

  renovarEmprestimo(idEmprestimo: number): Observable<EmprestimoResponse> {
    return this.http.patch<EmprestimoResponse>(`/api/emprestimos/${idEmprestimo}/renovar`, null);
  }

  devolverPorId(idEmprestimo: number): Observable<EmprestimoResponse> {
    return this.http.patch<EmprestimoResponse>(`/api/emprestimos/${idEmprestimo}/devolver`, null);
  }

  devolverPorEtiqueta(codigoEtiqueta: string): Observable<EmprestimoResponse> {
    const payload: DevolucaoBalcaoRequest = { codigoEtiqueta: codigoEtiqueta.trim() };
    return this.http.post<EmprestimoResponse>('/api/emprestimos/devolucao-balcao', payload);
  }

  notificarAtrasos(): Observable<NotificacaoAtrasoResponse> {
    return this.http.post<NotificacaoAtrasoResponse>('/api/emprestimos/notificar-atrasos', null);
  }

  listarEmprestimos(
    filtros: FiltroEmprestimosParams = {}
  ): Observable<PaginaResponse<EmprestimoResponse>> {
    let params = new HttpParams()
      .set('page', String(filtros.page ?? 0))
      .set('size', String(filtros.size ?? 20));

    if (filtros.matricula?.trim()) {
      params = params.set('matricula', filtros.matricula.trim());
    }
    if (filtros.codigoEtiqueta?.trim()) {
      params = params.set('codigoEtiqueta', filtros.codigoEtiqueta.trim());
    }
    if (filtros.status) {
      params = params.set('status', filtros.status);
    }

    return this.http.get<PaginaResponse<EmprestimoResponse>>('/api/emprestimos', { params });
  }

  listarMultas(filtros: FiltroMultasParams = {}): Observable<PaginaResponse<MultaResponse>> {
    let params = new HttpParams()
      .set('page', String(filtros.page ?? 0))
      .set('size', String(filtros.size ?? 20));

    if (filtros.idUsuario) {
      params = params.set('idUsuario', String(filtros.idUsuario));
    }
    if (filtros.matricula?.trim()) {
      params = params.set('matricula', filtros.matricula.trim());
    }
    if (filtros.statusPagamento) {
      params = params.set('statusPagamento', filtros.statusPagamento);
    }

    return this.http.get<PaginaResponse<MultaResponse>>('/api/multas', { params });
  }

  baixarMulta(idMulta: number): Observable<MultaResponse> {
    return this.http.patch<MultaResponse>(`/api/multas/${idMulta}/baixar`, null);
  }
}
