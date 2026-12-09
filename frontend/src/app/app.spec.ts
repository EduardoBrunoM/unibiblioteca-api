import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { routes } from './app.routes';
import { jwtInterceptor } from './core/interceptors/jwt.interceptor';
import { AuthService } from './core/services/auth.service';
import { LoginComponent } from './features/auth/login/login.component';

function criarJwtFalso(payload: Record<string, unknown>): string {
  const header = btoa(JSON.stringify({ alg: 'HS256', typ: 'JWT' }));
  const corpo = btoa(JSON.stringify(payload));
  return `${header}.${corpo}.assinatura-teste`;
}

describe('Fase 1 — Autenticação JWT, Interceptor, Guards e Navegação de Login', () => {
  let httpMock: HttpTestingController;
  let authService: AuthService;
  let router: Router;

  beforeEach(async () => {
    globalThis.localStorage?.clear();

    await TestBed.configureTestingModule({
      providers: [
        provideRouter(routes),
        provideHttpClient(withInterceptors([jwtInterceptor])),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    authService = TestBed.inject(AuthService);
    router = TestBed.inject(Router);
  });

  afterEach(() => {
    httpMock.verify();
    globalThis.localStorage?.clear();
  });

  it('deve redirecionar visitante não autenticado de /inicio para /login', async () => {
    const harness = await RouterTestingHarness.create('/inicio');
    expect(router.url).toContain('/login');
    expect(harness.routeNativeElement?.textContent).toContain('Acesse sua conta');
  });

  it('deve autenticar via POST /api/auth/token, armazenar JWT e navegar para /inicio', async () => {
    const harness = await RouterTestingHarness.create('/login');
    const loginComp = harness.routeDebugElement?.componentInstance as LoginComponent;

    loginComp.formularioLogin.setValue({
      email: 'mariana.costa@uea.edu.br',
      senha: 'Senha@123'
    });
    loginComp.submeterLogin();

    const req = httpMock.expectOne('/api/auth/token');
    expect(req.request.method).toBe('POST');
    expect(req.request.headers.has('Authorization')).toBe(false);

    const expFuturo = Math.floor(Date.now() / 1000) + 3600;
    const tokenJwt = criarJwtFalso({
      sub: 'mariana.costa@uea.edu.br',
      idUsuario: 10,
      matricula: '2026001',
      nome: 'Mariana Costa',
      roles: ['ROLE_ALUNO'],
      exp: expFuturo
    });

    req.flush({
      accessToken: tokenJwt,
      tokenType: 'Bearer',
      expiresIn: 3600,
      idUsuario: 10,
      nome: 'Mariana Costa',
      perfil: 'ROLE_ALUNO'
    });

    await harness.fixture.whenStable();
    const reqDashboard = httpMock.match((r) => r.url === '/api/obras');
    reqDashboard.forEach((r) =>
      r.flush({
        conteudo: [],
        paginaAtual: 0,
        tamanhoPagina: 4,
        totalElementos: 0,
        totalPaginas: 0,
        ultima: true
      })
    );
    harness.detectChanges();

    expect(authService.estaAutenticado()).toBe(true);
    expect(authService.perfilAtual()).toBe('ROLE_ALUNO');
    expect(router.url).toBe('/inicio');
    expect(harness.routeNativeElement?.textContent).toContain('Olá, Mariana!');
  });

  it('deve exibir erro amigável em credenciais inválidas (401) mantendo o identificador digitado', async () => {
    const harness = await RouterTestingHarness.create('/login');
    const loginComp = harness.routeDebugElement?.componentInstance as LoginComponent;

    loginComp.formularioLogin.setValue({
      email: '2026001',
      senha: 'errada'
    });
    loginComp.submeterLogin();

    const req = httpMock.expectOne('/api/auth/token');
    req.flush(
      { status: 401, mensagem: 'Credenciais inválidas.' },
      { status: 401, statusText: 'Unauthorized' }
    );

    harness.detectChanges();

    expect(authService.estaAutenticado()).toBe(false);
    expect(loginComp.formularioLogin.controls.email.value).toBe('2026001');
    expect(loginComp.erroAutenticacao()).toContain('Credenciais inválidas.');
  });

  it('deve anexar cabeçalho Authorization Bearer nas chamadas autenticadas /api/**', () => {
    const http = TestBed.inject(HttpClient);
    const expFuturo = Math.floor(Date.now() / 1000) + 3600;
    const tokenJwt = criarJwtFalso({
      sub: 'admin@uea.edu.br',
      roles: ['ROLE_ADMIN'],
      exp: expFuturo
    });

    authService.login({ email: 'admin@uea.edu.br', senha: '123' }).subscribe();
    httpMock.expectOne('/api/auth/token').flush({
      accessToken: tokenJwt,
      tokenType: 'Bearer',
      expiresIn: 3600,
      idUsuario: 1,
      nome: 'Administrador Geral',
      perfil: 'ROLE_ADMIN'
    });

    http.get('/api/auth/me').subscribe();
    const meReq = httpMock.expectOne('/api/auth/me');
    expect(meReq.request.headers.get('Authorization')).toBe(`Bearer ${tokenJwt}`);
    meReq.flush({
      idUsuario: 1,
      nome: 'Administrador Geral',
      email: 'admin@uea.edu.br',
      matricula: 'ADM001',
      tipoUsuario: 'ADMIN',
      statusConta: 'ATIVA'
    });
  });

  it('deve bloquear navegação de ROLE_ALUNO para rota restrita /balcao (ROLE_FUNCIONARIO)', async () => {
    const expFuturo = Math.floor(Date.now() / 1000) + 3600;
    const tokenAluno = criarJwtFalso({
      sub: 'aluno@uea.edu.br',
      roles: ['ROLE_ALUNO'],
      exp: expFuturo
    });

    authService.login({ email: 'aluno@uea.edu.br', senha: '123' }).subscribe();
    httpMock.expectOne('/api/auth/token').flush({
      accessToken: tokenAluno,
      tokenType: 'Bearer',
      expiresIn: 3600,
      idUsuario: 7,
      nome: 'Carlos Aluno',
      perfil: 'ROLE_ALUNO'
    });

    await RouterTestingHarness.create('/balcao');
    httpMock
      .match((r) => r.url === '/api/obras')
      .forEach((r) =>
        r.flush({
          conteudo: [],
          paginaAtual: 0,
          tamanhoPagina: 4,
          totalElementos: 0,
          totalPaginas: 0,
          ultima: true
        })
      );
    expect(router.url).toBe('/inicio');
    expect(authService.avisoPermissao()).toContain('não possui permissão');
  });
});
