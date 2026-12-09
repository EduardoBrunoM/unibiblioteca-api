import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { ObraResponse } from '../../core/models/acervo.models';
import { AcervoService } from '../../core/services/acervo.service';
import { AuthService } from '../../core/services/auth.service';
import { EditorialCoverComponent } from '../../shared/components/editorial-cover/editorial-cover.component';
import { KpiCardComponent } from '../../shared/components/kpi-card/kpi-card.component';
import { StatusPillComponent } from '../../shared/components/status-pill/status-pill.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, KpiCardComponent, EditorialCoverComponent, StatusPillComponent],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit {
  readonly authService = inject(AuthService);
  private readonly acervoService = inject(AcervoService);

  readonly obrasDestaque = signal<ObraResponse[]>([]);
  readonly totalObrasAcervo = signal<number>(0);
  readonly carregando = signal<boolean>(true);

  readonly ehPerfilAcademico = computed<boolean>(() =>
    this.authService.possuiAlgumaRole(['ROLE_ALUNO', 'ROLE_PROFESSOR'])
  );

  ngOnInit(): void {
    this.acervoService
      .pesquisarObras({ page: 0, size: 4, sort: 'titulo,asc' })
      .pipe(finalize(() => this.carregando.set(false)))
      .subscribe({
        next: (pagina) => {
          this.obrasDestaque.set(pagina.conteudo ?? []);
          this.totalObrasAcervo.set(pagina.totalElementos ?? 0);
        }
      });
  }
}
