package br.edu.uea.unibiblioteca.repository;

import br.edu.uea.unibiblioteca.model.Obra;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ObraRepository extends JpaRepository<Obra, Long>, JpaSpecificationExecutor<Obra> {

    Optional<Obra> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);
    
    @EntityGraph(attributePaths = "exemplares")
    Optional<Obra> findComExemplaresByIdObra(Long idObra);
}
