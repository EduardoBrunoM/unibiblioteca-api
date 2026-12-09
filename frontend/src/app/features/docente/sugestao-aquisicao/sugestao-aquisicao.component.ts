import { CommonModule, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { ErroResposta } from '../../../core/models/common.models';
import { SugestaoAquisicaoResponse } from '../../../core/models/conta.models';
import { AuthService } from '../../../core/services/auth.service';
import { ContaAdminService } from '../../../core/services/conta-admin.service';
import { StatusPillComponent } from '../../../shared/components/status-pill/status-pill.component';

@Component({
  selector: 'app-sugestao-aquisicao',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, DatePipe, StatusPillComponent],
  template: `
    <div class="sugestoes-page">
      <header>
        <span class="kicker">ÁREA DOCENTE · ROLE_PROFESSOR</span>
        <h1>Sugestão de Aquisição de Obras</h1>
        <p>Indique novos títulos bibliográficos para as disciplinas dos cursos.</p>
      </header>

      @if (sucesso(); as msg) {
        <div class="alert alert-success" role="status">{{ msg }}</div>
      }
      @if (erro(); as err) {
        <div class="alert alert-error" role="alert">{{ err }}</div>
      }

      <form class="form-card" [formGroup]="formulario" (ngSubmit)="enviar()" novalidate>
        <div class="form-grid">
          <div class="field">
            <label for="sug-titulo">Título *</label>
            <input id="sug-titulo" type="text" formControlName="titulo" />
          </div>
          <div class="field">
            <label for="sug-autor">Autor *</label>
            <input id="sug-autor" type="text" formControlName="autor" />
          </div>
          <div class="field">
            <label for="sug-editora">Editora *</label>
            <input id="sug-editora" type="text" formControlName="editora" />
          </div>
          <div class="field">
            <label for="sug-edicao">Edição *</label>
            <input id="sug-edicao" type="text" formControlName="edicao" />
          </div>
          <div class="field field-full">
            <label for="sug-disciplina">Disciplina *</label>
            <input id="sug-disciplina" type="text" formControlName="disciplina" />
          </div>
        </div>

        <button type="submit" class="btn-submit" [disabled]="formulario.invalid || enviando()">
          {{ enviando() ? 'Enviando...' : 'Enviar Sugestão' }}
        </button>
      </form>

      <section class="list-card">
        <h2>Minhas sugestões enviadas</h2>
        @if (sugestoes().length === 0) {
          <p class="empty">Nenhuma sugestão registrada até o momento.</p>
        } @else {
          <table class="table">
            <thead>
              <tr>
                <th>TÍTULO</th>
                <th>AUTOR</th>
                <th>DISCIPLINA</th>
                <th>DATA</th>
                <th>STATUS</th>
              </tr>
            </thead>
            <tbody>
              @for (s of sugestoes(); track s.idSugestao) {
                <tr>
                  <td><strong>{{ s.titulo }}</strong></td>
                  <td>{{ s.autor }}</td>
                  <td>{{ s.disciplina }}</td>
                  <td>{{ s.dataSugestao | date: 'dd/MM/yyyy' }}</td>
                  <td><app-status-pill [texto]="s.status" variante="info" /></td>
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
      .sugestoes-page { display: flex; flex-direction: column; gap: 20px; }
      .kicker { font-size: 11px; font-weight: 700; letter-spacing: 1.4px; color: var(--ub-accent-blue); }
      h1 { margin: 4px 0 0; font-size: 28px; color: var(--ub-heading-ink); }
      p { margin: 6px 0 0; font-size: 14px; color: var(--ub-text-muted); }
      .form-card, .list-card { background: var(--ub-surface-card); border: 1px solid var(--ub-border-subtle); border-radius: var(--ub-radius-card); padding: 20px; }
      .form-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px; margin-bottom: 16px; }
      .field { display: flex; flex-direction: column; gap: 6px; }
      .field-full { grid-column: 1 / -1; }
      .field label { font-size: 12.5px; font-weight: 600; color: var(--ub-heading-ink); }
      .field input { height: 42px; padding: 0 12px; border: 1px solid var(--ub-border-subtle); border-radius: var(--ub-radius-input); }
      .btn-submit { height: 42px; padding: 0 20px; border: none; border-radius: var(--ub-radius-button); background: var(--ub-navy-primary); color: #fff; font-weight: 600; cursor: pointer; }
      .btn-submit:disabled { opacity: 0.5; cursor: not-allowed; }
      .alert { padding: 12px 14px; border-radius: 10px; font-size: 13.5px; }
      .alert-success { background: var(--ub-tint-success-bg); color: var(--ub-tint-success-text); }
      .alert-error { background: var(--ub-tint-danger-bg); color: var(--ub-tint-danger-text); }
      .table { width: 100%; border-collapse: collapse; margin-top: 10px; }
      .table th { text-align: left; font-size: 11px; color: var(--ub-text-muted); padding: 10px; border-bottom: 1px solid var(--ub-border-subtle); }
      .table td { padding: 12px 10px; font-size: 13.5px; border-bottom: 1px solid #eef3f8; }
      .empty { color: var(--ub-text-muted); }
    `
  ]
})
export class SugestaoAquisicaoComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly contaAdminService = inject(ContaAdminService);
  private readonly authService = inject(AuthService);

  readonly sugestoes = signal<SugestaoAquisicaoResponse[]>([]);
  readonly enviando = signal<boolean>(false);
  readonly sucesso = signal<string | null>(null);
  readonly erro = signal<string | null>(null);

  readonly formulario = this.fb.nonNullable.group({
    titulo: ['', Validators.required],
    autor: ['', Validators.required],
    editora: ['', Validators.required],
    edicao: ['', Validators.required],
    disciplina: ['', Validators.required]
  });

  ngOnInit(): void {
    this.carregarSugestoes();
  }

  enviar(): void {
    if (this.formulario.invalid || this.enviando()) {
      this.formulario.markAllAsTouched();
      return;
    }

    this.enviando.set(true);
    this.sucesso.set(null);
    this.erro.set(null);

    this.contaAdminService
      .enviarSugestao(this.formulario.getRawValue())
      .pipe(finalize(() => this.enviando.set(false)))
      .subscribe({
        next: (nova) => {
          this.sucesso.set(`Sugestão "${nova.titulo}" registrada com status ${nova.status}.`);
          this.formulario.reset();
          this.carregarSugestoes();
        },
        error: (err: HttpErrorResponse) => {
          const corpo = err.error as Partial<ErroResposta> | null;
          this.erro.set(corpo?.mensagem || 'Não foi possível enviar a sugestão.');
        }
      });
  }

  private carregarSugestoes(): void {
    const idProfessor = this.authService.sessao()?.idUsuario;
    this.contaAdminService.listarSugestoes(idProfessor).subscribe({
      next: (pagina) => this.sugestoes.set(pagina.conteudo ?? [])
    });
  }
}
