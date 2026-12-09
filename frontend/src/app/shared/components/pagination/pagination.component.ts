import { CommonModule } from '@angular/common';
import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-pagination',
  standalone: true,
  imports: [CommonModule],
  template: `
    @if (totalPaginas() > 1) {
      <nav class="pagination-bar" aria-label="Paginação de resultados">
        <span class="pagination-summary">
          Página <strong>{{ paginaAtual() + 1 }}</strong> de <strong>{{ totalPaginas() }}</strong>
          · {{ totalElementos() }} registro(s)
        </span>
        <div class="pagination-actions">
          <button
            type="button"
            class="page-btn"
            [disabled]="paginaAtual() <= 0 || carregando()"
            (click)="mudarPagina.emit(paginaAtual() - 1)"
          >
            Anterior
          </button>
          <button
            type="button"
            class="page-btn"
            [disabled]="ultima() || paginaAtual() + 1 >= totalPaginas() || carregando()"
            (click)="mudarPagina.emit(paginaAtual() + 1)"
          >
            Próxima
          </button>
        </div>
      </nav>
    }
  `,
  styles: [
    `
      .pagination-bar {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 16px;
        padding-top: 8px;
      }

      .pagination-summary {
        font-size: 13px;
        color: var(--ub-text-muted);
      }

      .pagination-actions {
        display: flex;
        gap: 8px;
      }

      .page-btn {
        height: 36px;
        padding: 0 14px;
        border-radius: 8px;
        border: 1px solid var(--ub-border-subtle);
        background-color: var(--ub-surface-card);
        color: var(--ub-navy-primary);
        font-size: 13px;
        font-weight: 600;
        cursor: pointer;
      }

      .page-btn:hover:not(:disabled) {
        background-color: var(--ub-tint-info-bg);
      }

      .page-btn:disabled {
        opacity: 0.5;
        cursor: not-allowed;
      }
    `
  ]
})
export class PaginationComponent {
  readonly paginaAtual = input.required<number>();
  readonly totalPaginas = input.required<number>();
  readonly totalElementos = input.required<number>();
  readonly ultima = input<boolean>(false);
  readonly carregando = input<boolean>(false);
  readonly mudarPagina = output<number>();
}
