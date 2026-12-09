import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { routes } from '../app.routes';
import { jwtInterceptor } from '../core/interceptors/jwt.interceptor';
import { AuthService } from '../core/services/auth.service';
import { BalcaoEmprestimosComponent } from './balcao/balcao-emprestimos.component';

function autenticar(
  authService: AuthService,
  httpMock: HttpTestingController,
  perfil: 'ROLE_ALUNO' | 'ROLE_FUNCIONARIO'
): void {
  const payload = btoa(
    JSON.stringify({
      sub: `${perfil.toLowerCase()}@uea.edu.br`,
      idUsuario: 10,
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
    idUsuario: 10,
    nome: 'Usuário Teste',
    perfil
  });
}

describe('Fase 3 — Empréstimos, Reservas, Renovação Online e Balcão', () => {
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

  it('deve registrar reserva via POST /api/reservas quando obra estiver com 0 exemplares disponíveis', async () => {
    autenticar(authService, httpMock, 'ROLE_ALUNO');

    const harness = await RouterTestingHarness.create('/catalogo/2');
    httpMock.expectOne('/api/obras/2').flush({
      idObra: 2,
      titulo: 'Sistemas Operacionais Modernos',
      autor: 'Andrew S. Tanenbaum',
      isbn: '978-8543005676',
      editora: 'Pearson',
      categoria: 'Sistemas de Computacao',
      totalExemplares: 1,
      exemplaresDisponiveis: 0
    });
    httpMock.expectOne((r) => r.url === '/api/exemplares').flush({
      conteudo: [],
      paginaAtual: 0,
      tamanhoPagina: 50,
      totalElementos: 0,
      totalPaginas: 0,
      ultima: true
    });

    harness.detectChanges();
    const btn = harness.routeNativeElement?.querySelector(
      '[data-testid="btn-solicitar-reserva"]'
    ) as HTMLButtonElement;
    expect(btn.disabled).toBe(false);
    btn.click();

    const reqReserva = httpMock.expectOne('/api/reservas');
    expect(reqReserva.request.method).toBe('POST');
    reqReserva.flush({
      idReserva: 55,
      idUsuario: 10,
      nomeUsuario: 'Usuário Teste',
      matriculaUsuario: '20261001',
      idObra: 2,
      tituloObra: 'Sistemas Operacionais Modernos',
      dataReserva: '2026-12-09',
      posicaoFila: 1,
      status: 'ATIVA'
    });

    harness.detectChanges();
    expect(harness.routeNativeElement?.textContent).toContain('1º');
  });

  it('deve renovar empréstimo online (+7 dias) em Minha Conta via PATCH /api/emprestimos/{id}/renovar', async () => {
    autenticar(authService, httpMock, 'ROLE_ALUNO');

    const harness = await RouterTestingHarness.create('/minha-conta');
    httpMock.expectOne('/api/usuarios/10/historico-debitos').flush({
      usuario: {
        idUsuario: 10,
        nome: 'Usuário Teste',
        email: 'aluno@uea.edu.br',
        matricula: '20261001',
        tipoUsuario: 'ALUNO',
        statusConta: 'ATIVA'
      },
      emprestimosAtivos: [
        {
          idEmprestimo: 99,
          idUsuario: 10,
          nomeUsuario: 'Usuário Teste',
          matriculaUsuario: '20261001',
          idExemplar: 1,
          codigoEtiqueta: 'UEA-ESM-001',
          idObra: 1,
          tituloObra: 'Engenharia de Software Moderna',
          dataEmprestimo: '2026-12-01',
          dataDevolucaoPrevista: '2099-12-15',
          dataDevolucaoEfetiva: null,
          qtdRenovacoes: 0,
          status: 'ATIVO',
          multa: null
        }
      ],
      historicoEmprestimos: [],
      multas: [],
      totalMultasPendentes: 0
    });
    httpMock.expectOne((r) => r.url === '/api/reservas').flush({
      conteudo: [],
      paginaAtual: 0,
      tamanhoPagina: 20,
      totalElementos: 0,
      totalPaginas: 0,
      ultima: true
    });

    harness.detectChanges();
    const btnRenovar = harness.routeNativeElement?.querySelector(
      '[data-testid="btn-renovar-99"]'
    ) as HTMLButtonElement;
    btnRenovar.click();

    const reqRenovar = httpMock.expectOne('/api/emprestimos/99/renovar');
    expect(reqRenovar.request.method).toBe('PATCH');
    reqRenovar.flush({
      idEmprestimo: 99,
      tituloObra: 'Engenharia de Software Moderna',
      dataDevolucaoPrevista: '2099-12-22',
      qtdRenovacoes: 1
    });

    httpMock.expectOne('/api/usuarios/10/historico-debitos').flush({
      usuario: { idUsuario: 10, nome: 'Usuário Teste', email: 'a@b', matricula: '1', tipoUsuario: 'ALUNO', statusConta: 'ATIVA' },
      emprestimosAtivos: [],
      historicoEmprestimos: [],
      multas: [],
      totalMultasPendentes: 0
    });
    httpMock.expectOne((r) => r.url === '/api/reservas').flush({
      conteudo: [],
      paginaAtual: 0,
      tamanhoPagina: 20,
      totalElementos: 0,
      totalPaginas: 0,
      ultima: true
    });

    harness.detectChanges();
    expect(harness.routeNativeElement?.textContent).toContain('2099-12-22');
  });

  it('deve registrar devolução no balcão com multa e efetuar baixa via PATCH /api/multas/{id}/baixar', async () => {
    autenticar(authService, httpMock, 'ROLE_FUNCIONARIO');

    const harness = await RouterTestingHarness.create('/balcao');
    httpMock.expectOne((r) => r.url === '/api/emprestimos').flush({
      conteudo: [],
      paginaAtual: 0,
      tamanhoPagina: 20,
      totalElementos: 0,
      totalPaginas: 0,
      ultima: true
    });
    httpMock.expectOne((r) => r.url === '/api/multas').flush({
      conteudo: [],
      paginaAtual: 0,
      tamanhoPagina: 20,
      totalElementos: 0,
      totalPaginas: 0,
      ultima: true
    });

    const comp = harness.fixture.debugElement.query(By.directive(BalcaoEmprestimosComponent))
      .componentInstance as BalcaoEmprestimosComponent;
    comp.selecionarAba('devolucao');
    comp.formDevolucao.setValue({ codigoEtiqueta: 'UEA-ESM-001' });
    comp.registrarDevolucaoPorEtiqueta();

    const reqDev = httpMock.expectOne('/api/emprestimos/devolucao-balcao');
    expect(reqDev.request.method).toBe('POST');
    reqDev.flush({
      idEmprestimo: 12,
      tituloObra: 'Engenharia de Software Moderna',
      codigoEtiqueta: 'UEA-ESM-001',
      status: 'CONCLUIDO',
      multa: {
        idMulta: 77,
        valor: 6.0,
        statusPagamento: 'PENDENTE'
      }
    });
    httpMock.match((r) => r.url === '/api/emprestimos' || r.url === '/api/multas').forEach((r) =>
      r.flush({ conteudo: [], paginaAtual: 0, tamanhoPagina: 20, totalElementos: 0, totalPaginas: 0, ultima: true })
    );

    harness.detectChanges();
    const btnBaixar = harness.routeNativeElement?.querySelector(
      '[data-testid="btn-baixar-multa-devolucao"]'
    ) as HTMLButtonElement;
    btnBaixar.click();

    const reqBaixa = httpMock.expectOne('/api/multas/77/baixar');
    expect(reqBaixa.request.method).toBe('PATCH');
    reqBaixa.flush({ idMulta: 77, valor: 6.0, statusPagamento: 'PAGA' });
    httpMock.match((r) => r.url === '/api/emprestimos' || r.url === '/api/multas').forEach((r) =>
      r.flush({ conteudo: [], paginaAtual: 0, tamanhoPagina: 20, totalElementos: 0, totalPaginas: 0, ultima: true })
    );

    harness.detectChanges();
    expect(harness.routeNativeElement?.textContent).toContain('PAGA');
  });
});
