import { CommonModule } from '@angular/common';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { AuthService } from '../../../core/services/auth.service';
import { SidebarComponent } from '../sidebar/sidebar.component';
import { TopbarComponent } from '../topbar/topbar.component';

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [CommonModule, RouterOutlet, SidebarComponent, TopbarComponent],
  templateUrl: './app-shell.component.html',
  styleUrl: './app-shell.component.css'
})
export class AppShellComponent {
  readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly activatedRoute = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);

  readonly tituloSecaoAtual = signal<string>('Início');

  constructor() {
    this.atualizarTituloRota();
    this.router.events
      .pipe(
        filter((evento): evento is NavigationEnd => evento instanceof NavigationEnd),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(() => this.atualizarTituloRota());
  }

  fecharAvisoPermissao(): void {
    this.authService.limparAvisoPermissao();
  }

  private atualizarTituloRota(): void {
    let rotaFolha: ActivatedRoute | null = this.activatedRoute;
    while (rotaFolha?.firstChild) {
      rotaFolha = rotaFolha.firstChild;
    }
    const titulo = (rotaFolha?.snapshot?.data?.['tituloSecao'] as string | undefined) || 'Início';
    this.tituloSecaoAtual.set(titulo);
  }
}
