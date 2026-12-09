import { CommonModule } from '@angular/common';
import { Component, inject, input } from '@angular/core';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-topbar',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './topbar.component.html',
  styleUrl: './topbar.component.css'
})
export class TopbarComponent {
  readonly authService = inject(AuthService);
  readonly secaoAtual = input<string>('Início');

  encerrarSessao(): void {
    this.authService.logout(true);
  }
}
