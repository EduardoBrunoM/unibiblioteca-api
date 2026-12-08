package br.edu.uea.unibiblioteca.repository;

import br.edu.uea.unibiblioteca.model.Emprestimo;
import br.edu.uea.unibiblioteca.model.StatusEmprestimo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long>, JpaSpecificationExecutor<Emprestimo> {

    @Override
    @EntityGraph(attributePaths = {"usuario", "exemplar", "exemplar.obra", "multa"})
    Page<Emprestimo> findAll(Specification<Emprestimo> spec, Pageable pageable);

    long countByUsuarioIdUsuarioAndStatusIn(Long idUsuario, Collection<StatusEmprestimo> statuses);

    boolean existsByUsuarioIdUsuarioAndExemplarObraIdObraAndStatusIn(
            Long idUsuario,
            Long idObra,
            Collection<StatusEmprestimo> statuses
    );

    List<Emprestimo> findByExemplarIdExemplar(Long idExemplar);

    @EntityGraph(attributePaths = {"usuario", "exemplar", "exemplar.obra", "multa"})
    Optional<Emprestimo> findDetalhadoByIdEmprestimo(Long idEmprestimo);

    @EntityGraph(attributePaths = {"usuario", "exemplar", "exemplar.obra", "multa"})
    List<Emprestimo> findByUsuarioIdUsuarioOrderByDataEmprestimoDesc(Long idUsuario);

    @EntityGraph(attributePaths = {"usuario", "exemplar", "exemplar.obra", "multa"})
    Optional<Emprestimo> findFirstByExemplarCodigoEtiquetaAndStatusIn(
            String codigoEtiqueta,
            Collection<StatusEmprestimo> statuses
    );

    @EntityGraph(attributePaths = {"usuario", "exemplar", "exemplar.obra"})
    List<Emprestimo> findByStatusInAndDataDevolucaoPrevistaBefore(
            Collection<StatusEmprestimo> statuses,
            java.time.LocalDateTime limite
    );

    @EntityGraph(attributePaths = {"usuario", "exemplar", "exemplar.obra", "multa"})
    List<Emprestimo> findByDataEmprestimoBetweenOrderByDataEmprestimoAsc(
            java.time.LocalDateTime inicio,
            java.time.LocalDateTime fim
    );
}
