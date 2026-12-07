package br.edu.uea.unibiblioteca.repository;

import br.edu.uea.unibiblioteca.model.SugestaoAquisicao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SugestaoAquisicaoRepository
        extends JpaRepository<SugestaoAquisicao, Long>, JpaSpecificationExecutor<SugestaoAquisicao> {

    @Override
    @EntityGraph(attributePaths = "professor")
    Page<SugestaoAquisicao> findAll(Specification<SugestaoAquisicao> spec, Pageable pageable);

    @EntityGraph(attributePaths = "professor")
    Page<SugestaoAquisicao> findByProfessorIdUsuario(Long idProfessor, Pageable pageable);
}
