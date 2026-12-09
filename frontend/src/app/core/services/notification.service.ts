import { Injectable, signal } from '@angular/core';

export type TipoNotificacao = 'success' | 'info' | 'warning' | 'error';

export interface NotificacaoToast {
  id: number;
  tipo: TipoNotificacao;
  titulo: string;
  mensagem: string;
}

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private sequencia = 0;
  private readonly listaSignal = signal<NotificacaoToast[]>([]);

  readonly notificacoes = this.listaSignal.asReadonly();

  exibir(tipo: TipoNotificacao, titulo: string, mensagem: string, duracaoMs = 5500): void {
    const id = ++this.sequencia;
    this.listaSignal.update((atual) => [...atual, { id, tipo, titulo, mensagem }]);

    if (duracaoMs > 0) {
      setTimeout(() => this.remover(id), duracaoMs);
    }
  }

  sucesso(mensagem: string, titulo = 'Sucesso'): void {
    this.exibir('success', titulo, mensagem);
  }

  aviso(mensagem: string, titulo = 'Atenção'): void {
    this.exibir('warning', titulo, mensagem);
  }

  erro(mensagem: string, titulo = 'Erro na operação'): void {
    this.exibir('error', titulo, mensagem, 7000);
  }

  remover(id: number): void {
    this.listaSignal.update((atual) => atual.filter((item) => item.id !== id));
  }
}
