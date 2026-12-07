package br.edu.uea.unibiblioteca.repository;

import br.edu.uea.unibiblioteca.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long>, JpaSpecificationExecutor<Usuario> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    Optional<Usuario> findByMatricula(String matricula);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByMatricula(String matricula);
}
