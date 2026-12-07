package br.edu.uea.unibiblioteca.service;

import br.edu.uea.unibiblioteca.exception.ParametroInvalidoException;
import br.edu.uea.unibiblioteca.exception.RecursoNaoEncontradoException;
import br.edu.uea.unibiblioteca.exception.RegraNegocioException;
import br.edu.uea.unibiblioteca.model.Emprestimo;
import br.edu.uea.unibiblioteca.model.Exemplar;
import br.edu.uea.unibiblioteca.model.Multa;
import br.edu.uea.unibiblioteca.model.ParametroCirculacao;
import br.edu.uea.unibiblioteca.model.Reserva;
import br.edu.uea.unibiblioteca.model.StatusEmprestimo;
import br.edu.uea.unibiblioteca.model.StatusExemplar;
import br.edu.uea.unibiblioteca.model.StatusReserva;
import br.edu.uea.unibiblioteca.model.Usuario;
import br.edu.uea.unibiblioteca.repository.EmprestimoRepository;
import br.edu.uea.unibiblioteca.repository.ExemplarRepository;
import br.edu.uea.unibiblioteca.repository.ReservaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

@Service
public class EmprestimoService {

    private static final Set<StatusEmprestimo> STATUS_EMPRESTIMO_ABERTO =
            Set.of(StatusEmprestimo.ATIVO, StatusEmprestimo.ATRASADO);

    private final EmprestimoRepository emprestimoRepository;
    private final ExemplarRepository exemplarRepository;
    private final ReservaRepository reservaRepository;
    private final UsuarioService usuarioService;
    private final ReservaService reservaService;
    private final MultaService multaService;
    private final ParametroCirculacaoService parametroCirculacaoService;

    public EmprestimoService(
            EmprestimoRepository emprestimoRepository,
            ExemplarRepository exemplarRepository,
            ReservaRepository reservaRepository,
            UsuarioService usuarioService,
            ReservaService reservaService,
            MultaService multaService,
            ParametroCirculacaoService parametroCirculacaoService
    ) {
        this.emprestimoRepository = emprestimoRepository;
        this.exemplarRepository = exemplarRepository;
        this.reservaRepository = reservaRepository;
        this.usuarioService = usuarioService;
        this.reservaService = reservaService;
        this.multaService = multaService;
        this.parametroCirculacaoService = parametroCirculacaoService;
    }

    @Transactional
    public Emprestimo registrarEmprestimoBalcao(String matriculaUsuario, String codigoEtiqueta) {
        return registrarEmprestimoBalcao(matriculaUsuario, codigoEtiqueta, LocalDateTime.now());
    }

