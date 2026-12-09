import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { finalize, forkJoin } from 'rxjs';
import { EmprestimoResponse, MultaResponse, ReservaResponse } from '../../core/models/circulacao.models';
import { ErroResposta } from '../../core/models/common.models';
import { HistoricoDebitosResponse } from '../../core/models/conta.models';
import { AuthService } from '../../core/services/auth.service';
import { CirculacaoService } from '../../core/services/circulacao.service';
import { ContaAdminService } from '../../core/services/conta-admin.service';
import { KpiCardComponent } from '../../shared/components/kpi-card/kpi-card.component';
import { StatusPillComponent } from '../../shared/components/status-pill/status-pill.component';

type AbaMinhaConta = 'emprestimos' | 'reservas' | 'historico' | 'multas';

@Component({
  selector: 'app-minha-conta',
  standalone: true,
  imports: [CommonModule, DatePipe, CurrencyPipe, KpiCardComponent, StatusPillComponent],
  templateUrl: './minha-conta.component.html',
  styleUrl: './minha-conta.component.css'
})
export class MinhaContaComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly authService = inject(AuthService);
  private readonly contaAdminService = inject(ContaAdminService);
  private readonly circulacaoService = inject(CirculacaoService);

  readonly abaAtiva = signal<AbaMinhaConta>('emprestimos');
  readonly carregando = signal<boolean>(true);
  readonly dadosConta = signal<HistoricoDebitosResponse | null>(null);
  readonly reservas = signal<ReservaResponse[]>([]);
  readonly renovandoId = signal<number | null>(null);
  readonly cancelandoReservaId = signal<number | null>(null);
  readonly mensagemSucesso = signal<string | null>(null);
  readonly mensagemErro = signal<string | null>(null);

  readonly emprestimosAtivos = computed<EmprestimoResponse[]>(
    () => this.dadosConta()?.emprestimosAtivos ?? []
  );
  readonly historicoEmprestimos = computed<EmprestimoResponse[]>(
    () => this.dadosConta()?.historicoEmprestimos ?? []
  );
  readonly multas = computed<MultaResponse[]>(() => this.dadosConta()?.multas ?? []);
  readonly totalMultasPendentes = computed<number>(
    () => this.dadosConta()?.totalMultasPendentes ?? 0
  );
  readonly possuiMultaPendente = computed<boolean>(() => this.totalMultasPendentes() > 0);
  readonly limiteObrasPerfil = computed<number>(() =>
    this.authService.possuiRole('ROLE_PROFESSOR') ? 5 : 3
  );
  readonly prazoDiasPerfil = computed<number>(() =>
    this.authService.possuiRole('ROLE_PROFESSOR') ? 30 : 14
  );

  ngOnInit(): void {
    const abaInicial = this.route.snapshot.data?.['abaInicial'] as AbaMinhaConta | undefined;
    if (abaInicial) {
      this.abaAtiva.set(abaInicial);
    }
    this.carregarDados();
  }

  selecionarAba(aba: AbaMinhaConta): void {
    this.abaAtiva.set(aba);
    this.mensagemSucesso.set(null);
    this.mensagemErro.set(null);
  }

  estaVencido(emp: EmprestimoResponse): boolean {
    if (emp.status === 'ATRASADO') {
      return true;
    }
    const hoje = new Date();
    hoje.setHours(0, 0, 0, 0);
    const prevista = new Date(emp.dataDevolucaoPrevista);
    return prevista.getTime() < hoje.getTime();
  }

  motivoBloqueioRenovacao(emp: EmprestimoResponse): string | null {
    if (emp.qtdRenovacoes >= 3) {
      return 'Limite de 3 renovações atingido';
    }
    if (this.estaVencido(emp)) {
      return 'Empréstimo em atraso (devolução no balcão)';
    }
    if (this.possuiMultaPendente()) {
      return 'Regularize multas pendentes para renovar';
    }
    return null;
  }

  renovar(emp: EmprestimoResponse): void {
    if (this.motivoBloqueioRenovacao(emp) || this.renovandoId() !== null) {
      return;
    }

    this.renovandoId.set(emp.idEmprestimo);
    this.mensagemSucesso.set(null);
    this.mensagemErro.set(null);

    this.circulacaoService
      .renovarEmprestimo(emp.idEmprestimo)
      .pipe(finalize(() => this.renovandoId.set(null)))
      .subscribe({
        next: (atualizado) => {
          this.mensagemSucesso.set(
            `Empréstimo de "${atualizado.tituloObra}" renovado (+7 dias). Nova devolução: ${atualizado.dataDevolucaoPrevista}.`
          );
          this.carregarDados();
        },
        error: (err: HttpErrorResponse) => {
          const corpo = err.error as Partial<ErroResposta> | null;
          this.mensagemErro.set(
            corpo?.mensagem || 'Não foi possível renovar este empréstimo online.'
          );
        }
      });
  }

  cancelarReserva(reserva: ReservaResponse): void {
    const idUsuario = this.authService.sessao()?.idUsuario;
    if (reserva.status !== 'ATIVA' || this.cancelandoReservaId() !== null) {
      return;
    }

    this.cancelandoReservaId.set(reserva.idReserva);
    this.mensagemSucesso.set(null);
    this.mensagemErro.set(null);

    this.circulacaoService
      .cancelarReserva(reserva.idReserva, idUsuario)
      .pipe(finalize(() => this.cancelandoReservaId.set(null)))
      .subscribe({
        next: () => {
          this.mensagemSucesso.set(`Reserva de "${reserva.tituloObra}" cancelada.`);
          this.carregarDados();
        },
        error: (err: HttpErrorResponse) => {
          const corpo = err.error as Partial<ErroResposta> | null;
          this.mensagemErro.set(corpo?.mensagem || 'Não foi possível cancelar a reserva.');
        }
      });
  }

  private carregarDados(): void {
    const idUsuario = this.authService.sessao()?.idUsuario;
    if (!idUsuario) {
      this.carregando.set(false);
      return;
    }

    this.carregando.set(true);
    forkJoin({
      conta: this.contaAdminService.obterHistoricoEDebitos(idUsuario),
      reservas: this.circulacaoService.listarReservas({ idUsuario, page: 0, size: 20 })
    })
      .pipe(finalize(() => this.carregando.set(false)))
      .subscribe({
        next: ({ conta, reservas }) => {
          this.dadosConta.set(conta);
          this.reservas.set(reservas.conteudo ?? []);
        },
        error: () => {
          this.mensagemErro.set('Não foi possível carregar os dados da sua conta.');
        }
      });
  }
}
