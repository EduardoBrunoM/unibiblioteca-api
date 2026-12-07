package br.edu.uea.unibiblioteca.service;

import br.edu.uea.unibiblioteca.exception.RegraNegocioException;
import br.edu.uea.unibiblioteca.model.Emprestimo;
import br.edu.uea.unibiblioteca.model.Exemplar;
import br.edu.uea.unibiblioteca.model.Multa;
import br.edu.uea.unibiblioteca.model.Obra;
import br.edu.uea.unibiblioteca.model.Reserva;
import br.edu.uea.unibiblioteca.model.StatusConta;
import br.edu.uea.unibiblioteca.model.StatusEmprestimo;
import br.edu.uea.unibiblioteca.model.StatusExemplar;
import br.edu.uea.unibiblioteca.model.StatusPagamento;
import br.edu.uea.unibiblioteca.model.StatusReserva;
import br.edu.uea.unibiblioteca.model.StatusSugestao;
import br.edu.uea.unibiblioteca.model.SugestaoAquisicao;
import br.edu.uea.unibiblioteca.model.TipoUsuario;
import br.edu.uea.unibiblioteca.model.Usuario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CirculacaoServiceTest {

    private final UsuarioService usuarioService;
    private final ObraService obraService;
    private final ExemplarService exemplarService;
    private final EmprestimoService emprestimoService;
    private final ReservaService reservaService;
    private final MultaService multaService;
    private final ParametroCirculacaoService parametroCirculacaoService;
    private final SugestaoAquisicaoService sugestaoAquisicaoService;
    private final NotificacaoAtrasoService notificacaoAtrasoService;
    private final RelatorioCirculacaoService relatorioCirculacaoService;

    @Autowired
    CirculacaoServiceTest(
            UsuarioService usuarioService,
            ObraService obraService,
            ExemplarService exemplarService,
            EmprestimoService emprestimoService,
            ReservaService reservaService,
            MultaService multaService,
            ParametroCirculacaoService parametroCirculacaoService,
            SugestaoAquisicaoService sugestaoAquisicaoService,
            NotificacaoAtrasoService notificacaoAtrasoService,
            RelatorioCirculacaoService relatorioCirculacaoService
    ) {
        this.usuarioService = usuarioService;
        this.obraService = obraService;
        this.exemplarService = exemplarService;
        this.emprestimoService = emprestimoService;
        this.reservaService = reservaService;
        this.multaService = multaService;
        this.parametroCirculacaoService = parametroCirculacaoService;
        this.sugestaoAquisicaoService = sugestaoAquisicaoService;
        this.notificacaoAtrasoService = notificacaoAtrasoService;
        this.relatorioCirculacaoService = relatorioCirculacaoService;
    }

    @Test
    @DisplayName("Deve aplicar prazo de 14 dias para Aluno e 30 dias para Professor")
    void deveAplicarPrazosDe14DiasParaAlunoE30DiasParaProfessor() {
        Usuario aluno = usuarioService.cadastrarUsuario(
                "Lucas Aluno", "lucas@uea.edu.br", "MAT-ALU-01", "hash", TipoUsuario.ALUNO, StatusConta.ATIVA
        );
        Usuario professor = usuarioService.cadastrarUsuario(
                "Helena Professora", "helena@uea.edu.br", "MAT-PRO-01", "hash", TipoUsuario.PROFESSOR, StatusConta.ATIVA
        );

        Obra obra1 = obraService.cadastrarObra("Estrutura de Dados", "Cormen", "978-0001", "Campus", "Algoritmos");
        Exemplar ex1 = exemplarService.cadastrarExemplar(obra1.getIdObra(), "ETQ-0001");

        Obra obra2 = obraService.cadastrarObra("Compiladores", "Aho", "978-0002", "Pearson", "Compiladores");
        Exemplar ex2 = exemplarService.cadastrarExemplar(obra2.getIdObra(), "ETQ-0002");

        LocalDateTime inicio = LocalDateTime.of(2026, 12, 1, 10, 0);

        Emprestimo empAluno = emprestimoService.registrarEmprestimoBalcao(
                aluno.getMatricula(), ex1.getCodigoEtiqueta(), inicio
        );
        Emprestimo empProfessor = emprestimoService.registrarEmprestimoBalcao(
                professor.getMatricula(), ex2.getCodigoEtiqueta(), inicio
        );

        assertThat(empAluno.getDataDevolucaoPrevista()).isEqualTo(inicio.plusDays(14));
        assertThat(empProfessor.getDataDevolucaoPrevista()).isEqualTo(inicio.plusDays(30));
    }

    @Test
    @DisplayName("Deve permitir ate 3 renovacoes consecutivas (+7 dias) e bloquear a 4a tentativa")
    void devePermitirAte3RenovacoesEBloquearQuartaTentativa() {
        Usuario aluno = usuarioService.cadastrarUsuario(
                "Mariana Aluna", "mariana@uea.edu.br", "MAT-ALU-02", "hash", TipoUsuario.ALUNO, StatusConta.ATIVA
        );
        Obra obra = obraService.cadastrarObra("Redes de Computadores", "Kurose", "978-0003", "Pearson", "Redes");
        Exemplar exemplar = exemplarService.cadastrarExemplar(obra.getIdObra(), "ETQ-0003");

        LocalDateTime dataBase = LocalDateTime.of(2026, 12, 1, 9, 0);
        Emprestimo emprestimo = emprestimoService.registrarEmprestimoBalcao(
                aluno.getMatricula(), exemplar.getCodigoEtiqueta(), dataBase
        );

        Emprestimo r1 = emprestimoService.renovarEmprestimo(
                emprestimo.getIdEmprestimo(), aluno.getIdUsuario(), dataBase.plusDays(10)
        );
        assertThat(r1.getQtdRenovacoes()).isEqualTo(1);
        assertThat(r1.getDataDevolucaoPrevista()).isEqualTo(dataBase.plusDays(14 + 7));

        Emprestimo r2 = emprestimoService.renovarEmprestimo(
                emprestimo.getIdEmprestimo(), aluno.getIdUsuario(), dataBase.plusDays(15)
        );
        assertThat(r2.getQtdRenovacoes()).isEqualTo(2);
        assertThat(r2.getDataDevolucaoPrevista()).isEqualTo(dataBase.plusDays(14 + 14));

        Emprestimo r3 = emprestimoService.renovarEmprestimo(
                emprestimo.getIdEmprestimo(), aluno.getIdUsuario(), dataBase.plusDays(20)
        );
        assertThat(r3.getQtdRenovacoes()).isEqualTo(3);
        assertThat(r3.getDataDevolucaoPrevista()).isEqualTo(dataBase.plusDays(14 + 21));

        assertThatThrownBy(() -> emprestimoService.renovarEmprestimo(
                emprestimo.getIdEmprestimo(), aluno.getIdUsuario(), dataBase.plusDays(25)
        ))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("limite máximo de 3 renovações");
    }

    @Test
    @DisplayName("Deve bloquear renovacao quando houver reserva ativa de outro usuario para a mesma obra")
    void deveBloquearRenovacaoQuandoHouverReservaAtivaDeOutroUsuario() {
        Usuario alunoTitular = usuarioService.cadastrarUsuario(
                "Carlos Titular", "carlos@uea.edu.br", "MAT-ALU-03", "hash", TipoUsuario.ALUNO, StatusConta.ATIVA
        );
        Usuario alunoFila = usuarioService.cadastrarUsuario(
                "Beatriz Fila", "beatriz@uea.edu.br", "MAT-ALU-04", "hash", TipoUsuario.ALUNO, StatusConta.ATIVA
        );
        Obra obra = obraService.cadastrarObra("Banco de Dados", "Elmasri", "978-0004", "Pearson", "Banco de Dados");
        Exemplar exemplarUnico = exemplarService.cadastrarExemplar(obra.getIdObra(), "ETQ-0004");

        LocalDateTime dataBase = LocalDateTime.of(2026, 12, 1, 11, 0);
        Emprestimo emprestimo = emprestimoService.registrarEmprestimoBalcao(
                alunoTitular.getMatricula(), exemplarUnico.getCodigoEtiqueta(), dataBase
        );

        // Obra agora possui 0 exemplares disponiveis, permitindo reserva por outro aluno
        Reserva reserva = reservaService.solicitarReserva(alunoFila.getIdUsuario(), obra.getIdObra());
        assertThat(reserva.getStatus()).isEqualTo(StatusReserva.ATIVA);
        assertThat(reserva.getPosicaoFila()).isEqualTo(1);

        assertThatThrownBy(() -> emprestimoService.renovarEmprestimo(
                emprestimo.getIdEmprestimo(), alunoTitular.getIdUsuario(), dataBase.plusDays(7)
        ))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("reserva ativa de outro usuário");
    }

    @Test
    @DisplayName("Deve apurar automaticamente multa diaria na devolucao em atraso e nao gerar multa no prazo")
    void deveApurarMultaDiariaAutomaticamenteNaDevolucaoEmAtraso() {
        parametroCirculacaoService.atualizarParametros(
                new BigDecimal("2.50"), 14, 3, 30, 5, 7, 3
        );

        Usuario aluno = usuarioService.cadastrarUsuario(
                "Pedro Atraso", "pedro@uea.edu.br", "MAT-ALU-05", "hash", TipoUsuario.ALUNO, StatusConta.ATIVA
        );
        Obra obraAtraso = obraService.cadastrarObra("Padroes de Projeto", "GoF", "978-0005", "Bookman", "Arquitetura");
        Exemplar exAtraso = exemplarService.cadastrarExemplar(obraAtraso.getIdObra(), "ETQ-0005");

        Obra obraNoPrazo = obraService.cadastrarObra("Refatoracao", "Martin Fowler", "978-0006", "Novatec", "Arquitetura");
        Exemplar exNoPrazo = exemplarService.cadastrarExemplar(obraNoPrazo.getIdObra(), "ETQ-0006");

        LocalDateTime inicio = LocalDateTime.of(2026, 12, 1, 10, 0);
        Emprestimo empComAtraso = emprestimoService.registrarEmprestimoBalcao(
                aluno.getMatricula(), exAtraso.getCodigoEtiqueta(), inicio
        );
        Emprestimo empSemAtraso = emprestimoService.registrarEmprestimoBalcao(
                aluno.getMatricula(), exNoPrazo.getCodigoEtiqueta(), inicio
        );

        // Devolucao no prazo exato (14 dias) -> sem multa
        Emprestimo devolvidoNoPrazo = emprestimoService.registrarDevolucao(
                empSemAtraso.getIdEmprestimo(), inicio.plusDays(14)
        );
        assertThat(devolvidoNoPrazo.getStatus()).isEqualTo(StatusEmprestimo.CONCLUIDO);
        assertThat(devolvidoNoPrazo.getMulta()).isNull();

        // Devolucao com 6 dias corridos de atraso (dia 20 vs previsto dia 15) -> 6 x R$ 2,50 = R$ 15,00
        Emprestimo devolvidoComAtraso = emprestimoService.registrarDevolucao(
                empComAtraso.getIdEmprestimo(), inicio.plusDays(20)
        );
        Multa multaGerada = devolvidoComAtraso.getMulta();

        assertThat(devolvidoComAtraso.getStatus()).isEqualTo(StatusEmprestimo.CONCLUIDO);
        assertThat(multaGerada).isNotNull();
        assertThat(multaGerada.getStatusPagamento()).isEqualTo(StatusPagamento.PENDENTE);
        assertThat(multaGerada.getValor()).isEqualByComparingTo(new BigDecimal("15.00"));
        assertThat(usuarioService.calcularTotalMultasPendentes(aluno.getIdUsuario()))
                .isEqualByComparingTo(new BigDecimal("15.00"));
    }

    @Test
    @DisplayName("Deve impedir emprestimos e reservas para usuarios bloqueados ou com debitos ate a quitacao")
    void deveImpedirEmprestimosEReservasParaUsuariosBloqueadosOuComDebitos() {
        Usuario bloqueado = usuarioService.cadastrarUsuario(
                "Joao Bloqueado", "joao@uea.edu.br", "MAT-ALU-06", "hash", TipoUsuario.ALUNO, StatusConta.BLOQUEADA
        );
        Usuario devedor = usuarioService.cadastrarUsuario(
                "julia Devedora", "julia@uea.edu.br", "MAT-ALU-07", "hash", TipoUsuario.ALUNO, StatusConta.ATIVA
        );

        Obra obra1 = obraService.cadastrarObra("Calculo I", "Stewart", "978-0007", "Cengage", "Matematica");
        Exemplar ex1 = exemplarService.cadastrarExemplar(obra1.getIdObra(), "ETQ-0007");

        Obra obraIndisponivel = obraService.cadastrarObra("Fisica I", "Halliday", "978-0008", "LTC", "Fisica");
        Exemplar exIndisp = exemplarService.cadastrarExemplar(obraIndisponivel.getIdObra(), "ETQ-0008");
        exIndisp.setStatus(StatusExemplar.EMPRESTADO);

        // 1. Usuario BLOQUEADO impedido de emprestar e reservar
        assertThatThrownBy(() -> emprestimoService.registrarEmprestimoBalcao(
                bloqueado.getMatricula(), ex1.getCodigoEtiqueta()
        ))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("BLOQUEADA");

        assertThatThrownBy(() -> reservaService.solicitarReserva(
                bloqueado.getIdUsuario(), obraIndisponivel.getIdObra()
        ))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("BLOQUEADA");

        // 2. Gerar debito real para 'devedor' via devolucao atrasada
        LocalDateTime inicio = LocalDateTime.of(2026, 11, 1, 8, 0);
        Emprestimo empAnterior = emprestimoService.registrarEmprestimoBalcao(
                devedor.getMatricula(), ex1.getCodigoEtiqueta(), inicio
        );
        Emprestimo devolvidoAtrasado = emprestimoService.registrarDevolucao(
                empAnterior.getIdEmprestimo(), inicio.plusDays(17)
        );
        Long idMultaPendente = devolvidoAtrasado.getMulta().getIdMulta();

        Obra novaObra = obraService.cadastrarObra("Algebra Linear", "Boldrini", "978-0009", "Harbra", "Matematica");
        Exemplar novoExemplar = exemplarService.cadastrarExemplar(novaObra.getIdObra(), "ETQ-0009");

        // Com multa PENDENTE, nao pode emprestar nem reservar
        assertThatThrownBy(() -> emprestimoService.registrarEmprestimoBalcao(
                devedor.getMatricula(), novoExemplar.getCodigoEtiqueta()
        ))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("multas pendentes");

        assertThatThrownBy(() -> reservaService.solicitarReserva(
                devedor.getIdUsuario(), obraIndisponivel.getIdObra()
        ))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("multas pendentes");

        // 3. Apos baixa da multa, usuario volta a poder emprestar normalmente
        Multa multaQuitada = multaService.baixarMulta(idMultaPendente);
        assertThat(multaQuitada.getStatusPagamento()).isEqualTo(StatusPagamento.PAGA);

        Emprestimo novoEmprestimo = emprestimoService.registrarEmprestimoBalcao(
                devedor.getMatricula(), novoExemplar.getCodigoEtiqueta()
        );
        assertThat(novoEmprestimo.getStatus()).isEqualTo(StatusEmprestimo.ATIVO);
    }

    @Test
    @DisplayName("Deve validar servicos complementares: sugestao docente, notificacao >24h e relatorios PDF/CSV")
    void deveValidarSugestaoNotificacaoERelatorios() {
        Usuario professor = usuarioService.cadastrarUsuario(
                "Prof. Ricardo", "ricardo@uea.edu.br", "MAT-PRO-02", "hash", TipoUsuario.PROFESSOR, StatusConta.ATIVA
        );
        SugestaoAquisicao sugestao = sugestaoAquisicaoService.sugerirAquisicao(
                professor.getIdUsuario(),
                "Domain-Driven Design",
                "Eric Evans",
                "Alta Books",
                "1a Edicao",
                "Arquitetura de Software"
        );
        assertThat(sugestao.getStatus()).isEqualTo(StatusSugestao.PENDENTE);

        Obra obra = obraService.cadastrarObra("DDD na Pratica", "Vaughn Vernon", "978-0010", "Alta Books", "Arquitetura");
        Exemplar exemplar = exemplarService.cadastrarExemplar(obra.getIdObra(), "ETQ-0010");

        LocalDateTime inicio = LocalDateTime.of(2026, 11, 1, 10, 0);
        Emprestimo emp = emprestimoService.registrarEmprestimoBalcao(
                professor.getMatricula(), exemplar.getCodigoEtiqueta(), inicio
        );

        // Mais de 24h apos vencimento (1 de nov + 30 dias = 1 de dez; referencia 3 de dez)
        LocalDateTime referencia = LocalDateTime.of(2026, 12, 3, 12, 0);
        int enviadosPrimeiraExecucao = notificacaoAtrasoService.notificarEmprestimosAtrasados(referencia);
        int enviadosMesmoDia = notificacaoAtrasoService.notificarEmprestimosAtrasados(referencia.plusHours(2));

        assertThat(enviadosPrimeiraExecucao).isEqualTo(1);
        assertThat(enviadosMesmoDia).isZero();
        assertThat(emprestimoService.buscarDetalhadoPorId(emp.getIdEmprestimo()).getStatus())
                .isEqualTo(StatusEmprestimo.ATRASADO);

        byte[] csv = relatorioCirculacaoService.gerarRelatorioCsv(
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 5), "Arquitetura"
        );
        byte[] pdf = relatorioCirculacaoService.gerarRelatorioPdf(
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 5), "Arquitetura"
        );

        assertThat(new String(csv, StandardCharsets.UTF_8)).contains("DDD na Pratica");
        assertThat(new String(pdf, 0, 4, StandardCharsets.US_ASCII)).isEqualTo("%PDF");
    }
}