    @Transactional
    public Emprestimo registrarEmprestimoBalcao(
            String matriculaUsuario,
            String codigoEtiqueta,
            LocalDateTime dataEmprestimo
    ) {
        if (matriculaUsuario == null || matriculaUsuario.isBlank()
                || codigoEtiqueta == null || codigoEtiqueta.isBlank()) {
            throw new ParametroInvalidoException("A matrícula do usuário e o código de etiqueta são obrigatórios.");
        }

        Usuario usuario = usuarioService.buscarPorMatricula(matriculaUsuario.trim());
        Exemplar exemplar = exemplarRepository.findByCodigoEtiqueta(codigoEtiqueta.trim())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Exemplar não encontrado com etiqueta: " + codigoEtiqueta
                ));

        usuarioService.validarUsuarioAptoParaCirculacao(usuario);

        long emprestimosAtivos = emprestimoRepository.countByUsuarioIdUsuarioAndStatusIn(
                usuario.getIdUsuario(),
                STATUS_EMPRESTIMO_ABERTO
        );
        int limiteSimultaneo = parametroCirculacaoService.obterLimiteSimultaneoPorPerfil(usuario.getTipoUsuario());
        if (emprestimosAtivos >= limiteSimultaneo) {
            throw new RegraNegocioException(
                    "Limite máximo de " + limiteSimultaneo + " empréstimos simultâneos atingido para o perfil "
                            + usuario.getTipoUsuario() + "."
            );
        }

        Long idObra = exemplar.getObra().getIdObra();
        boolean jaPossuiMesmaObra = emprestimoRepository.existsByUsuarioIdUsuarioAndExemplarObraIdObraAndStatusIn(
                usuario.getIdUsuario(),
                idObra,
                STATUS_EMPRESTIMO_ABERTO
        );
        if (jaPossuiMesmaObra) {
            throw new RegraNegocioException("Usuário já possui um exemplar desta obra emprestado.");
        }

        validarDisponibilidadeEFilaDeReserva(exemplar, usuario);

        int prazoDias = parametroCirculacaoService.obterPrazoDiasPorPerfil(usuario.getTipoUsuario());
        LocalDateTime instanteBase = dataEmprestimo != null ? dataEmprestimo : LocalDateTime.now();
        LocalDateTime dataPrevista = instanteBase.plusDays(prazoDias);

        exemplar.setStatus(StatusExemplar.EMPRESTADO);
        exemplarRepository.save(exemplar);

        Emprestimo emprestimo = new Emprestimo(instanteBase, dataPrevista, usuario, exemplar);
        return emprestimoRepository.save(emprestimo);
    }

    @Transactional
    public Emprestimo renovarEmprestimo(Long idEmprestimo, Long idUsuarioSolicitante) {
        return renovarEmprestimo(idEmprestimo, idUsuarioSolicitante, LocalDateTime.now());
    }

    @Transactional
    public Emprestimo renovarEmprestimo(
            Long idEmprestimo,
            Long idUsuarioSolicitante,
            LocalDateTime dataReferencia
    ) {
        Emprestimo emprestimo = buscarDetalhadoPorId(idEmprestimo);
        Long idTitular = emprestimo.getUsuario().getIdUsuario();

        if (idUsuarioSolicitante != null && !idTitular.equals(idUsuarioSolicitante)) {
            throw new RegraNegocioException("Apenas o titular do empréstimo pode realizar a renovação online.");
        }
        if (emprestimo.getStatus() != StatusEmprestimo.ATIVO) {
            throw new RegraNegocioException(
                    "Somente empréstimos ativos podem ser renovados (status atual: " + emprestimo.getStatus() + ")."
            );
        }

        LocalDateTime instanteReferencia = dataReferencia != null ? dataReferencia : LocalDateTime.now();
        if (instanteReferencia.toLocalDate().isAfter(emprestimo.getDataDevolucaoPrevista().toLocalDate())) {
            throw new RegraNegocioException("Empréstimo vencido não pode ser renovado online; devolva no balcão.");
        }

        usuarioService.validarUsuarioAptoParaCirculacao(emprestimo.getUsuario());

        ParametroCirculacao parametros = parametroCirculacaoService.obterParametrosVigentes();
        if (emprestimo.getQtdRenovacoes() >= parametros.getLimiteMaxRenovacoes()) {
            throw new RegraNegocioException(
                    "Renovação recusada: limite máximo de " + parametros.getLimiteMaxRenovacoes()
                            + " renovações consecutivas atingido."
            );
        }

        Long idObra = emprestimo.getExemplar().getObra().getIdObra();
        if (reservaService.existeReservaAtivaDeOutroUsuario(idObra, idTitular)) {
            throw new RegraNegocioException(
                    "Renovação recusada: existe reserva ativa de outro usuário para esta obra."
            );
        }

        emprestimo.setQtdRenovacoes(emprestimo.getQtdRenovacoes() + 1);
        emprestimo.setDataDevolucaoPrevista(
                emprestimo.getDataDevolucaoPrevista().plusDays(parametros.getPrazoRenovacaoDias())
        );
        return emprestimoRepository.save(emprestimo);
    }

    @Transactional
    public Emprestimo registrarDevolucao(Long idEmprestimo) {
        return registrarDevolucao(idEmprestimo, LocalDateTime.now());
    }

    @Transactional
    public Emprestimo registrarDevolucao(Long idEmprestimo, LocalDateTime dataDevolucaoEfetiva) {
        Emprestimo emprestimo = buscarDetalhadoPorId(idEmprestimo);
        return concluirDevolucao(emprestimo, dataDevolucaoEfetiva);
    }

    @Transactional
    public Emprestimo registrarDevolucaoPorEtiqueta(String codigoEtiqueta) {
        return registrarDevolucaoPorEtiqueta(codigoEtiqueta, LocalDateTime.now());
    }

    @Transactional
    public Emprestimo registrarDevolucaoPorEtiqueta(String codigoEtiqueta, LocalDateTime dataDevolucaoEfetiva) {
        if (codigoEtiqueta == null || codigoEtiqueta.isBlank()) {
            throw new ParametroInvalidoException("O código de etiqueta é obrigatório para devolução.");
        }
        Emprestimo emprestimo = emprestimoRepository
                .findFirstByExemplarCodigoEtiquetaAndStatusIn(codigoEtiqueta.trim(), STATUS_EMPRESTIMO_ABERTO)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Nenhum empréstimo em aberto encontrado para a etiqueta: " + codigoEtiqueta
                ));
        return concluirDevolucao(emprestimo, dataDevolucaoEfetiva);
    }

    @Transactional(readOnly = true)
    public Emprestimo buscarDetalhadoPorId(Long idEmprestimo) {
        return emprestimoRepository.findDetalhadoByIdEmprestimo(idEmprestimo)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Empréstimo não encontrado com id: " + idEmprestimo
                ));
    }

    @Transactional(readOnly = true)
    public List<Emprestimo> listarHistoricoDoUsuario(Long idUsuario) {
        usuarioService.buscarPorId(idUsuario);
        return emprestimoRepository.findByUsuarioIdUsuarioOrderByDataEmprestimoDesc(idUsuario);
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> listarEmprestimos(Specification<Emprestimo> specification, Pageable pageable) {
        return emprestimoRepository.findAll(specification, pageable);
    }

    private Emprestimo concluirDevolucao(Emprestimo emprestimo, LocalDateTime dataDevolucaoEfetiva) {
        if (emprestimo.getStatus() == StatusEmprestimo.CONCLUIDO) {
            throw new RegraNegocioException("Este empréstimo já foi concluído anteriormente.");
        }

        LocalDateTime instanteDevolucao = dataDevolucaoEfetiva != null ? dataDevolucaoEfetiva : LocalDateTime.now();
        emprestimo.setDataDevolucaoEfetiva(instanteDevolucao);
        emprestimo.setStatus(StatusEmprestimo.CONCLUIDO);

        Exemplar exemplar = emprestimo.getExemplar();
        Long idObra = exemplar.getObra().getIdObra();
        long reservasAtivasNaObra = reservaRepository.countByObraIdObraAndStatus(idObra, StatusReserva.ATIVA);
        exemplar.setStatus(reservasAtivasNaObra > 0 ? StatusExemplar.RESERVADO : StatusExemplar.DISPONIVEL);
        exemplarRepository.save(exemplar);

        long diasAtraso = ChronoUnit.DAYS.between(
                emprestimo.getDataDevolucaoPrevista().toLocalDate(),
                instanteDevolucao.toLocalDate()
        );
        if (diasAtraso > 0) {
            Multa multaGerada = multaService.gerarMultaPorAtraso(emprestimo, diasAtraso, instanteDevolucao);
            emprestimo.setMulta(multaGerada);
        }

        return emprestimoRepository.save(emprestimo);
    }

    private void validarDisponibilidadeEFilaDeReserva(Exemplar exemplar, Usuario usuario) {
        if (exemplar.getStatus() == StatusExemplar.EMPRESTADO
                || exemplar.getStatus() == StatusExemplar.INDISPONIVEL) {
            throw new RegraNegocioException(
                    "Exemplar indisponível para empréstimo (status: " + exemplar.getStatus() + ")."
            );
        }

        Long idObra = exemplar.getObra().getIdObra();
        List<Reserva> filaAtiva = reservaRepository
                .findByObraIdObraAndStatusOrderByPosicaoFilaAsc(idObra, StatusReserva.ATIVA);
        boolean usuarioEhPrimeiroDaFila = !filaAtiva.isEmpty()
                && filaAtiva.getFirst().getUsuario().getIdUsuario().equals(usuario.getIdUsuario());

        if (exemplar.getStatus() == StatusExemplar.RESERVADO) {
            if (!usuarioEhPrimeiroDaFila) {
                throw new RegraNegocioException(
                        "Este exemplar encontra-se reservado para o primeiro leitor da fila de espera."
                );
            }
            reservaService.atenderPrimeiraReservaSePertencerAoUsuario(idObra, usuario.getIdUsuario());
            return;
        }

        if (usuarioEhPrimeiroDaFila) {
            reservaService.atenderPrimeiraReservaSePertencerAoUsuario(idObra, usuario.getIdUsuario());
            return;
        }

        if (!filaAtiva.isEmpty()) {
            long copiasParaAtendimento = exemplarRepository.countByObraIdObraAndStatus(idObra, StatusExemplar.DISPONIVEL)
                    + exemplarRepository.countByObraIdObraAndStatus(idObra, StatusExemplar.RESERVADO);
            if (copiasParaAtendimento <= filaAtiva.size()) {
                throw new RegraNegocioException(
                        "Existem reservas prioritárias ativas para esta obra aguardando atendimento."
                );
            }
        }
    }
}
