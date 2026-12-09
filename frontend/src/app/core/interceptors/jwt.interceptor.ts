import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';

const ROTAS_PUBLICAS_AUTH = ['/api/auth/token', '/api/auth/login'];

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  const ehRotaApi = req.url.startsWith('/api/') || req.url === '/api' || req.url.includes('/api/');
  const ehEndpointPublicoLogin = ROTAS_PUBLICAS_AUTH.some((rota) => req.url.includes(rota));

  if (!ehRotaApi || ehEndpointPublicoLogin) {
    return next(req);
  }

  const authService = inject(AuthService);
  const accessToken = authService.obterAccessToken();

  if (!accessToken) {
    return next(req);
  }

  const requisicaoAutenticada = req.clone({
    setHeaders: {
      Authorization: `Bearer ${accessToken}`
    }
  });

  return next(requisicaoAutenticada);
};
