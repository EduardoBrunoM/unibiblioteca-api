import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { finalize, forkJoin } from 'rxjs';
import { ExemplarResponse, ObraResponse, StatusExemplar } from '../../../core/models/acervo.models';
import { ReservaResponse } from '../../../core/models/circulacao.models';
import { ErroResposta } from '../../../core/models/common.models';
import { AcervoService } from '../../../core/services/acervo.service';
import { AuthService } from '../../../core/services/auth.service';
import { CirculacaoService } from '../../../core/services/circulacao.service';
import { EditorialCoverComponent } from '../../../shared/components/editorial-cover/editorial-cover.component';
import { StatusPillComponent, VariantePill } from '../../../shared/components/status-pill/status-pill.component';

@Component({
  selector: 'app-obra-detalhe',
  standalone: true,
  imports: [CommonModule, RouterLink, EditorialCoverComponent, StatusPillComponent],
  templateUrl: './obra-detalhe.component.html',
  styleUrl: './obra-detalhe.component.css'
})
export class ObraDetalheComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly acervoService = inject(AcervoService);
  private readonly circulacaoService = inject(CirculacaoService);
  readonly authService = inject(AuthService);

  readonly obra = signal<ObraResponse | null>(null);
  readonly exemplares = signal<ExemplarResponse[]>([]);
  readonly carregando = signal<boolean>(true);
  readonly erroDetalhe = signal<string | null>(null);
  readonly reservando = signal<boolean>(false);
  readonly reservaConfirmada = signal<ReservaResponse | null>(null);
  readonly erroReserva = signal<string | null>(null);

  readonly podeReservarPerfil = computed<boolean>(() =>
    this.authService.possuiAlgumaRole(['ROLE_ALUNO', 'ROLE_PROFESSOR'])
  );

  readonly podeGerenciarAcervo = computed<boolean>(() =>
    this.authService.possuiAlgumaRole(['ROLE_FUNCIONARIO', 'ROLE_ADMIN'])
  );

  ngOnInit(): void {
    const idParam = Number(this.route.snapshot.paramMap.get('idObra'));
    if (!Number.isFinite(idParam) || idParam <= 0) {
      this.carregando.set(false);
      this.erroDetalhe.set('Identificador de obra inválido.');
      return;
    }

    this.carregarDadosObra(idParam);
  }

  solicitarReserva(): void {
    const item = this.obra();
    const idUsuario = this.authService.sessao()?.idUsuario;
    if (!item || !idUsuario || item.exemplaresDisponiveis > 0 || this.reservando()) {
      return;
    }

    this.reservando.set(true);
    this.erroReserva.set(null);
    this.reservaConfirmada.set(null);

    this.circulacaoService
      .solicitarReserva({ idUsuario, idObra: item.idObra })
      .pipe(finalize(() => this.reservando.set(false)))
      .subscribe({
        next: (reserva) => {
          this.reservaConfirmada.set(reserva);
        },
        error: (err: HttpErrorResponse) => {
          const corpo = err.error as Partial<ErroResposta> | null;
          this.erroReserva.set(
            corpo?.mensagem || 'Não foi possível registrar a reserva para esta obra.'
          );
        }
      });
  }

  varianteStatusExemplar(status: StatusExemplar): VariantePill {
    switch (status) {
      case 'DISPONIVEL':
        return 'success';
      case 'EMPRESTADO':
        return 'warning';
      case 'RESERVADO':
        return 'info';
      default:
        return 'danger';
    }
  }

  private carregarDadosObra(idObra: number): void {
    this.carregando.set(true);
    this.erroDetalhe.set(null);

    forkJoin({
      obra: this.acervoService.buscarObraPorId(idObra),
      exemplares: this.acervoService.listarExemplares({ idObra, page: 0, size: 50 })
    })
      .pipe(finalize(() => this.carregando.set(false)))
      .subscribe({
        next: ({ obra, exemplares }) => {
          this.obra.set(obra);
          this.exemplares.set(exemplares.conteudo ?? []);
        },
        error: () => {
          this.erroDetalhe.set('Obra não localizada ou indisponível no momento.');
        }
      });
  }
}
