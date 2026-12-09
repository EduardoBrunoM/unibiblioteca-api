import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { ExemplarResponse, ObraResponse, StatusExemplar } from '../../../core/models/acervo.models';
import { AcervoService } from '../../../core/services/acervo.service';
import { NotificationService } from '../../../core/services/notification.service';
import { StatusPillComponent } from '../../../shared/components/status-pill/status-pill.component';

@Component({
  selector: 'app-gestao-acervo',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, StatusPillComponent],
  template: `
    <div class="admin-page">
      <header>
        <span class="kicker">GESTÃO DO ACERVO · CRUD DE OBRAS E EXEMPLARES</span>
        <h1>Gestão Mestre do Acervo</h1>
      </header>

      <div class="forms-grid">
        <form class="card" [formGroup]="formObra" (ngSubmit)="salvarObra()" novalidate>
          <div class="card-head">
            <h2>{{ editandoObraId() ? 'Editar Obra #' + editandoObraId() : 'Cadastrar Nova Obra' }}</h2>
            @if (editandoObraId()) {
              <button type="button" class="btn-link" (click)="cancelarEdicaoObra()">Cancelar</button>
            }
          </div>
          <label>Título * <input type="text" formControlName="titulo" /></label>
          <label>Autor * <input type="text" formControlName="autor" /></label>
          <label>ISBN * <input type="text" formControlName="isbn" /></label>
          <label>Editora * <input type="text" formControlName="editora" /></label>
          <label>Categoria * <input type="text" formControlName="categoria" /></label>
          <button type="submit" [disabled]="formObra.invalid || salvandoObra()">
            {{ salvandoObra() ? 'Salvando...' : (editandoObraId() ? 'Salvar Alterações' : 'Cadastrar Obra') }}
          </button>
        </form>

        <form class="card" [formGroup]="formExemplar" (ngSubmit)="salvarExemplar()" novalidate>
          <div class="card-head">
            <h2>{{ editandoExemplarId() ? 'Editar Exemplar #' + editandoExemplarId() : 'Adicionar Exemplar Físico' }}</h2>
            @if (editandoExemplarId()) {
              <button type="button" class="btn-link" (click)="cancelarEdicaoExemplar()">Cancelar</button>
            }
          </div>
          <label>
            Obra *
            <select formControlName="idObra">
              <option [ngValue]="0">Selecione uma obra...</option>
              @for (o of obras(); track o.idObra) {
                <option [ngValue]="o.idObra">{{ o.titulo }} ({{ o.isbn }})</option>
              }
            </select>
          </label>
          <label>Código de Etiqueta * <input type="text" formControlName="codigoEtiqueta" placeholder="Ex.: UEA-NOV-001" /></label>
          @if (editandoExemplarId()) {
            <label>
              Status
              <select formControlName="status">
                <option value="DISPONIVEL">DISPONIVEL</option>
                <option value="INDISPONIVEL">INDISPONIVEL</option>
                <option value="EMPRESTADO">EMPRESTADO</option>
                <option value="RESERVADO">RESERVADO</option>
              </select>
            </label>
          }
          <button type="submit" [disabled]="formExemplar.invalid || formExemplar.value.idObra === 0 || salvandoExemplar()">
            {{ salvandoExemplar() ? 'Salvando...' : (editandoExemplarId() ? 'Atualizar Exemplar' : 'Adicionar Exemplar') }}
          </button>
        </form>
      </div>

      <section class="card">
        <h2>Obras Cadastradas ({{ obras().length }})</h2>
        <div class="table-wrap">
          <table class="table">
            <thead>
              <tr><th>TÍTULO</th><th>AUTOR</th><th>ISBN</th><th>EXEMPLARES</th><th>AÇÕES</th></tr>
            </thead>
            <tbody>
              @for (o of obras(); track o.idObra) {
                <tr>
                  <td><strong>{{ o.titulo }}</strong></td>
                  <td>{{ o.autor }}</td>
                  <td><code>{{ o.isbn }}</code></td>
                  <td>{{ o.exemplaresDisponiveis }}/{{ o.totalExemplares }}</td>
                  <td class="actions-cell">
                    <button type="button" class="btn-sm" (click)="iniciarEdicaoObra(o)">Editar</button>
                    <button type="button" class="btn-sm btn-danger" (click)="excluirObra(o)">Excluir</button>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </section>

      <section class="card">
        <h2>Exemplares Físicos ({{ exemplares().length }})</h2>
        <div class="table-wrap">
          <table class="table">
            <thead>
              <tr><th>ETIQUETA</th><th>OBRA</th><th>STATUS</th><th>AÇÕES</th></tr>
            </thead>
            <tbody>
              @for (ex of exemplares(); track ex.idExemplar) {
                <tr>
                  <td><code>{{ ex.codigoEtiqueta }}</code></td>
                  <td>{{ ex.tituloObra }}</td>
                  <td><app-status-pill [texto]="ex.status" [variante]="ex.status === 'DISPONIVEL' ? 'success' : 'warning'" /></td>
                  <td class="actions-cell">
                    <button type="button" class="btn-sm" (click)="iniciarEdicaoExemplar(ex)">Editar</button>
                    <button type="button" class="btn-sm btn-danger" (click)="excluirExemplar(ex)">Excluir</button>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </section>
    </div>
  `,
  styles: [
    `
      .admin-page { display: flex; flex-direction: column; gap: 20px; }
      .kicker { font-size: 11px; font-weight: 700; letter-spacing: 1.4px; color: var(--ub-accent-blue); }
      h1 { margin: 4px 0 0; font-size: 28px; color: var(--ub-heading-ink); }
      .forms-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 18px; }
      .card { background: var(--ub-surface-card); border: 1px solid var(--ub-border-subtle); border-radius: var(--ub-radius-card); padding: 20px; display: flex; flex-direction: column; gap: 12px; }
      .card-head { display: flex; align-items: center; justify-content: space-between; }
      .card h2 { margin: 0; font-size: 18px; color: var(--ub-heading-ink); }
      label { display: flex; flex-direction: column; gap: 5px; font-size: 12.5px; font-weight: 600; color: var(--ub-heading-ink); }
      input, select { height: 40px; padding: 0 12px; border: 1px solid var(--ub-border-subtle); border-radius: var(--ub-radius-input); }
      button[type="submit"] { height: 40px; border: none; border-radius: var(--ub-radius-button); background: var(--ub-navy-primary); color: #fff; font-weight: 600; cursor: pointer; }
      button:disabled { opacity: 0.5; cursor: not-allowed; }
      .btn-link { border: none; background: transparent; color: var(--ub-accent-blue); font-size: 13px; font-weight: 600; cursor: pointer; }
      .table-wrap { overflow-x: auto; }
      .table { width: 100%; border-collapse: collapse; }
      .table th { text-align: left; font-size: 11px; color: var(--ub-text-muted); padding: 10px; border-bottom: 1px solid var(--ub-border-subtle); }
      .table td { padding: 10px; font-size: 13.5px; border-bottom: 1px solid #eef3f8; }
      .actions-cell { display: flex; gap: 8px; }
      .btn-sm { height: 30px; padding: 0 10px; border-radius: 6px; border: 1px solid var(--ub-border-subtle); background: #fff; color: var(--ub-navy-primary); font-size: 12px; font-weight: 600; cursor: pointer; }
      .btn-danger { color: var(--ub-tint-danger-text); border-color: var(--ub-tint-danger-border); }
      @media (max-width: 900px) { .forms-grid { grid-template-columns: 1fr; } }
    `
  ]
})
export class GestaoAcervoComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly acervoService = inject(AcervoService);
  private readonly notificationService = inject(NotificationService);

  readonly obras = signal<ObraResponse[]>([]);
  readonly exemplares = signal<ExemplarResponse[]>([]);
  readonly salvandoObra = signal<boolean>(false);
  readonly salvandoExemplar = signal<boolean>(false);
  readonly editandoObraId = signal<number | null>(null);
  readonly editandoExemplarId = signal<number | null>(null);

  readonly formObra = this.fb.nonNullable.group({
    titulo: ['', Validators.required],
    autor: ['', Validators.required],
    isbn: ['', Validators.required],
    editora: ['', Validators.required],
    categoria: ['', Validators.required]
  });

  readonly formExemplar = this.fb.nonNullable.group({
    idObra: [0, Validators.min(1)],
    codigoEtiqueta: ['', Validators.required],
    status: ['DISPONIVEL' as StatusExemplar]
  });

  ngOnInit(): void {
    this.carregarDados();
  }

  iniciarEdicaoObra(obra: ObraResponse): void {
    this.editandoObraId.set(obra.idObra);
    this.formObra.patchValue({
      titulo: obra.titulo,
      autor: obra.autor,
      isbn: obra.isbn,
      editora: obra.editora,
      categoria: obra.categoria
    });
  }

  cancelarEdicaoObra(): void {
    this.editandoObraId.set(null);
    this.formObra.reset();
  }

  salvarObra(): void {
    if (this.formObra.invalid || this.salvandoObra()) return;
    this.salvandoObra.set(true);
    const idEdicao = this.editandoObraId();
    const req$ = idEdicao
      ? this.acervoService.atualizarObra(idEdicao, this.formObra.getRawValue())
      : this.acervoService.cadastrarObra(this.formObra.getRawValue());

    req$.pipe(finalize(() => this.salvandoObra.set(false))).subscribe({
      next: (obra) => {
        this.notificationService.sucesso(
          idEdicao ? `Obra "${obra.titulo}" atualizada.` : `Obra "${obra.titulo}" cadastrada.`
        );
        this.cancelarEdicaoObra();
        this.carregarDados();
      }
    });
  }

  excluirObra(obra: ObraResponse): void {
    if (!globalThis.confirm(`Deseja realmente excluir a obra "${obra.titulo}"?`)) return;
    this.acervoService.excluirObra(obra.idObra).subscribe({
      next: () => {
        this.notificationService.sucesso(`Obra "${obra.titulo}" excluída.`);
        this.carregarDados();
      }
    });
  }

  iniciarEdicaoExemplar(ex: ExemplarResponse): void {
    this.editandoExemplarId.set(ex.idExemplar);
    this.formExemplar.patchValue({
      idObra: ex.idObra,
      codigoEtiqueta: ex.codigoEtiqueta,
      status: ex.status
    });
  }

  cancelarEdicaoExemplar(): void {
    this.editandoExemplarId.set(null);
    this.formExemplar.reset({ idObra: 0, codigoEtiqueta: '', status: 'DISPONIVEL' });
  }

  salvarExemplar(): void {
    if (this.formExemplar.invalid || this.salvandoExemplar()) return;
    const { idObra, codigoEtiqueta, status } = this.formExemplar.getRawValue();
    this.salvandoExemplar.set(true);
    const idEdicao = this.editandoExemplarId();
    const req$ = idEdicao
      ? this.acervoService.atualizarExemplar(idEdicao, { idObra, codigoEtiqueta: codigoEtiqueta.trim(), status })
      : this.acervoService.cadastrarExemplar({ idObra, codigoEtiqueta: codigoEtiqueta.trim(), status: 'DISPONIVEL' });

    req$.pipe(finalize(() => this.salvandoExemplar.set(false))).subscribe({
      next: (ex) => {
        this.notificationService.sucesso(
          idEdicao ? `Exemplar "${ex.codigoEtiqueta}" atualizado.` : `Exemplar "${ex.codigoEtiqueta}" adicionado.`
        );
        this.cancelarEdicaoExemplar();
        this.carregarDados();
      }
    });
  }

  excluirExemplar(ex: ExemplarResponse): void {
    if (!globalThis.confirm(`Deseja realmente excluir o exemplar "${ex.codigoEtiqueta}"?`)) return;
    this.acervoService.excluirExemplar(ex.idExemplar).subscribe({
      next: () => {
        this.notificationService.sucesso(`Exemplar "${ex.codigoEtiqueta}" excluído.`);
        this.carregarDados();
      }
    });
  }

  private carregarDados(): void {
    this.acervoService.pesquisarObras({ page: 0, size: 50 }).subscribe({
      next: (pag) => this.obras.set(pag.conteudo ?? [])
    });
    this.acervoService.listarExemplares({ page: 0, size: 50 }).subscribe({
      next: (pag) => this.exemplares.set(pag.conteudo ?? [])
    });
  }
}
