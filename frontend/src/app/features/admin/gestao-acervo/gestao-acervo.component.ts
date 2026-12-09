import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { ObraResponse } from '../../../core/models/acervo.models';
import { AcervoService } from '../../../core/services/acervo.service';
import { NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-gestao-acervo',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="admin-page">
      <header>
        <span class="kicker">GESTÃO DO ACERVO · OBRAS E EXEMPLARES</span>
        <h1>Gestão Mestre do Acervo</h1>
      </header>

      <div class="forms-grid">
        <form class="card" [formGroup]="formObra" (ngSubmit)="salvarObra()" novalidate>
          <h2>Cadastrar Nova Obra</h2>
          <label>Título * <input type="text" formControlName="titulo" /></label>
          <label>Autor * <input type="text" formControlName="autor" /></label>
          <label>ISBN * <input type="text" formControlName="isbn" /></label>
          <label>Editora * <input type="text" formControlName="editora" /></label>
          <label>Categoria * <input type="text" formControlName="categoria" /></label>
          <button type="submit" [disabled]="formObra.invalid || salvandoObra()">
            {{ salvandoObra() ? 'Salvando...' : 'Cadastrar Obra' }}
          </button>
        </form>

        <form class="card" [formGroup]="formExemplar" (ngSubmit)="salvarExemplar()" novalidate>
          <h2>Adicionar Exemplar Físico</h2>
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
          <button type="submit" [disabled]="formExemplar.invalid || formExemplar.value.idObra === 0 || salvandoExemplar()">
            {{ salvandoExemplar() ? 'Adicionando...' : 'Adicionar Exemplar' }}
          </button>
        </form>
      </div>
    </div>
  `,
  styles: [
    `
      .admin-page { display: flex; flex-direction: column; gap: 20px; }
      .kicker { font-size: 11px; font-weight: 700; letter-spacing: 1.4px; color: var(--ub-accent-blue); }
      h1 { margin: 4px 0 0; font-size: 28px; color: var(--ub-heading-ink); }
      .forms-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 18px; }
      .card { background: var(--ub-surface-card); border: 1px solid var(--ub-border-subtle); border-radius: var(--ub-radius-card); padding: 20px; display: flex; flex-direction: column; gap: 12px; }
      .card h2 { margin: 0 0 4px; font-size: 18px; color: var(--ub-heading-ink); }
      label { display: flex; flex-direction: column; gap: 5px; font-size: 12.5px; font-weight: 600; color: var(--ub-heading-ink); }
      input, select { height: 40px; padding: 0 12px; border: 1px solid var(--ub-border-subtle); border-radius: var(--ub-radius-input); }
      button { height: 40px; border: none; border-radius: var(--ub-radius-button); background: var(--ub-navy-primary); color: #fff; font-weight: 600; cursor: pointer; }
      button:disabled { opacity: 0.5; cursor: not-allowed; }
      @media (max-width: 900px) { .forms-grid { grid-template-columns: 1fr; } }
    `
  ]
})
export class GestaoAcervoComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly acervoService = inject(AcervoService);
  private readonly notificationService = inject(NotificationService);

  readonly obras = signal<ObraResponse[]>([]);
  readonly salvandoObra = signal<boolean>(false);
  readonly salvandoExemplar = signal<boolean>(false);

  readonly formObra = this.fb.nonNullable.group({
    titulo: ['', Validators.required],
    autor: ['', Validators.required],
    isbn: ['', Validators.required],
    editora: ['', Validators.required],
    categoria: ['', Validators.required]
  });

  readonly formExemplar = this.fb.nonNullable.group({
    idObra: [0, Validators.min(1)],
    codigoEtiqueta: ['', Validators.required]
  });

  ngOnInit(): void {
    this.carregarObras();
  }

  salvarObra(): void {
    if (this.formObra.invalid || this.salvandoObra()) return;
    this.salvandoObra.set(true);
    this.acervoService
      .cadastrarObra(this.formObra.getRawValue())
      .pipe(finalize(() => this.salvandoObra.set(false)))
      .subscribe({
        next: (obra) => {
          this.notificationService.sucesso(`Obra "${obra.titulo}" cadastrada.`);
          this.formObra.reset();
          this.carregarObras();
        }
      });
  }

  salvarExemplar(): void {
    if (this.formExemplar.invalid || this.salvandoExemplar()) return;
    const { idObra, codigoEtiqueta } = this.formExemplar.getRawValue();
    this.salvandoExemplar.set(true);
    this.acervoService
      .cadastrarExemplar({ idObra, codigoEtiqueta: codigoEtiqueta.trim(), status: 'DISPONIVEL' })
      .pipe(finalize(() => this.salvandoExemplar.set(false)))
      .subscribe({
        next: (ex) => {
          this.notificationService.sucesso(`Exemplar "${ex.codigoEtiqueta}" adicionado.`);
          this.formExemplar.patchValue({ codigoEtiqueta: '' });
        }
      });
  }

  private carregarObras(): void {
    this.acervoService.pesquisarObras({ page: 0, size: 50 }).subscribe({
      next: (pag) => this.obras.set(pag.conteudo ?? [])
    });
  }
}
