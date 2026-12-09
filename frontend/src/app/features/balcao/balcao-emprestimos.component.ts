import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { EmprestimoResponse, MultaResponse } from '../../core/models/circulacao.models';
import { ErroResposta } from '../../core/models/common.models';
import { CirculacaoService } from '../../core/services/circulacao.service';
import { StatusPillComponent } from '../../shared/components/status-pill/status-pill.component';

type AbaBalcao = 'retirada' | 'devolucao' | 'multas';

@Component({
  selector: 'app-balcao-emprestimos',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, DatePipe, CurrencyPipe, StatusPillComponent],
  templateUrl: './balcao-emprestimos.component.html',
  styleUrl: './balcao-emprestimos.component.css'
})
export class BalcaoEmprestimosComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly circulacaoService = inject(CirculacaoService);

  readonly abaAtiva = signal<AbaBalcao>('retirada');
  readonly processando = signal<boolean>(false);
  readonly notificandoAtrasos = signal<boolean>(false);
  readonly baixandoMultaId = signal<number | null>(null);

  readonly comprovanteEmprestimo = signal<EmprestimoResponse | null>(null);
  readonly resultadoDevolucao = signal<EmprestimoResponse | null>(null);
  readonly emprestimosAtivos = signal<EmprestimoResponse[]>([]);
  readonly multas = signal<MultaResponse[]>([]);

  readonly mensagemSucesso = signal<string | null>(null);
  readonly mensagemErro = signal<string | null>(null);

  readonly formEmprestimo = this.fb.nonNullable.group({
    matriculaUsuario: ['', Validators.required],
    codigoEtiqueta: ['', Validators.required]
  });

  readonly formDevolucao = this.fb.nonNullable.group({
    codigoEtiqueta: ['', Validators.required]
  });

  ngOnInit(): void {
    this.carregarListasOperacionais();
  }

  selecionarAba(aba: AbaBalcao): void {
    this.abaAtiva.set(aba);
    this.mensagemSucesso.set(null);
    this.mensagemErro.set(null);
  }

  registrarEmprestimo(): void {
    if (this.formEmprestimo.invalid || this.processando()) {
      this.formEmprestimo.markAllAsTouched();
      return;
    }

    this.processando.set(true);
    this.mensagemSucesso.set(null);
    this.mensagemErro.set(null);
    this.comprovanteEmprestimo.set(null);

    const { matriculaUsuario, codigoEtiqueta } = this.formEmprestimo.getRawValue();

    this.circulacaoService
      .registrarEmprestimoBalcao({
        matriculaUsuario: matriculaUsuario.trim(),
        codigoEtiqueta: codigoEtiqueta.trim()
      })
      .pipe(finalize(() => this.processando.set(false)))
      .subscribe({
        next: (emp) => {
          this.comprovanteEmprestimo.set(emp);
          this.mensagemSucesso.set(
            `Empréstimo registrado para ${emp.nomeUsuario} (${emp.codigoEtiqueta}).`
          );
          this.formEmprestimo.reset();
          this.carregarListasOperacionais();
        },
        error: (err: HttpErrorResponse) => {
          const corpo = err.error as Partial<ErroResposta> | null;
          this.mensagemErro.set(
            corpo?.mensagem || 'Não foi possível registrar o empréstimo no balcão.'
          );
        }
      });
  }

  registrarDevolucaoPorEtiqueta(): void {
    if (this.formDevolucao.invalid || this.processando()) {
      this.formDevolucao.markAllAsTouched();
      return;
    }

    this.processando.set(true);
    this.mensagemSucesso.set(null);
    this.mensagemErro.set(null);
    this.resultadoDevolucao.set(null);

    const { codigoEtiqueta } = this.formDevolucao.getRawValue();

    this.circulacaoService
      .devolverPorEtiqueta(codigoEtiqueta)
      .pipe(finalize(() => this.processando.set(false)))
      .subscribe({
        next: (emp) => {
          this.resultadoDevolucao.set(emp);
          this.mensagemSucesso.set(`Devolução de "${emp.tituloObra}" registrada.`);
          this.formDevolucao.reset();
          this.carregarListasOperacionais();
        },
        error: (err: HttpErrorResponse) => {
          const corpo = err.error as Partial<ErroResposta> | null;
          this.mensagemErro.set(corpo?.mensagem || 'Não foi possível registrar a devolução.');
        }
      });
  }

  devolverPelaLista(emp: EmprestimoResponse): void {
    if (this.processando()) {
      return;
    }
    this.processando.set(true);
    this.mensagemSucesso.set(null);
    this.mensagemErro.set(null);

    this.circulacaoService
      .devolverPorId(emp.idEmprestimo)
      .pipe(finalize(() => this.processando.set(false)))
      .subscribe({
        next: (concluido) => {
          this.resultadoDevolucao.set(concluido);
          this.mensagemSucesso.set(`Devolução de "${concluido.tituloObra}" concluída.`);
          this.carregarListasOperacionais();
        },
        error: (err: HttpErrorResponse) => {
          const corpo = err.error as Partial<ErroResposta> | null;
          this.mensagemErro.set(corpo?.mensagem || 'Falha ao concluir devolução.');
        }
      });
  }

  baixarMulta(idMulta: number): void {
    if (this.baixandoMultaId() !== null) {
      return;
    }

    this.baixandoMultaId.set(idMulta);
    this.mensagemSucesso.set(null);
    this.mensagemErro.set(null);

    this.circulacaoService
      .baixarMulta(idMulta)
      .pipe(finalize(() => this.baixandoMultaId.set(null)))
      .subscribe({
        next: (multaPaga) => {
          this.mensagemSucesso.set(
            `Quitação da multa #${multaPaga.idMulta} registrada com sucesso.`
          );
          const devolucaoAtual = this.resultadoDevolucao();
          if (devolucaoAtual?.multa?.idMulta === multaPaga.idMulta) {
            this.resultadoDevolucao.set({ ...devolucaoAtual, multa: multaPaga });
          }
          this.carregarListasOperacionais();
        },
        error: (err: HttpErrorResponse) => {
          const corpo = err.error as Partial<ErroResposta> | null;
          this.mensagemErro.set(corpo?.mensagem || 'Não foi possível registrar a baixa da multa.');
        }
      });
  }

  notificarAtrasos(): void {
    if (this.notificandoAtrasos()) {
      return;
    }
    this.notificandoAtrasos.set(true);
    this.mensagemSucesso.set(null);
    this.mensagemErro.set(null);

    this.circulacaoService
      .notificarAtrasos()
      .pipe(finalize(() => this.notificandoAtrasos.set(false)))
      .subscribe({
        next: (res) => {
          this.mensagemSucesso.set(
            res.mensagem ||
              `Notificação executada (${res.totalNotificacoesEnviadas ?? 0} aviso(s) enviado(s)).`
          );
          this.carregarListasOperacionais();
        },
        error: () => {
          this.mensagemErro.set('Falha ao acionar a notificação de empréstimos em atraso.');
        }
      });
  }

  private carregarListasOperacionais(): void {
    this.circulacaoService.listarEmprestimos({ status: 'ATIVO', page: 0, size: 20 }).subscribe({
      next: (pag) => this.emprestimosAtivos.set(pag.conteudo ?? [])
    });
    this.circulacaoService.listarMultas({ page: 0, size: 20 }).subscribe({
      next: (pag) => this.multas.set(pag.conteudo ?? [])
    });
  }
}
