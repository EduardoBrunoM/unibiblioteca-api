import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { routes } from '../../app.routes';
import { AuthService } from '../services/auth.service';
import { NotificationService } from '../services/notification.service';
import { httpErrorInterceptor } from './http-error.interceptor';
import { jwtInterceptor } from './jwt.interceptor';

describe('Fase 4 — httpErrorInterceptor (400, 401, 403, 404, 409)', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;
  let notificationService: NotificationService;
  let authService: AuthService;
  let router: Router;

  beforeEach(() => {
    globalThis.localStorage?.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter(routes),
        provideHttpClient(withInterceptors([jwtInterceptor, httpErrorInterceptor])),
        provideHttpClientTesting()
      ]
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    notificationService = TestBed.inject(NotificationService);
    authService = TestBed.inject(AuthService);
    router = TestBed.inject(Router);
  });

  afterEach(() => {
    httpMock.verify();
    globalThis.localStorage?.clear();
  });

  it('deve exibir camposInvalidos em erro 400 Bad Request', () => {
    http.post('/api/obras', {}).subscribe({ error: () => {} });
    httpMock.expectOne('/api/obras').flush(
      {
        status: 400,
        mensagem: 'Dados inválidos',
        camposInvalidos: [{ campo: 'titulo', mensagem: 'Informe o título.' }]
      },
      { status: 400, statusText: 'Bad Request' }
    );
    const toasts = notificationService.notificacoes();
    expect(toasts.some((t) => t.mensagem.includes('Informe o título.'))).toBe(true);
  });

  it('deve limpar sessão e redirecionar para /login em erro 401 fora do login', () => {
    const spyLogout = vi.spyOn(authService, 'logout');
    const spyNav = vi.spyOn(router, 'navigate').mockResolvedValue(true);

    http.get('/api/emprestimos').subscribe({ error: () => {} });
    httpMock.expectOne('/api/emprestimos').flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(spyLogout).toHaveBeenCalledWith(true);
    expect(spyNav).toHaveBeenCalledWith(['/login']);
  });

  it('deve notificar Acesso Negado em 403 e Conflito em 409', () => {
    http.put('/api/parametros', {}).subscribe({ error: () => {} });
    httpMock.expectOne('/api/parametros').flush({}, { status: 403, statusText: 'Forbidden' });

    http.post('/api/reservas', {}).subscribe({ error: () => {} });
    httpMock
      .expectOne('/api/reservas')
      .flush({ mensagem: 'Usuário possui multa pendente.' }, { status: 409, statusText: 'Conflict' });

    const toasts = notificationService.notificacoes();
    expect(toasts.some((t) => t.titulo.includes('403'))).toBe(true);
    expect(toasts.some((t) => t.mensagem.includes('multa pendente'))).toBe(true);
  });
});
