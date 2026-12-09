import { CommonModule } from '@angular/common';
import { Component, computed, input } from '@angular/core';

export type VariantePill = 'success' | 'warning' | 'info' | 'danger' | 'neutral';

@Component({
  selector: 'app-status-pill',
  standalone: true,
  imports: [CommonModule],
  template: `
    <span class="pill" [class]="'pill-' + variante()">
      @if (mostrarPonto()) {
        <span class="pill-dot" aria-hidden="true"></span>
      }
      <span>{{ texto() }}</span>
    </span>
  `,
  styles: [
    `
      .pill {
        display: inline-flex;
        align-items: center;
        gap: 6px;
        padding: 4px 10px;
        border-radius: var(--ub-radius-pill);
        font-size: 11px;
        font-weight: 600;
        line-height: 15px;
        white-space: nowrap;
      }

      .pill-dot {
        width: 6px;
        height: 6px;
        border-radius: 50%;
        background-color: currentColor;
      }

      .pill-success {
        background-color: var(--ub-tint-success-bg);
        color: var(--ub-tint-success-text);
      }

      .pill-warning {
        background-color: var(--ub-tint-warning-bg);
        color: var(--ub-tint-warning-text);
      }

      .pill-info {
        background-color: var(--ub-tint-info-bg);
        color: var(--ub-navy-primary);
      }

      .pill-danger {
        background-color: var(--ub-tint-danger-bg);
        color: var(--ub-tint-danger-text);
      }

      .pill-neutral {
        background-color: var(--ub-bg-canvas);
        color: var(--ub-text-muted);
      }
    `
  ]
})
export class StatusPillComponent {
  readonly texto = input.required<string>();
  readonly variante = input<VariantePill>('neutral');
  readonly mostrarPonto = input<boolean>(false);
}
