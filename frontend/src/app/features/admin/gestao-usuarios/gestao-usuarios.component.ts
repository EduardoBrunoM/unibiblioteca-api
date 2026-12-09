import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { StatusConta, TipoUsuario, UsuarioResponse } from '../../../core/models/auth.models';
import { ContaAdminService } from '../../../core/services/conta-admin.service';
import { NotificationService } from '../../../core/services/notification.service';
import { StatusPillComponent } from '../../../shared/components/status-pill/status-pill.component';

@Component({
  selector: 'app-gestao-usuarios',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, StatusPillComponent],
  template: `
    <div class="admin-page">
      <header>
        <span class="kicker">ADMINISTRAÇÃO · ROLE_ADMIN</span>
        <h1>Gestão de Usuários</h1>
      </header>

      <form class="card" [formGroup]="formUsuario" (ngSubmit)="cadastrar()" novalidate>
        <h2>Cadastrar Conta Institucional</h2>
        <div class="grid">
          <label>Nome * <input type="text" formControlName="nome" /></label>
          <label>E-mail * <input type="email" formControlName="email" /></label>
          <label>Matrícula * <input type="text" formControlName="matricula" /></label>
          <label>Senha inicial * <input type="password" formControlName="senha" /></label>
          <label>
            Perfil *
            <select formControlName="tipoUsuario">
              <option value="ALUNO">ALUNO</option>
              <option value="PROFESSOR">PROFESSOR</option>
              <option value="FUNCIONARIO">FUNCIONARIO</option>
              <option value="ADMIN">ADMIN</option>
            </select>
          </label>
          <label>
            Status *
            <select formControlName="statusConta">
              <option value="ATIVA">ATIVA</option>
              <option value="BLOQUEADA">BLOQUEADA</option>
              <option value="INATIVA">INATIVA</option>
            </select>
          </label>
        </div>
        <button type="submit" [disabled]="formUsuario.invalid || salvando()">
          {{ salvando() ? 'Cadastrando...' : 'Cadastrar Usuário' }}
        </button>
      </form>

      <section class="card">
        <h2>Usuários Cadastrados</h2>
        @if (carregando()) {
          <p class="muted">Carregando usuários...</p>
        } @else if (usuarios().length === 0) {
          <p class="muted">Nenhum usuário encontrado.</p>
        } @else {
          <table class="table">
            <thead>
              <tr><th>NOME</th><th>MATRÍCULA</th><th>E-MAIL</th><th>PERFIL</th><th>STATUS</th></tr>
            </thead>
            <tbody>
              @for (u of usuarios(); track u.idUsuario) {
                <tr>
                  <td><strong>{{ u.nome }}</strong></td>
                  <td><code>{{ u.matricula }}</code></td>
                  <td>{{ u.email }}</td>
                  <td>{{ u.tipoUsuario }}</td>
                  <td><app-status-pill [texto]="u.statusConta" [variante]="u.statusConta === 'ATIVA' ? 'success' : 'warning'" /></td>
                </tr>
              }
            </tbody>
          </table>
        }
      </section>
    </div>
  `,
  styles: [
    `
      .admin-page { display: flex; flex-direction: column; gap: 20px; }
      .kicker { font-size: 11px; font-weight: 700; letter-spacing: 1.4px; color: var(--ub-accent-blue); }
      h1 { margin: 4px 0 0; font-size: 28px; color: var(--ub-heading-ink); }
      .card { background: var(--ub-surface-card); border: 1px solid var(--ub-border-subtle); border-radius: var(--ub-radius-card); padding: 20px; display: flex; flex-direction: column; gap: 14px; }
      .grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 12px; }
      label { display: flex; flex-direction: column; gap: 5px; font-size: 12.5px; font-weight: 600; }
      input, select { height: 40px; padding: 0 12px; border: 1px solid var(--ub-border-subtle); border-radius: var(--ub-radius-input); }
      button { align-self: flex-start; height: 40px; padding: 0 18px; border: none; border-radius: var(--ub-radius-button); background: var(--ub-navy-primary); color: #fff; font-weight: 600; cursor: pointer; }
      button:disabled { opacity: 0.5; cursor: not-allowed; }
      .table { width: 100%; border-collapse: collapse; }
      .table th { text-align: left; font-size: 11px; color: var(--ub-text-muted); padding: 10px; border-bottom: 1px solid var(--ub-border-subtle); }
      .table td { padding: 12px 10px; font-size: 13.5px; border-bottom: 1px solid #eef3f8; }
      .muted { color: var(--ub-text-muted); }
      @media (max-width: 900px) { .grid { grid-template-columns: 1fr; } }
    `
  ]
})
export class GestaoUsuariosComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly contaAdminService = inject(ContaAdminService);
  private readonly notificationService = inject(NotificationService);

  readonly usuarios = signal<UsuarioResponse[]>([]);
  readonly carregando = signal<boolean>(true);
  readonly salvando = signal<boolean>(false);

  readonly formUsuario = this.fb.nonNullable.group({
    nome: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    matricula: ['', Validators.required],
    senha: ['', [Validators.required, Validators.minLength(4)]],
    tipoUsuario: ['ALUNO' as TipoUsuario, Validators.required],
    statusConta: ['ATIVA' as StatusConta, Validators.required]
  });

  ngOnInit(): void {
    this.carregar();
  }

  cadastrar(): void {
    if (this.formUsuario.invalid || this.salvando()) return;
    this.salvando.set(true);
    this.contaAdminService
      .cadastrarUsuario(this.formUsuario.getRawValue())
      .pipe(finalize(() => this.salvando.set(false)))
      .subscribe({
        next: (u) => {
          this.notificationService.sucesso(`Usuário "${u.nome}" cadastrado.`);
          this.formUsuario.reset({ tipoUsuario: 'ALUNO', statusConta: 'ATIVA' });
          this.carregar();
        }
      });
  }

  private carregar(): void {
    this.carregando.set(true);
    this.contaAdminService
      .listarUsuarios({ page: 0, size: 20 })
      .pipe(finalize(() => this.carregando.set(false)))
      .subscribe({ next: (pag) => this.usuarios.set(pag.conteudo ?? []) });
  }
}
