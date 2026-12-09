import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-feedback-toast',
  standalone: true,
  imports: [CommonModule],
  template: `
    @if (notificationService.notificacoes().length > 0) {
      <section class="toast-stack" aria-live="polite" aria-label="Notificações do sistema">
        @for (toast of notificationService.notificacoes(); track toast.id) {
          <article class="toast-item" [class]="'toast-' + toast.tipo" role="alert">
            <div class="toast-body">
              <strong>{{ toast.titulo }}</strong>
              <p>{{ toast.mensagem }}</p>
            </div>
            <button
              type="button"
              class="toast-close"
              (click)="notificationService.remover(toast.id)"
              aria-label="Fechar notificação"
            >
              ×
            </button>
          </article>
        }
      </section>
    }
  `,
  styles: [
    `
      .toast-stack {
        position: fixed;
        top: 20px;
        right: 20px;
        z-index: 1200;
        display: flex;
        flex-direction: column;
        gap: 10px;
        width: min(380px, calc(100vw - 32px));
      }

      .toast-item {
        display: flex;
        align-items: flex-start;
        justify-content: space-between;
        gap: 12px;
        padding: 12px 14px;
        border-radius: 10px;
        border: 1px solid var(--ub-border-subtle);
        background-color: var(--ub-surface-card);
        box-shadow: 0 10px 26px rgba(20, 45, 73, 0.14);
      }

      .toast-body strong {
        display: block;
        font-size: 13px;
        font-weight: 700;
      }

      .toast-body p {
        margin: 3px 0 0;
        font-size: 12.5px;
        line-height: 17px;
      }

      .toast-success {
        background-color: var(--ub-tint-success-bg);
        color: var(--ub-tint-success-text);
      }

      .toast-warning {
        background-color: var(--ub-tint-warning-bg);
        color: var(--ub-tint-warning-text);
      }

      .toast-error {
        background-color: var(--ub-tint-danger-bg);
        border-color: var(--ub-tint-danger-border);
        color: var(--ub-tint-danger-text);
      }

      .toast-close {
        border: none;
        background: transparent;
        color: inherit;
        font-size: 18px;
        line-height: 1;
        cursor: pointer;
      }
    `
  ]
})
export class FeedbackToastComponent {
  readonly notificationService = inject(NotificationService);
}
