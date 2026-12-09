import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { ObraResponse } from '../../../core/models/acervo.models';
import { AcervoService } from '../../../core/services/acervo.service';
import { AuthService } from '../../../core/services/auth.service';
import { EditorialCoverComponent } from '../../../shared/components/editorial-cover/editorial-cover.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatusPillComponent } from '../../../shared/components/status-pill/status-pill.component';

@Component({
  selector: 'app-catalogo-obras',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink,
    EditorialCoverComponent,
    StatusPillComponent,
    PaginationComponent
  ],
  templateUrl: './catalogo-obras.component.html',
  styleUrl: './catalogo-obras.component.css'
})
export class CatalogoObrasComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly acervoService = inject(AcervoService);
  readonly authService = inject(AuthService);

  readonly obras = signal<ObraResponse[]>([]);
  readonly carregando = signal<boolean>(false);
  readonly erroConsulta = signal<string | null>(null);
  readonly paginaAtual = signal<number>(0);
  readonly totalPaginas = signal<number>(0);
  readonly totalElementos = signal<number>(0);
  readonly ultimaPagina = signal<boolean>(true);

  readonly podeGerenciarAcervo = computed<boolean>(() =>
    this.authService.possuiAlgumaRole(['ROLE_ADMIN', 'ROLE_FUNCIONARIO'])
  );

  readonly formularioFiltros = this.fb.nonNullable.group({
    titulo: [''],
    autor: [''],
    categoria: [''],
    isbn: ['']
  });

  ngOnInit(): void {
    this.buscarObras(0);
  }

  pesquisar(): void {
    this.buscarObras(0);
  }

  limparFiltros(): void {
    this.formularioFiltros.reset({
      titulo: '',
      autor: '',
      categoria: '',
      isbn: ''
    });
    this.buscarObras(0);
  }

  irParaPagina(pagina: number): void {
    this.buscarObras(pagina);
  }

  private buscarObras(pagina: number): void {
    this.carregando.set(true);
    this.erroConsulta.set(null);

    const valores = this.formularioFiltros.getRawValue();
    this.acervoService
      .pesquisarObras({
        ...valores,
        page: pagina,
        size: 20,
        sort: 'titulo,asc'
      })
      .pipe(finalize(() => this.carregando.set(false)))
      .subscribe({
        next: (resposta) => {
          this.obras.set(resposta.conteudo ?? []);
          this.paginaAtual.set(resposta.paginaAtual ?? 0);
          this.totalPaginas.set(resposta.totalPaginas ?? 0);
          this.totalElementos.set(resposta.totalElementos ?? 0);
          this.ultimaPagina.set(resposta.ultima ?? true);
        },
        error: () => {
          this.erroConsulta.set('Não foi possível consultar o catálogo de obras no momento.');
        }
      });
  }
}
