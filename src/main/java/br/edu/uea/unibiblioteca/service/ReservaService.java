package br.edu.uea.unibiblioteca.service;

import br.edu.uea.unibiblioteca.exception.RecursoNaoEncontradoException;
import br.edu.uea.unibiblioteca.exception.RegraNegocioException;
import br.edu.uea.unibiblioteca.model.Exemplar;
import br.edu.uea.unibiblioteca.model.Obra;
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
import java.util.List;
import java.util.Set;

@Service
public class ReservaService {

    private static final Set<StatusEmprestimo> STATUS_EMPRESTIMO_ABERTO =
            Set.of(StatusEmprestimo.ATIVO, StatusEmprestimo.ATRASADO);

    private final ReservaRepository reservaRepository;
    private final ExemplarRepository exemplarRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final UsuarioService usuarioService;
    private final ObraService obraService;

    public ReservaService(
            ReservaRepository reservaRepository,
            ExemplarRepository exemplarRepository,
            EmprestimoRepository emprestimoRepository,
            UsuarioService usuarioService,
            ObraService obraService
    ) {
        this.reservaRepository = reservaRepository;
        this.exemplarRepository = exemplarRepository;
        this.emprestimoRepository = emprestimoRepository;
        this.usuarioService = usuarioService;
        this.obraService = obraService;
    }

    @Transactional
    public Reserva solicitarReserva(Long idUsuario, Long idObra) {
        Usuario usuario = usuarioService.buscarPorId(idUsuario);
        Obra obra = obraService.buscarPorId(idObra);

        usuarioService.validarUsuarioAptoParaCirculacao(usuario);

        long exemplaresDisponiveis = exemplarRepository.countByObraIdObraAndStatus(idObra, StatusExemplar.DISPONIVEL);
        if (exemplaresDisponiveis > 0) {
            throw new RegraNegocioException(
                    "Reserva permitida apenas quando a obra possuir 0 exemplares disponíveis."
            );
        }

        boolean jaPossuiEmprestimoAtivoDaObra = emprestimoRepository
                .existsByUsuarioIdUsuarioAndExemplarObraIdObraAndStatusIn(idUsuario, idObra, STATUS_EMPRESTIMO_ABERTO);
        if (jaPossuiEmprestimoAtivoDaObra) {
            throw new RegraNegocioException("Usuário já possui um empréstimo ativo para esta obra.");
        }

        boolean jaPossuiReservaAtiva = reservaRepository
                .existsByUsuarioIdUsuarioAndObraIdObraAndStatus(idUsuario, idObra, StatusReserva.ATIVA);
        if (jaPossuiReservaAtiva) {
            throw new RegraNegocioException("Usuário já possui uma reserva ativa na fila para esta obra.");
        }

        int proximaPosicao = (int) reservaRepository.countByObraIdObraAndStatus(idObra, StatusReserva.ATIVA) + 1;
        Reserva reserva = new Reserva(LocalDateTime.now(), proximaPosicao, StatusReserva.ATIVA, usuario, obra);
        return reservaRepository.save(reserva);
    }

    @Transactional
    public Reserva cancelarReserva(Long idReserva, Long idUsuarioSolicitante, boolean operadorBiblioteca) {
        Reserva reserva = reservaRepository.findDetalhadaByIdReserva(idReserva)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada com id: " + idReserva));

        if (!operadorBiblioteca
                && idUsuarioSolicitante != null
                && !reserva.getUsuario().getIdUsuario().equals(idUsuarioSolicitante)) {
            throw new RegraNegocioException("Usuário não tem permissão para cancelar reserva de outro leitor.");
        }
        if (reserva.getStatus() != StatusReserva.ATIVA) {
            throw new RegraNegocioException("Apenas reservas ativas podem ser canceladas.");
        }

        Long idObra = reserva.getObra().getIdObra();
        reserva.setStatus(StatusReserva.CANCELADA);
        reservaRepository.save(reserva);

        reordenarFilaAtiva(idObra);
        liberarExemplarReservadoSeFilaVazia(idObra);
        return reserva;
    }

    @Transactional(readOnly = true)
    public boolean existeReservaAtivaDeOutroUsuario(Long idObra, Long idUsuarioAtual) {
        List<Reserva> reservasAtivas = reservaRepository
                .findByObraIdObraAndStatusOrderByPosicaoFilaAsc(idObra, StatusReserva.ATIVA);
        return reservasAtivas.stream()
                .anyMatch(reserva -> !reserva.getUsuario().getIdUsuario().equals(idUsuarioAtual));
    }

    @Transactional
    public void atenderPrimeiraReservaSePertencerAoUsuario(Long idObra, Long idUsuario) {
        List<Reserva> filaAtiva = reservaRepository
                .findByObraIdObraAndStatusOrderByPosicaoFilaAsc(idObra, StatusReserva.ATIVA);
        if (!filaAtiva.isEmpty() && filaAtiva.getFirst().getUsuario().getIdUsuario().equals(idUsuario)) {
            Reserva primeira = filaAtiva.getFirst();
            primeira.setStatus(StatusReserva.ATENDIDA);
            reservaRepository.save(primeira);
            reordenarFilaAtiva(idObra);
        }
    }

    @Transactional
    public void reordenarFilaAtiva(Long idObra) {
        List<Reserva> filaAtiva = reservaRepository
                .findByObraIdObraAndStatusOrderByPosicaoFilaAsc(idObra, StatusReserva.ATIVA);
        int posicao = 1;
        for (Reserva item : filaAtiva) {
            item.setPosicaoFila(posicao++);
        }
        reservaRepository.saveAll(filaAtiva);
    }

    @Transactional(readOnly = true)
    public Page<Reserva> listarReservas(Specification<Reserva> specification, Pageable pageable) {
        return reservaRepository.findAll(specification, pageable);
    }

    private void liberarExemplarReservadoSeFilaVazia(Long idObra) {
        long reservasRestantes = reservaRepository.countByObraIdObraAndStatus(idObra, StatusReserva.ATIVA);
        if (reservasRestantes == 0) {
            List<Exemplar> exemplaresDaObra = exemplarRepository.findByObraIdObra(idObra);
            for (Exemplar exemplar : exemplaresDaObra) {
                if (exemplar.getStatus() == StatusExemplar.RESERVADO) {
                    exemplar.setStatus(StatusExemplar.DISPONIVEL);
                    exemplarRepository.save(exemplar);
                }
            }
        }
    }
}
