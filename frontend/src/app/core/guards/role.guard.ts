import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivateFn, Router } from '@angular/router';
import { RoleUsuario } from '../models/auth.models';
import { AuthService } from '../services/auth.service';

export function criarRoleGuard(rolesPermitidas: readonly RoleUsuario[]): CanActivateFn {
  return (_route, state) => {
    const authService = inject(AuthService);
    const router = inject(Router);

    if (!authService.estaAutenticado()) {
      return router.createUrlTree(['/login'], {
        queryParams: { returnUrl: state.url }
      });
    }

    if (authService.possuiAlgumaRole(rolesPermitidas)) {
      return true;
    }

    authService.registrarAvisoPermissao(
      `Acesso restrito: seu perfil (${authService.rotuloPerfilAtual()}) não possui permissão para acessar "${state.url}".`
    );

    return router.createUrlTree([authService.rotaInicialPorPerfil()]);
  };
}

export const roleGuard: CanActivateFn = (route: ActivatedRouteSnapshot, state) => {
  const rolesDaRota = (route.data?.['roles'] as readonly RoleUsuario[] | undefined) ?? [];
  if (rolesDaRota.length === 0) {
    return true;
  }
  return criarRoleGuard(rolesDaRota)(route, state);
};
