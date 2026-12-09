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
        <span class="kicker">ADMINISTRAÇÃO · CRUD DE USUÁRIOS (ROLE_ADMIN)</span>
        <h1>Gestão de Usuários</h1>
      </header>

      <form class="card" [formGroup]="formUsuario" (ngSubmit)="salvar()" novalidate>
        <div class="card-head">
          <h2>{{ editandoUsuarioId() ? 'Editar Usuário #' + editandoUsuarioId() : 'Cadastrar Conta Institucional' }}</h2>
          @if (editandoUsuarioId()) {
            <button type="button" class="btn-link" (click)="cancelarEdicao()">Cancelar edição</button>
          }
        </div>
        <div class="grid">
          <label>Nome * <input type="text" formControlName="nome" /></label>
          <label>E-mail * <input type="email" formControlName="email" /></label>
          <label>Matrícula * <input type="text" formControlName="matricula" /></label>
          <label>
            {{ editandoUsuarioId() ? 'Nova senha (opcional)' : 'Senha inicial *' }}
            <input type="password" formControlName="senha" />
          </label>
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
          {{ salvando() ? 'Salvando...' : (editandoUsuarioId() ? 'Salvar Alterações' : 'Cadastrar Usuário') }}
        </button>
      </form>

      <section class="card">
        <h2>Usuários Cadastrados ({{ usuarios().length }})</h2>
        @if (carregando()) {
          <p class="muted">Carregando usuários...</p>
        } @else if (usuarios().length === 0) {
          <p class="muted">Nenhum usuário encontrado.</p>
        } @else {
          <div class="table-wrap">
            <table class="table">
              <thead>
                <tr><th>NOME</th><th>MATRÍCULA</th><th>E-MAIL</th><th>PERFIL</th><th>STATUS</th><th>AÇÕES</th></tr>
              </thead>
              <tbody>
                @for (u of usuarios(); track u.idUsuario) {
                  <tr>
                    <td><strong>{{ u.nome }}</strong></td>
                    <td><code>{{ u.matricula }}</code></td>
                    <td>{{ u.email }}</td>
                    <td>{{ u.tipoUsuario }}</td>
                    <td><app-status-pill [texto]="u.statusConta" [variante]="u.statusConta === 'ATIVA' ? 'success' : 'warning'" /></td>
                    <td class="actions-cell">
                      <button type="button" class="btn-sm" (click)="iniciarEdicao(u)">Editar</button>
                      <button type="button" class="btn-sm btn-danger" (click)="excluir(u)">Excluir</button>
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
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
      .card-head { display: flex; align-items: center; justify-content: space-between; }
      .card h2 { margin: 0; font-size: 18px; color: var(--ub-heading-ink); }
      .grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 12px; }
      label { display: flex; flex-direction: column; gap: 5px; font-size: 12.5px; font-weight: 600; }
      input, select { height: 40px; padding: 0 12px; border: 1px solid var(--ub-border-subtle); border-radius: var(--ub-radius-input); }
      button[type="submit"] { align-self: flex-start; height: 40px; padding: 0 18px; border: none; border-radius: var(--ub-radius-button); background: var(--ub-navy-primary); color: #fff; font-weight: 600; cursor: pointer; }
      button:disabled { opacity: 0.5; cursor: not-allowed; }
      .btn-link { border: none; background: transparent; color: var(--ub-accent-blue); font-size: 13px; font-weight: 600; cursor: pointer; }
      .table-wrap { overflow-x: auto; }
      .table { width: 100%; border-collapse: collapse; }
      .table th { text-align: left; font-size: 11px; color: var(--ub-text-muted); padding: 10px; border-bottom: 1px solid var(--ub-border-subtle); }
      .table td { padding: 12px 10px; font-size: 13.5px; border-bottom: 1px solid #eef3f8; }
      .actions-cell { display: flex; gap: 8px; }
      .btn-sm { height: 30px; padding: 0 10px; border-radius: 6px; border: 1px solid var(--ub-border-subtle); background: #fff; color: var(--ub-navy-primary); font-size: 12px; font-weight: 600; cursor: pointer; }
      .btn-danger { color: var(--ub-tint-danger-text); border-color: var(--ub-tint-danger-border); }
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
  readonly editandoUsuarioId = signal<number | null>(null);

  readonly formUsuario = this.fb.nonNullable.group({
    nome: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    matricula: ['', Validators.required],
    senha: [''],
    tipoUsuario: ['ALUNO' as TipoUsuario, Validators.required],
    statusConta: ['ATIVA' as StatusConta, Validators.required]
  });

  ngOnInit(): void {
    this.carregar();
  }

  iniciarEdicao(u: UsuarioResponse): void {
    this.editandoUsuarioId.set(u.idUsuario);
    this.formUsuario.patchValue({
      nome: u.nome,
      email: u.email,
      matricula: u.matricula,
      senha: '',
      tipoUsuario: u.tipoUsuario,
      statusConta: u.statusConta
    });
  }

  cancelarEdicao(): void {
    this.editandoUsuarioId.set(null);
    this.formUsuario.reset({ tipoUsuario: 'ALUNO', statusConta: 'ATIVA', senha: '' });
  }

  salvar(): void {
    if (this.formUsuario.invalid || this.salvando()) return;
    const idEdicao = this.editandoUsuarioId();
    const bruto = this.formUsuario.getRawValue();
    if (!idEdicao && (!bruto.senha || bruto.senha.length < 4)) {
      this.notificationService.aviso('Informe uma senha inicial com ao menos 4 caracteres.');
      return;
    }

    this.salvando.set(true);
    const req$ = idEdicao
      ? this.contaAdminService.atualizarUsuario(idEdicao, bruto)
      : this.contaAdminService.cadastrarUsuario(bruto);

    req$.pipe(finalize(() => this.salvando.set(false))).subscribe({
      next: (u) => {
        this.notificationService.sucesso(
          idEdicao ? `Usuário "${u.nome}" atualizado.` : `Usuário "${u.nome}" cadastrado.`
        );
        this.cancelarEdicao();
        this.carregar();
      }
    });
  }

  excluir(u: UsuarioResponse): void {
    if (!globalThis.confirm(`Deseja realmente excluir o usuário "${u.nome}" (${u.matricula})?`)) return;
    this.contaAdminService.excluirUsuario(u.idUsuario).subscribe({
      next: () => {
        this.notificationService.sucesso(`Usuário "${u.nome}" excluído.`);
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
