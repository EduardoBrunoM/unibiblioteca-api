import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-sessao-inicial',
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="welcome-banner" aria-labelledby="welcome-heading">
      <div class="welcome-copy">
        <span class="welcome-kicker">SESSÃO AUTENTICADA · {{ authService.perfilAtual() }}</span>
        <h1 id="welcome-heading">Olá, {{ authService.primeiroNomeUsuario() }}!</h1>
        <p>
          Você está autenticado(a) na UniBiblioteca como
          <strong>{{ authService.rotuloPerfilAtual() }}</strong>
          @if (authService.sessao()?.email; as email) {
            <span>({{ email }})</span>
          }.
        </p>
      </div>
    </section>

    <section class="phase-card" aria-label="Área autenticada atual">
      <div class="phase-card-header">
        <span class="phase-pill">{{ tituloSecao }}</span>
        <h2>Ambiente autenticado ativo</h2>
      </div>
      <p class="phase-description">
        Autenticação JWT, proxy de desenvolvimento (<code>/api/**</code> → <code>http://localhost:8081</code>),
        <code>jwtInterceptor</code> e proteção por perfil (<code>roleGuard</code>) encontram-se operacionais para esta seção.
      </p>
    </section>
  `,
  styles: [
    `
      :host {
        display: flex;
        flex-direction: column;
        gap: 22px;
      }

      .welcome-banner {
        background: linear-gradient(135deg, #163b65 0%, #205288 100%);
        border-radius: 16px;
        padding: 32px 30px;
        color: #ffffff;
      }

      .welcome-copy {
        display: flex;
        flex-direction: column;
        gap: 10px;
        max-width: 640px;
      }

      .welcome-kicker {
        display: inline-block;
        font-size: 11px;
        font-weight: 700;
        letter-spacing: 1.5px;
        color: #bcd7f0;
      }

      .welcome-copy h1 {
        margin: 0;
        font-size: 34px;
        font-weight: 700;
        line-height: 1.2;
        letter-spacing: -0.8px;
      }

      .welcome-copy p {
        margin: 0;
        font-size: 15px;
        line-height: 22px;
        color: #d9e8f7;
      }

      .phase-card {
        background-color: var(--ub-surface-card);
        border: 1px solid var(--ub-border-subtle);
        border-radius: var(--ub-radius-card);
        padding: 24px;
        display: flex;
        flex-direction: column;
        gap: 12px;
      }

      .phase-card-header {
        display: flex;
        flex-direction: column;
        align-items: flex-start;
        gap: 8px;
      }

      .phase-pill {
        background-color: var(--ub-tint-info-bg);
        color: var(--ub-navy-primary);
        padding: 5px 11px;
        border-radius: var(--ub-radius-pill);
        font-size: 11px;
        font-weight: 700;
        letter-spacing: 0.6px;
      }

      .phase-card h2 {
        margin: 0;
        font-size: 20px;
        font-weight: 700;
        color: var(--ub-heading-ink);
      }

      .phase-description {
        margin: 0;
        font-size: 14px;
        line-height: 21px;
        color: var(--ub-text-muted);
      }

      code {
        background-color: var(--ub-bg-canvas);
        padding: 2px 6px;
        border-radius: 5px;
        font-size: 12.5px;
        color: var(--ub-navy-primary);
      }
    `
  ]
})
export class SessaoInicialComponent {
  readonly authService = inject(AuthService);
  private readonly route = inject(ActivatedRoute);

  readonly tituloSecao =
    (this.route.snapshot?.data?.['tituloSecao'] as string | undefined) || 'Início';
}
