import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { routes } from '../../app.routes';
import { jwtInterceptor } from '../../core/interceptors/jwt.interceptor';
import { AuthService } from '../../core/services/auth.service';
import { CatalogoObrasComponent } from './catalogo-obras/catalogo-obras.component';

function autenticarPerfilTeste(
  authService: AuthService,
  httpMock: HttpTestingController,
  perfil: 'ROLE_ALUNO' | 'ROLE_ADMIN'
): void {
  const payload = btoa(
    JSON.stringify({
      sub: `${perfil.toLowerCase()}@uea.edu.br`,
      idUsuario: 1,
      nome: 'Usuário Teste',
      roles: [perfil],
      exp: Math.floor(Date.now() / 1000) + 3600
    })
  );
  const header = btoa(JSON.stringify({ alg: 'HS256', typ: 'JWT' }));

  authService.login({ email: 'teste@uea.edu.br', senha: '123' }).subscribe();
  httpMock.expectOne('/api/auth/token').flush({
    accessToken: `${header}.${payload}.sig`,
    tokenType: 'Bearer',
    expiresIn: 3600,
    idUsuario: 1,
    nome: 'Usuário Teste',
    perfil
  });
}

describe('Fase 2 — Módulo de Obras, Filtros Paginados e Controle Visual por Perfil', () => {
  let httpMock: HttpTestingController;
  let authService: AuthService;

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
  });

  afterEach(() => {
    httpMock.verify();
    globalThis.localStorage?.clear();
  });

  it('deve listar obras paginadas via GET /api/obras, aplicar filtros e ocultar botão admin para ROLE_ALUNO', async () => {
    autenticarPerfilTeste(authService, httpMock, 'ROLE_ALUNO');

    const harness = await RouterTestingHarness.create('/catalogo');
    const reqInicial = httpMock.expectOne(
      (r) => r.url === '/api/obras' && r.params.get('page') === '0' && r.params.get('size') === '20'
    );
    reqInicial.flush({
      conteudo: [
        {
          idObra: 1,
          titulo: 'Engenharia de Software Moderna',
          autor: 'Marco Tulio Valente',
          isbn: '978-6500019506',
          editora: 'Independente',
          categoria: 'Engenharia de Software',
          totalExemplares: 2,
          exemplaresDisponiveis: 2
        }
      ],
      paginaAtual: 0,
      tamanhoPagina: 20,
      totalElementos: 1,
      totalPaginas: 1,
      ultima: true
    });

    harness.detectChanges();
    const html = harness.routeNativeElement?.textContent ?? '';
    expect(html).toContain('Engenharia de Software Moderna');
    expect(html).toContain('2 de 2 disponível(is)');
    expect(harness.routeNativeElement?.querySelector('[data-testid="btn-gerenciar-acervo"]')).toBeNull();

    const comp = harness.fixture.debugElement.query(By.directive(CatalogoObrasComponent))
      .componentInstance as CatalogoObrasComponent;
    comp.formularioFiltros.patchValue({ titulo: 'Sistemas', autor: 'Tanenbaum' });
    comp.pesquisar();

    const reqFiltro = httpMock.expectOne(
      (r) =>
        r.url === '/api/obras' &&
        r.params.get('titulo') === 'Sistemas' &&
        r.params.get('autor') === 'Tanenbaum'
    );
    reqFiltro.flush({
      conteudo: [],
      paginaAtual: 0,
      tamanhoPagina: 20,
      totalElementos: 0,
      totalPaginas: 0,
      ultima: true
    });
    harness.detectChanges();
    expect(harness.routeNativeElement?.querySelector('[data-testid="catalogo-empty-state"]')).not.toBeNull();
  });

  it('deve exibir detalhes da obra, exemplares e bloquear botão Reservar quando houver estoque disponível', async () => {
    autenticarPerfilTeste(authService, httpMock, 'ROLE_ALUNO');

    const harness = await RouterTestingHarness.create('/catalogo/1');
    httpMock.expectOne('/api/obras/1').flush({
      idObra: 1,
      titulo: 'Engenharia de Software Moderna',
      autor: 'Marco Tulio Valente',
      isbn: '978-6500019506',
      editora: 'Independente',
      categoria: 'Engenharia de Software',
      totalExemplares: 2,
      exemplaresDisponiveis: 1
    });
    httpMock.expectOne((r) => r.url === '/api/exemplares' && r.params.get('idObra') === '1').flush({
      conteudo: [
        {
          idExemplar: 10,
          codigoEtiqueta: 'UEA-ESM-001',
          status: 'DISPONIVEL',
          idObra: 1,
          tituloObra: 'Engenharia de Software Moderna',
          isbnObra: '978-6500019506'
        }
      ],
      paginaAtual: 0,
      tamanhoPagina: 50,
      totalElementos: 1,
      totalPaginas: 1,
      ultima: true
    });

    harness.detectChanges();
    const el = harness.routeNativeElement as HTMLElement;
    expect(el.textContent).toContain('UEA-ESM-001');
    const btnReserva = el.querySelector('[data-testid="btn-solicitar-reserva"]') as HTMLButtonElement;
    expect(btnReserva).not.toBeNull();
    expect(btnReserva.disabled).toBe(true);
  });

  it('deve exibir botão Gerenciar Acervo no catálogo para ROLE_ADMIN', async () => {
    autenticarPerfilTeste(authService, httpMock, 'ROLE_ADMIN');

    const harness = await RouterTestingHarness.create('/catalogo');
    httpMock.expectOne((r) => r.url === '/api/obras').flush({
      conteudo: [],
      paginaAtual: 0,
      tamanhoPagina: 20,
      totalElementos: 0,
      totalPaginas: 0,
      ultima: true
    });

    harness.detectChanges();
    expect(harness.routeNativeElement?.querySelector('[data-testid="btn-gerenciar-acervo"]')).not.toBeNull();
  });
});
