import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { ErroResposta } from '../models/common.models';
import { AuthService } from '../services/auth.service';
import { NotificationService } from '../services/notification.service';

export const httpErrorInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const notificationService = inject(NotificationService);

  return next(req).pipe(
    catchError((erro: HttpErrorResponse) => {
      const ehLogin = req.url.includes('/api/auth/token') || req.url.includes('/api/auth/login');
      const corpo = erro.error as Partial<ErroResposta> | null;

      if (erro.status === 401 && !ehLogin) {
        authService.logout(true);
        notificationService.aviso(
          'Sua sessão expirou ou o token é inválido. Faça login novamente.',
          'Sessão expirada (401)'
        );
      } else if (erro.status === 403) {
        notificationService.erro(
          corpo?.mensagem || 'Seu perfil não possui permissão para executar esta operação.',
          'Acesso negado (403)'
        );
      } else if (erro.status === 400 && !ehLogin) {
        const campos = corpo?.camposInvalidos?.map((c) => c.mensagem).join(' ');
        notificationService.erro(
          campos || corpo?.mensagem || 'Verifique os dados informados.',
          'Dados inválidos (400)'
        );
      } else if (erro.status === 404) {
        notificationService.aviso(
          corpo?.mensagem || 'Registro não localizado no acervo.',
          'Não encontrado (404)'
        );
      } else if (erro.status === 409) {
        notificationService.aviso(
          corpo?.mensagem || 'A operação conflita com uma regra de negócio vigente.',
          'Conflito de regra (409)'
        );
      } else if (erro.status === 0 || erro.status >= 500) {
        notificationService.erro(
          'Servidor indisponível no momento. Verifique se a API (:8081) está ativa.',
          'Falha de comunicação'
        );
      }

      return throwError(() => erro);
    })
  );
};
