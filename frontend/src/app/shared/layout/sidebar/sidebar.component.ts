import { CommonModule } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { RoleUsuario } from '../../../core/models/auth.models';
import { AuthService } from '../../../core/services/auth.service';

export interface ItemNavegacaoLateral {
  rotulo: string;
  rota: string;
  icone: string;
  roles: readonly RoleUsuario[];
}

const ITENS_NAVEGACAO: readonly ItemNavegacaoLateral[] = [
  {
    rotulo: 'Início',
    rota: '/inicio',
    icone: '/assets/figma/nav-home.svg',
    roles: ['ROLE_ALUNO', 'ROLE_PROFESSOR', 'ROLE_FUNCIONARIO', 'ROLE_ADMIN']
  },
  {
    rotulo: 'Catálogo',
    rota: '/catalogo',
    icone: '/assets/figma/nav-grid.svg',
    roles: ['ROLE_ALUNO', 'ROLE_PROFESSOR', 'ROLE_FUNCIONARIO', 'ROLE_ADMIN']
  },
  {
    rotulo: 'Minhas Reservas',
    rota: '/minhas-reservas',
    icone: '/assets/figma/nav-bookmark.svg',
    roles: ['ROLE_ALUNO', 'ROLE_PROFESSOR']
  },
  {
    rotulo: 'Meus Empréstimos',
    rota: '/meus-emprestimos',
    icone: '/assets/figma/nav-loan.svg',
    roles: ['ROLE_ALUNO', 'ROLE_PROFESSOR']
  },
  {
    rotulo: 'Histórico',
    rota: '/historico',
    icone: '/assets/figma/nav-clock.svg',
    roles: ['ROLE_ALUNO', 'ROLE_PROFESSOR']
  },
  {
    rotulo: 'Multas',
    rota: '/minhas-multas',
    icone: '/assets/figma/nav-wallet.svg',
    roles: ['ROLE_ALUNO', 'ROLE_PROFESSOR']
  },
  {
    rotulo: 'Sugerir Aquisição',
    rota: '/sugestoes',
    icone: '/assets/figma/nav-bookmark.svg',
    roles: ['ROLE_PROFESSOR']
  },
  {
    rotulo: 'Balcão Presencial',
    rota: '/balcao',
    icone: '/assets/figma/nav-loan.svg',
    roles: ['ROLE_FUNCIONARIO']
  },
  {
    rotulo: 'Gestão do Acervo',
    rota: '/admin/acervo',
    icone: '/assets/figma/nav-grid.svg',
    roles: ['ROLE_FUNCIONARIO', 'ROLE_ADMIN']
  },
  {
    rotulo: 'Gestão de Usuários',
    rota: '/admin/usuarios',
    icone: '/assets/figma/nav-home.svg',
    roles: ['ROLE_ADMIN']
  },
  {
    rotulo: 'Parâmetros e Relatórios',
    rota: '/admin/parametros',
    icone: '/assets/figma/nav-wallet.svg',
    roles: ['ROLE_ADMIN']
  }
];

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.css'
})
export class SidebarComponent {
  readonly authService = inject(AuthService);

  readonly tituloEspaco = computed<string>(() => {
    switch (this.authService.perfilAtual()) {
      case 'ROLE_FUNCIONARIO':
        return 'ATENDIMENTO DE BALCÃO';
      case 'ROLE_ADMIN':
        return 'ADMINISTRAÇÃO MESTRE';
      case 'ROLE_PROFESSOR':
        return 'ESPAÇO DOCENTE';
      default:
        return 'ESPAÇO ACADÊMICO';
    }
  });

  readonly itensPermitidos = computed<readonly ItemNavegacaoLateral[]>(() => {
    const perfil = this.authService.perfilAtual();
    if (!perfil) {
      return [];
    }
    return ITENS_NAVEGACAO.filter((item) => item.roles.includes(perfil));
  });
}
