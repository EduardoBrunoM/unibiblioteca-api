package br.edu.uea.unibiblioteca.repository;

import br.edu.uea.unibiblioteca.model.Reserva;
import br.edu.uea.unibiblioteca.model.StatusReserva;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long>, JpaSpecificationExecutor<Reserva> {

    @Override
    @EntityGraph(attributePaths = {"usuario", "obra"})
    Page<Reserva> findAll(Specification<Reserva> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"usuario", "obra"})
    Optional<Reserva> findDetalhadaByIdReserva(Long idReserva);

    List<Reserva> findByObraIdObraAndStatusOrderByPosicaoFilaAsc(Long idObra, StatusReserva status);

    boolean existsByUsuarioIdUsuarioAndObraIdObraAndStatus(Long idUsuario, Long idObra, StatusReserva status);

    long countByObraIdObraAndStatus(Long idObra, StatusReserva status);
}
