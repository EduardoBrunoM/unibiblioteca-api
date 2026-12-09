import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { ContaAdminService } from '../../../core/services/conta-admin.service';
import { NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-parametros-relatorios',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="admin-page">
      <header>
        <span class="kicker">GOVERNANÇA INSTITUCIONAL · H9 & H10</span>
        <h1>Parâmetros Globais e Relatórios de Circulação</h1>
      </header>

      <div class="forms-grid">
        <form class="card" [formGroup]="formParametros" (ngSubmit)="salvarParametros()" novalidate>
          <h2>Parametrização Global (H9)</h2>
          <div class="grid">
            <label>Taxa multa diária (R$) <input type="number" step="0.5" formControlName="taxaMultaDiaria" /></label>
            <label>Prazo aluno (dias) <input type="number" formControlName="prazoDiasAluno" /></label>
            <label>Limite obras aluno <input type="number" formControlName="limiteObrasAluno" /></label>
            <label>Prazo professor (dias) <input type="number" formControlName="prazoDiasProfessor" /></label>
            <label>Limite obras professor <input type="number" formControlName="limiteObrasProfessor" /></label>
            <label>Dias por renovação <input type="number" formControlName="prazoRenovacaoDias" /></label>
            <label>Máximo de renovações <input type="number" formControlName="limiteMaxRenovacoes" /></label>
          </div>
          <button type="submit" [disabled]="formParametros.invalid || salvandoParametros()">
            {{ salvandoParametros() ? 'Salvando...' : 'Salvar Parâmetros' }}
          </button>
        </form>

        <form class="card" [formGroup]="formRelatorio" (ngSubmit)="exportar()" novalidate>
          <h2>Relatórios de Circulação (H10)</h2>
          <label>Data inicial * <input type="date" formControlName="dataInicio" /></label>
          <label>Data final * <input type="date" formControlName="dataFim" /></label>
          <label>Categoria (opcional) <input type="text" formControlName="categoria" placeholder="Todas" /></label>
          <label>
            Formato *
            <select formControlName="formato">
              <option value="PDF">PDF</option>
              <option value="CSV">CSV</option>
            </select>
          </label>
          <button type="submit" [disabled]="formRelatorio.invalid || exportando()">
            {{ exportando() ? 'Gerando...' : 'Exportar Relatório' }}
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
      .forms-grid { display: grid; grid-template-columns: 1.3fr 1fr; gap: 18px; }
      .card { background: var(--ub-surface-card); border: 1px solid var(--ub-border-subtle); border-radius: var(--ub-radius-card); padding: 20px; display: flex; flex-direction: column; gap: 12px; }
      .grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 10px; }
      label { display: flex; flex-direction: column; gap: 5px; font-size: 12.5px; font-weight: 600; }
      input, select { height: 40px; padding: 0 12px; border: 1px solid var(--ub-border-subtle); border-radius: var(--ub-radius-input); }
      button { height: 40px; border: none; border-radius: var(--ub-radius-button); background: var(--ub-navy-primary); color: #fff; font-weight: 600; cursor: pointer; }
      button:disabled { opacity: 0.5; cursor: not-allowed; }
      @media (max-width: 900px) { .forms-grid, .grid { grid-template-columns: 1fr; } }
    `
  ]
})
export class ParametrosRelatoriosComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly contaAdminService = inject(ContaAdminService);
  private readonly notificationService = inject(NotificationService);

  readonly salvandoParametros = signal<boolean>(false);
  readonly exportando = signal<boolean>(false);

  readonly formParametros = this.fb.nonNullable.group({
    taxaMultaDiaria: [2, [Validators.required, Validators.min(0.01)]],
    prazoDiasAluno: [14, [Validators.required, Validators.min(1)]],
    limiteObrasAluno: [3, [Validators.required, Validators.min(1)]],
    prazoDiasProfessor: [30, [Validators.required, Validators.min(1)]],
    limiteObrasProfessor: [5, [Validators.required, Validators.min(1)]],
    prazoRenovacaoDias: [7, [Validators.required, Validators.min(1)]],
    limiteMaxRenovacoes: [3, [Validators.required, Validators.min(1)]]
  });

  readonly formRelatorio = this.fb.nonNullable.group({
    dataInicio: ['2026-01-01', Validators.required],
    dataFim: ['2026-12-31', Validators.required],
    categoria: [''],
    formato: ['PDF' as 'PDF' | 'CSV', Validators.required]
  });

  ngOnInit(): void {
    this.contaAdminService.obterParametros().subscribe({
      next: (p) => this.formParametros.patchValue(p)
    });
  }

  salvarParametros(): void {
    if (this.formParametros.invalid || this.salvandoParametros()) return;
    this.salvandoParametros.set(true);
    this.contaAdminService
      .atualizarParametros(this.formParametros.getRawValue())
      .pipe(finalize(() => this.salvandoParametros.set(false)))
      .subscribe({
        next: () => this.notificationService.sucesso('Parâmetros globais atualizados com sucesso.')
      });
  }

  exportar(): void {
    if (this.formRelatorio.invalid || this.exportando()) return;
    const { dataInicio, dataFim, formato, categoria } = this.formRelatorio.getRawValue();
    if (dataFim < dataInicio) {
      this.notificationService.erro('A data final deve ser igual ou posterior à data inicial.');
      return;
    }

    this.exportando.set(true);
    this.contaAdminService
      .exportarRelatorio({ dataInicio, dataFim, formato, categoria })
      .pipe(finalize(() => this.exportando.set(false)))
      .subscribe({
        next: (blob) => {
          const url = URL.createObjectURL(blob);
          const link = document.createElement('a');
          link.href = url;
          link.download = `relatorio-circulacao-${dataInicio}-${dataFim}.${formato.toLowerCase()}`;
          link.click();
          URL.revokeObjectURL(url);
          this.notificationService.sucesso(`Relatório ${formato} gerado.`);
        }
      });
  }
}
