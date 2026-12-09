import { CommonModule } from '@angular/common';
import { Component, input } from '@angular/core';

@Component({
  selector: 'app-kpi-card',
  standalone: true,
  imports: [CommonModule],
  template: `
    <article class="kpi-card">
      <div class="kpi-top">
        <div class="kpi-icon-box" [class.kpi-icon-warning]="destaque() === 'warning'" [class.kpi-icon-indigo]="destaque() === 'indigo'">
          <img [src]="icone()" alt="" width="18" height="18" />
        </div>
        <div class="kpi-meta">
          <span class="kpi-label">{{ titulo() }}</span>
          <strong class="kpi-value">{{ valor() }}</strong>
        </div>
      </div>
      <p class="kpi-desc" [class.kpi-desc-warning]="destaque() === 'warning'">{{ descricao() }}</p>
    </article>
  `,
  styles: [
    `
      .kpi-card {
        background-color: var(--ub-surface-card);
        border: 1px solid var(--ub-border-subtle);
        border-radius: var(--ub-radius-card);
        padding: 15px 17px;
        display: flex;
        flex-direction: column;
        gap: 9px;
      }

      .kpi-top {
        display: flex;
        align-items: center;
        gap: 11px;
      }

      .kpi-icon-box {
        width: 39px;
        height: 39px;
        border-radius: 9px;
        background-color: var(--ub-tint-info-bg);
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
      }

      .kpi-icon-warning {
        background-color: #fff0e0;
      }

      .kpi-icon-indigo {
        background-color: var(--ub-tint-indigo-bg);
      }

      .kpi-meta {
        display: flex;
        flex-direction: column;
        min-width: 0;
      }

      .kpi-label {
        font-size: 13px;
        font-weight: 600;
        line-height: 17px;
        color: var(--ub-text-muted);
      }

      .kpi-value {
        font-size: 27px;
        font-weight: 700;
        line-height: 35px;
        letter-spacing: -0.5px;
        color: var(--ub-heading-ink);
      }

      .kpi-desc {
        margin: 0;
        font-size: 12px;
        font-weight: 500;
        line-height: 15px;
        color: var(--ub-text-muted);
      }

      .kpi-desc-warning {
        color: #8e501d;
      }
    `
  ]
})
export class KpiCardComponent {
  readonly titulo = input.required<string>();
  readonly valor = input.required<string | number>();
  readonly descricao = input.required<string>();
  readonly icone = input.required<string>();
  readonly destaque = input<'info' | 'warning' | 'indigo'>('info');
}
