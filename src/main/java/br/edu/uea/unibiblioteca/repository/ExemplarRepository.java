package br.edu.uea.unibiblioteca.repository;

import br.edu.uea.unibiblioteca.model.Exemplar;
import br.edu.uea.unibiblioteca.model.StatusExemplar;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ExemplarRepository extends JpaRepository<Exemplar, Long>, JpaSpecificationExecutor<Exemplar> {

    @Override
    @EntityGraph(attributePaths = "obra")
    Page<Exemplar> findAll(Specification<Exemplar> spec, Pageable pageable);

    @EntityGraph(attributePaths = "obra")
    Optional<Exemplar> findDetalhadoByIdExemplar(Long idExemplar);

    @EntityGraph(attributePaths = "obra")
    Optional<Exemplar> findByCodigoEtiqueta(String codigoEtiqueta);

    boolean existsByCodigoEtiqueta(String codigoEtiqueta);

    long countByObraIdObraAndStatus(Long idObra, StatusExemplar status);

    List<Exemplar> findByObraIdObra(Long idObra);
}
