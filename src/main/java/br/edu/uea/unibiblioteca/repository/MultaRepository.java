package br.edu.uea.unibiblioteca.repository;

import br.edu.uea.unibiblioteca.model.Multa;
import br.edu.uea.unibiblioteca.model.StatusPagamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface MultaRepository extends JpaRepository<Multa, Long>, JpaSpecificationExecutor<Multa> {

    @Override
    @EntityGraph(attributePaths = {"emprestimo", "emprestimo.usuario", "emprestimo.exemplar", "emprestimo.exemplar.obra"})
    Page<Multa> findAll(Specification<Multa> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"emprestimo", "emprestimo.usuario", "emprestimo.exemplar", "emprestimo.exemplar.obra"})
    Optional<Multa> findDetalhadaByIdMulta(Long idMulta);

    boolean existsByEmprestimoUsuarioIdUsuarioAndStatusPagamento(Long idUsuario, StatusPagamento statusPagamento);

    @EntityGraph(attributePaths = {"emprestimo", "emprestimo.usuario", "emprestimo.exemplar", "emprestimo.exemplar.obra"})
    List<Multa> findByEmprestimoUsuarioIdUsuarioOrderByDataGeracaoDesc(Long idUsuario);
}
