import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/guards/auth.guard';
import { criarRoleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () =>
      import('./features/auth/login/login.component').then((m) => m.LoginComponent)
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./shared/layout/app-shell/app-shell.component').then((m) => m.AppShellComponent),
    children: [
      {
        path: '',
        pathMatch: 'full',
        redirectTo: 'inicio'
      },
      {
        path: 'inicio',
        data: { tituloSecao: 'Início' },
        loadComponent: () =>
          import('./features/dashboard/dashboard.component').then((m) => m.DashboardComponent)
      },
      {
        path: 'catalogo',
        data: { tituloSecao: 'Catálogo' },
        loadComponent: () =>
          import('./features/acervo/catalogo-obras/catalogo-obras.component').then(
            (m) => m.CatalogoObrasComponent
          )
      },
      {
        path: 'catalogo/:idObra',
        data: { tituloSecao: 'Detalhes da Obra' },
        loadComponent: () =>
          import('./features/acervo/obra-detalhe/obra-detalhe.component').then(
            (m) => m.ObraDetalheComponent
          )
      },
      {
        path: 'minha-conta',
        canActivate: [criarRoleGuard(['ROLE_ALUNO', 'ROLE_PROFESSOR'])],
        data: { tituloSecao: 'Minha Conta', abaInicial: 'emprestimos' },
        loadComponent: () =>
          import('./features/minha-conta/minha-conta.component').then(
            (m) => m.MinhaContaComponent
          )
      },
      {
        path: 'minhas-reservas',
        canActivate: [criarRoleGuard(['ROLE_ALUNO', 'ROLE_PROFESSOR'])],
        data: { tituloSecao: 'Minhas Reservas', abaInicial: 'reservas' },
        loadComponent: () =>
          import('./features/minha-conta/minha-conta.component').then(
            (m) => m.MinhaContaComponent
          )
      },
      {
        path: 'meus-emprestimos',
        canActivate: [criarRoleGuard(['ROLE_ALUNO', 'ROLE_PROFESSOR'])],
        data: { tituloSecao: 'Meus Empréstimos', abaInicial: 'emprestimos' },
        loadComponent: () =>
          import('./features/minha-conta/minha-conta.component').then(
            (m) => m.MinhaContaComponent
          )
      },
      {
        path: 'historico',
        canActivate: [criarRoleGuard(['ROLE_ALUNO', 'ROLE_PROFESSOR'])],
        data: { tituloSecao: 'Histórico', abaInicial: 'historico' },
        loadComponent: () =>
          import('./features/minha-conta/minha-conta.component').then(
            (m) => m.MinhaContaComponent
          )
      },
      {
        path: 'minhas-multas',
        canActivate: [criarRoleGuard(['ROLE_ALUNO', 'ROLE_PROFESSOR'])],
        data: { tituloSecao: 'Multas', abaInicial: 'multas' },
        loadComponent: () =>
          import('./features/minha-conta/minha-conta.component').then(
            (m) => m.MinhaContaComponent
          )
      },
      {
        path: 'sugestoes',
        canActivate: [criarRoleGuard(['ROLE_PROFESSOR'])],
        data: { tituloSecao: 'Sugerir Aquisição' },
        loadComponent: () =>
          import('./features/docente/sugestao-aquisicao/sugestao-aquisicao.component').then(
            (m) => m.SugestaoAquisicaoComponent
          )
      },
      {
        path: 'balcao',
        canActivate: [criarRoleGuard(['ROLE_FUNCIONARIO'])],
        data: { tituloSecao: 'Balcão Presencial' },
        loadComponent: () =>
          import('./features/balcao/balcao-emprestimos.component').then(
            (m) => m.BalcaoEmprestimosComponent
          )
      },
      {
        path: 'admin/acervo',
        canActivate: [criarRoleGuard(['ROLE_FUNCIONARIO', 'ROLE_ADMIN'])],
        data: { tituloSecao: 'Gestão do Acervo' },
        loadComponent: () =>
          import('./features/admin/gestao-acervo/gestao-acervo.component').then(
            (m) => m.GestaoAcervoComponent
          )
      },
      {
        path: 'admin/usuarios',
        canActivate: [criarRoleGuard(['ROLE_ADMIN'])],
        data: { tituloSecao: 'Gestão de Usuários' },
        loadComponent: () =>
          import('./features/admin/gestao-usuarios/gestao-usuarios.component').then(
            (m) => m.GestaoUsuariosComponent
          )
      },
      {
        path: 'admin/parametros',
        canActivate: [criarRoleGuard(['ROLE_ADMIN'])],
        data: { tituloSecao: 'Parâmetros e Relatórios' },
        loadComponent: () =>
          import(
            './features/admin/parametros-relatorios/parametros-relatorios.component'
          ).then((m) => m.ParametrosRelatoriosComponent)
      }
    ]
  },
  {
    path: '**',
    redirectTo: 'inicio'
  }
];
